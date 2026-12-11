package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

data class NexoraAiImageOutput(
    val dataUrl: String,
    val text: String? = null,
    val model: String = "gemini-nano-banana-2.1"
)

/** Real, user-readable API failure (never hidden behind fake content). */
class NexoraAiApiException(
    message: String,
    val httpCode: Int = 0,
    val modelMissing: Boolean = false
) : Exception(message)

/** All visible (non-"thought") text parts joined together. */
fun NexoraAiResponse.textOrNull(): String? {
    val parts = candidates?.firstOrNull()?.content?.parts ?: return null
    val text = parts.filter { it.thought != true && !it.text.isNullOrEmpty() }
        .joinToString("") { it.text ?: "" }
    return text.ifBlank { null }
}

object NexoraAiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"
    private const val NO_KEY_MESSAGE =
        "⚠️ GEMINI_API_KEY is not set. Add your Nexora Smart AI API key in the AI Studio Secrets panel " +
            "(or in a .env file as GEMINI_API_KEY=your_key) and rebuild the app."
    private val RETRYABLE_CODES = setOf(429, 500, 502, 503, 504)

    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectionPool(okhttp3.ConnectionPool(8, 5, TimeUnit.MINUTES))
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: NexoraAiApiService = retrofit.create(NexoraAiApiService::class.java)

    fun getApiKey(): String {
        return try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Throwable) {
            ""
        }
    }

    private fun hasNoKey(): Boolean {
        val k = getApiKey()
        return k.isBlank() || k == "MY_GEMINI_API_KEY"
    }

    @Volatile
    private var cachedWorkingFlashModel: String? = null

    @Volatile
    private var cachedWorkingProModel: String? = null

    @Volatile
    private var cachedDiscoveredModels: List<String> = emptyList()

    @Volatile
    private var cachedDiscoveredAtMs: Long = 0L

    private val overloadedUntilMs = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val deadModels = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val thinkingUnsupportedModels = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    private data class CachedFastReply(val response: NexoraAiResponse, val cachedAtMs: Long)
    private val fastResponseCache = java.util.concurrent.ConcurrentHashMap<String, CachedFastReply>()
    private const val FAST_CACHE_MAX_ENTRIES = 48
    private const val FAST_CACHE_TTL_MS = 5 * 60_000L

    private const val OVERLOAD_COOLDOWN_MS = 60_000L
    private const val MODEL_CATALOG_TTL_MS = 15 * 60_000L
    internal const val PRIMARY_FAST_MODEL = "gemini-2.5-flash"

    @Volatile
    private var warmUpStarted = false

    /**
     * Pre-warms DNS, TLS, and the HTTP/2 connection pool to generativelanguage.googleapis.com
     * on a background IO thread at app launch so the very first AI question skips cold handshake latency.
     */
    fun warmUpConnectionAsync() {
        if (warmUpStarted || hasNoKey()) return
        warmUpStarted = true
        val t = Thread {
            try {
                val req = Request.Builder()
                    .url("${BASE_URL}v1beta/models?key=${getApiKey()}&pageSize=1")
                    .head()
                    .build()
                okHttpClient.newCall(req).execute().use { /* connection pooled */ }
            } catch (_: Throwable) {
                // Best-effort warm-up only
            }
        }
        t.isDaemon = true
        t.name = "nexora-ai-warmup"
        t.start()
    }

    internal fun clearFastCache() {
        fastResponseCache.clear()
    }

    private fun buildCacheKey(model: String, request: NexoraAiRequest): String? {
        if (request.tools?.isNotEmpty() == true) return null
        if (request.generationConfig?.responseModalities != null) return null
        if (request.contents.size > 2) return null
        if (request.contents.any { c -> c.parts.any { it.inlineData != null } }) return null
        val prompt = request.contents.joinToString("|") { c ->
            c.parts.joinToString("") { it.text.orEmpty() }
        }.trim()
        if (prompt.isBlank() || prompt.length > 1200) return null
        val sys = request.systemInstruction?.parts?.firstOrNull()?.text.orEmpty().take(200)
        return "$model::${sys.hashCode()}::${prompt.lowercase()}"
    }

    internal fun isModelCoolingDown(endpoint: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val until = overloadedUntilMs[endpoint] ?: return false
        if (nowMs >= until) {
            overloadedUntilMs.remove(endpoint)
            return false
        }
        return true
    }

    internal fun markModelOverloaded(endpoint: String, nowMs: Long = System.currentTimeMillis()) {
        overloadedUntilMs[endpoint] = nowMs + OVERLOAD_COOLDOWN_MS
        if (cachedWorkingFlashModel == endpoint) cachedWorkingFlashModel = null
        if (cachedWorkingProModel == endpoint) cachedWorkingProModel = null
    }

    internal fun markModelDead(endpoint: String) {
        deadModels.add(endpoint)
        if (cachedWorkingFlashModel == endpoint) cachedWorkingFlashModel = null
        if (cachedWorkingProModel == endpoint) cachedWorkingProModel = null
    }

    private fun pickHealthyDefault(preferPro: Boolean): String {
        val preferred = if (preferPro) cachedWorkingProModel else cachedWorkingFlashModel
        if (preferred != null && preferred !in deadModels && !isModelCoolingDown(preferred)) {
            return preferred
        }
        val pool = (candidateFallbackChain(PRIMARY_FAST_MODEL, preferPro) + cachedDiscoveredModels).distinct()
        return pool.firstOrNull { it !in deadModels && !isModelCoolingDown(it) }
            ?: pool.firstOrNull { it !in deadModels }
            ?: PRIMARY_FAST_MODEL
    }

    fun resolveApiEndpointModel(model: String): String {
        val lower = model.lowercase().trim()
        return when {
            lower == "gemini-nano-banana-2.1" || lower == "nano-banana-2.1" || lower == "banana" -> "gemini-2.5-flash-image"
            lower == "gemini-2.5-flash-image" || lower == "gemini-3.1-flash-image-preview" || lower == "nexora-image" || lower == "image" -> "gemini-2.5-flash-image"
            lower == "nexora-smart" || lower == "nexora-fast" || lower == "fast" || lower == "quantum-fast" ||
                lower == "gemini-3.5-flash" || lower == "gemini-3.8-flash" ->
                pickHealthyDefault(preferPro = false)
            lower == "nexora-reasoning" || lower == "reasoning" || lower == "deep-thinking" || lower == "world-best-thinking" ->
                pickHealthyDefault(preferPro = true)
            lower == "nexora-vision" -> pickHealthyDefault(preferPro = false)
            lower == "nexora-creative" -> pickHealthyDefault(preferPro = true)
            lower == "claude-3-7-sonnet" || lower == "deepseek-r1" || lower == "gpt-4o" || lower == "gemini-3.1-pro-preview" ->
                pickHealthyDefault(preferPro = true)
            lower == "veo-fast" || lower == "video" -> "veo-3.1-fast-generate-preview"
            lower == "veo-hd" -> "veo-3.1-generate-preview"
            // Live/audio-only models cannot serve generateContent text requests
            lower.contains("live") -> pickHealthyDefault(preferPro = false)
            lower == "gemini-2.0-flash" || lower == "gemini-1.5-flash" || lower == "gemini-1.5-pro" ->
                pickHealthyDefault(preferPro = false)
            model.startsWith("gemini-") || model.startsWith("veo-") -> {
                if (model in deadModels || isModelCoolingDown(model)) pickHealthyDefault(preferPro = lower.contains("pro")) else model
            }
            else -> pickHealthyDefault(preferPro = false)
        }
    }

    /**
     * Parses a recommended replacement model id from a Gemini API 404/deprecation message, e.g.:
     * "Please update your code to use models/gemini-3.8-flash for the latest features..."
     */
    fun extractSuggestedModelFromError(errBody: String?): String? {
        if (errBody.isNullOrBlank()) return null
        val text = try {
            JSONObject(errBody).optJSONObject("error")?.optString("message").takeIf { !it.isNullOrBlank() } ?: errBody
        } catch (_: Exception) {
            errBody
        }
        val explicitUse = Regex("""(?:use|try|switch to|update[^.\n]*?to)\s+models/([a-zA-Z0-9._-]+)""", RegexOption.IGNORE_CASE)
            .find(text)
            ?.groupValues
            ?.getOrNull(1)
            ?.trimEnd('.', ',', ';', ')')
        if (!explicitUse.isNullOrBlank()) return explicitUse

        val allModels = Regex("""models/(gemini-[a-zA-Z0-9._-]+)""", RegexOption.IGNORE_CASE)
            .findAll(text)
            .map { it.groupValues[1].trimEnd('.', ',', ';', ')') }
            .toList()
        return if (allModels.size >= 2) allModels.last() else null
    }

    internal fun candidateFallbackChain(initialEndpoint: String, preferPro: Boolean): List<String> {
        if (initialEndpoint.contains("image")) {
            return listOf("gemini-2.5-flash-image", "gemini-3.1-flash-image-preview")
        }
        return if (preferPro) {
            listOf(
                "gemini-2.5-flash",
                "gemini-2.5-pro",
                "gemini-2.5-flash-lite",
                "gemini-2.0-flash"
            )
        } else {
            listOf(
                "gemini-2.5-flash",
                "gemini-2.5-flash-lite",
                "gemini-2.0-flash",
                "gemini-2.5-pro"
            )
        }
    }

    private suspend fun discoverLiveTextModels(apiKey: String, preferPro: Boolean): List<String> {
        val now = System.currentTimeMillis()
        if (cachedDiscoveredModels.isNotEmpty() && now - cachedDiscoveredAtMs < MODEL_CATALOG_TTL_MS) {
            return cachedDiscoveredModels
        }
        return try {
            val res = apiService.listModels(apiKey = apiKey)
            if (!res.isSuccessful) return emptyList()
            val raw = res.body()?.string() ?: return emptyList()
            val arr = JSONObject(raw).optJSONArray("models") ?: return emptyList()
            val candidates = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
                var supportsGenerate = false
                for (m in 0 until methods.length()) {
                    if (methods.optString(m) == "generateContent") {
                        supportsGenerate = true
                        break
                    }
                }
                if (!supportsGenerate) continue
                val shortName = obj.optString("name").removePrefix("models/").trim()
                val lower = shortName.lowercase()
                if (!lower.startsWith("gemini-")) continue
                if (lower.contains("embedding") || lower.contains("tts") || lower.contains("audio") ||
                    lower.contains("image") || lower.contains("live") || lower.contains("vision-only")
                ) continue
                candidates.add(shortName)
            }
            val ranked = candidates.distinct().sortedByDescending { name ->
                val verMatch = Regex("""gemini-(\d+)(?:\.(\d+))?""").find(name.lowercase())
                val major = verMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                val minor = verMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
                val roleBonus = when {
                    preferPro && name.contains("pro", ignoreCase = true) -> 25
                    !preferPro && name.contains("flash", ignoreCase = true) && !name.contains("lite", ignoreCase = true) -> 25
                    name.contains("flash", ignoreCase = true) -> 18
                    else -> 8
                }
                val penalty = if (name.contains("exp", ignoreCase = true)) -10 else 0
                major * 1000 + minor * 50 + roleBonus + penalty
            }
            if (ranked.isNotEmpty()) {
                cachedDiscoveredModels = ranked
                cachedDiscoveredAtMs = now
            }
            ranked
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun pickNextFailoverModel(
        apiKey: String,
        currentEndpoint: String,
        triedModels: Set<String>,
        preferPro: Boolean,
        suggestedFromError: String?,
        discoveredFetched: Boolean
    ): Pair<String?, Boolean> {
        if (suggestedFromError != null && suggestedFromError !in triedModels && suggestedFromError !in deadModels) {
            return suggestedFromError to discoveredFetched
        }
        val staticCandidates = candidateFallbackChain(currentEndpoint, preferPro)
        val liveList = if (!discoveredFetched && !currentEndpoint.contains("image")) {
            discoverLiveTextModels(apiKey, preferPro)
        } else {
            cachedDiscoveredModels
        }
        val fetchedNow = discoveredFetched || !currentEndpoint.contains("image")
        val combined = (liveList + staticCandidates).distinct()
        val healthyNext = combined.firstOrNull { it !in triedModels && it !in deadModels && !isModelCoolingDown(it) }
            ?: combined.firstOrNull { it !in triedModels && it !in deadModels }
        return healthyNext to fetchedNow
    }

    private fun rememberWorkingModel(endpoint: String, preferPro: Boolean) {
        if (endpoint.contains("image") || endpoint.contains("veo")) return
        overloadedUntilMs.remove(endpoint)
        deadModels.remove(endpoint)
        if (preferPro) {
            cachedWorkingProModel = endpoint
        }
        if (endpoint.contains("flash", ignoreCase = true) || cachedWorkingFlashModel == null) {
            cachedWorkingFlashModel = endpoint
        }
    }

    private fun isThinkingConfigRejected(code: Int, body: String?): Boolean {
        if (code != 400) return false
        val b = body?.lowercase() ?: return false
        return b.contains("thinking") || b.contains("thinkingconfig") || b.contains("thinking_config")
    }

    private fun isToolsConfigRejected(code: Int, body: String?): Boolean {
        if (code != 400) return false
        val b = body?.lowercase() ?: return false
        return b.contains("google_search") || b.contains("googlesearch") || b.contains("tools") || b.contains("grounding")
    }

    // ---------------------------------------------------------------- errors

    private fun isModelMissing(code: Int, body: String?): Boolean {
        if (code == 404) return true
        val b = body?.lowercase() ?: return false
        return code == 400 && (
            b.contains("is not found") ||
                b.contains("no longer available") ||
                b.contains("not supported for generatecontent")
            )
    }

    private fun isOverloadedOrQuota(code: Int, body: String?): Boolean {
        if (code in RETRYABLE_CODES) return true
        val b = body?.lowercase() ?: return false
        return b.contains("high demand") || b.contains("overloaded") || b.contains("unavailable") || b.contains("resource_exhausted")
    }

    private fun friendlyError(code: Int, body: String?): String {
        val apiMsg = try {
            JSONObject(body ?: "").optJSONObject("error")?.optString("message")
        } catch (e: Exception) {
            null
        }
        val base = when {
            code == 400 && apiMsg?.contains("API key", ignoreCase = true) == true ->
                "Your Nexora Smart AI API key is invalid. Check GEMINI_API_KEY."
            code == 400 -> "Nexora Smart AI rejected the request (400)."
            code == 401 || code == 403 ->
                "Nexora Smart AI API key is invalid, restricted, or lacks permission (HTTP $code)."
            code == 404 -> "That model is not available for your API key (404)."
            code == 429 -> "Rate limit or free quota reached (429). Wait a moment and retry."
            code in 500..599 -> "All Nexora AI models are temporarily busy (HTTP $code). Please retry in a few seconds."
            else -> "Nexora Smart AI API error (HTTP $code)."
        }
        return if (!apiMsg.isNullOrBlank()) "$base\n\nDetails: ${apiMsg.take(300)}" else base
    }

    private fun emptyReasonMessage(finishReason: String?): String = when (finishReason) {
        "MAX_TOKENS" -> "The answer was cut off by the token limit before any text was produced. Try a shorter request."
        "SAFETY", "PROHIBITED_CONTENT", "BLOCKLIST", "SPII", "IMAGE_SAFETY" ->
            "The request was blocked by Nexora Smart AI's safety filters. Try rephrasing it."
        else -> "The model returned an empty response. Try rephrasing your request."
    }

    /**
     * Ensures fast low-latency defaults: sets thinkingBudget = 0 when caller omitted thinkingConfig
     * (so Gemini 2.5 Flash responds in <1s instead of spending 5-15s on hidden dynamic thinking)
     * and preserves caller's maxOutputTokens (defaulting to 4096).
     */
    private fun NexoraAiRequest.withSaneDefaults(endpoint: String = PRIMARY_FAST_MODEL): NexoraAiRequest {
        val cfg = generationConfig ?: NexoraAiGenerationConfig()
        if (cfg.responseModalities != null) return this // image / audio requests: leave untouched
        val tokens = (cfg.maxOutputTokens ?: 4096).coerceIn(128, 16384)
        val effectiveThinking = when {
            endpoint in thinkingUnsupportedModels -> null
            cfg.thinkingConfig != null -> cfg.thinkingConfig
            endpoint.contains("2.5-flash") -> NexoraAiThinkingConfig(includeThoughts = false, thinkingBudget = 0)
            else -> null
        }
        return copy(generationConfig = cfg.copy(maxOutputTokens = tokens, thinkingConfig = effectiveThinking))
    }

    /** Offline text-only answer when no API key is configured. Search/maps/vision are NOT faked. */
    private fun offlineText(request: NexoraAiRequest): String? {
        if (request.tools?.isNotEmpty() == true) return null
        if (request.contents.any { c -> c.parts.any { it.inlineData != null } }) return null
        val raw = request.contents.lastOrNull { it.role == "user" }
            ?.parts?.firstOrNull { it.text != null }?.text ?: return null
        if (raw.isBlank()) return null
        val systemPrompt = request.systemInstruction?.parts?.firstOrNull()?.text ?: ""
        return IntelligentAiEngine.generateAnswer(prompt = raw, systemPrompt = systemPrompt)
    }

    private fun textResponse(text: String) = NexoraAiResponse(
        candidates = listOf(
            NexoraAiCandidate(
                content = NexoraAiContent(role = "model", parts = listOf(NexoraAiPart(text = text)))
            )
        )
    )

    // ------------------------------------------------------------ one request

    private data class SingleAttemptOutcome(
        val result: Result<NexoraAiResponse>,
        val httpCode: Int = 0,
        val rawErrorBody: String? = null,
        val modelMissing: Boolean = false,
        val overloaded: Boolean = false
    )

    private suspend fun executeGenerate(endpointModel: String, request: NexoraAiRequest): Result<NexoraAiResponse> =
        executeGenerateDetailed(endpointModel, request).result

    private suspend fun executeGenerateDetailed(
        endpointModel: String,
        request: NexoraAiRequest,
        maxRetriesOnSameModel: Int = 0
    ): SingleAttemptOutcome {
        val key = getApiKey()
        var attempt = 0
        while (true) {
            try {
                val response = apiService.generateContent(model = endpointModel, apiKey = key, request = request)
                if (response.isSuccessful) {
                    val body = response.body()
                        ?: return SingleAttemptOutcome(Result.failure(NexoraAiApiException("Empty response from Nexora Smart AI.")))
                    val cand = body.candidates?.firstOrNull()
                    val hasContent = cand?.content?.parts?.any { !it.text.isNullOrEmpty() || it.inlineData != null } == true
                    if (!hasContent) {
                        return SingleAttemptOutcome(Result.failure(NexoraAiApiException(emptyReasonMessage(cand?.finishReason))))
                    }
                    return SingleAttemptOutcome(Result.success(body), httpCode = 200)
                }
                val code = response.code()
                val err = response.errorBody()?.string()
                val overloaded = isOverloadedOrQuota(code, err)
                if (overloaded && attempt < maxRetriesOnSameModel) {
                    attempt++
                    delay(200L * attempt)
                    continue
                }
                val missing = isModelMissing(code, err)
                return SingleAttemptOutcome(
                    result = Result.failure(NexoraAiApiException(friendlyError(code, err), code, missing)),
                    httpCode = code,
                    rawErrorBody = err,
                    modelMissing = missing,
                    overloaded = overloaded
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                if (attempt < maxRetriesOnSameModel) {
                    attempt++
                    delay(250L * attempt)
                    continue
                }
                return SingleAttemptOutcome(Result.failure(NexoraAiApiException("Network problem — check your internet connection and try again.")))
            } catch (e: Exception) {
                return SingleAttemptOutcome(Result.failure(NexoraAiApiException("Unexpected error: ${e.message ?: e.javaClass.simpleName}")))
            }
        }
    }

    /**
     * Single-shot generation with fast-path caching and instant multi-model failover.
     */
    suspend fun generate(
        request: NexoraAiRequest,
        model: String = PRIMARY_FAST_MODEL
    ): Result<NexoraAiResponse> = withContext(Dispatchers.IO) {
        if (hasNoKey()) {
            val text = offlineText(request)
                ?: return@withContext Result.failure(NexoraAiApiException(NO_KEY_MESSAGE))
            return@withContext Result.success(textResponse(text))
        }
        val cacheKey = buildCacheKey(model, request)
        if (cacheKey != null) {
            val hit = fastResponseCache[cacheKey]
            if (hit != null && System.currentTimeMillis() - hit.cachedAtMs < FAST_CACHE_TTL_MS) {
                return@withContext Result.success(hit.response)
            }
        }
        val key = getApiKey()
        val preferPro = model.contains("pro", ignoreCase = true) || model.contains("reason", ignoreCase = true)
        var endpoint = resolveApiEndpointModel(model)
        var req = request.withSaneDefaults(endpoint)
        val tried = linkedSetOf<String>()
        var discoveredFetched = false
        var strippedThinking = false
        var strippedTools = false
        val maxModelHops = 4

        while (tried.size < maxModelHops) {
            tried.add(endpoint)
            val outcome = executeGenerateDetailed(
                endpointModel = endpoint,
                request = req,
                maxRetriesOnSameModel = 0
            )
            if (outcome.result.isSuccess) {
                rememberWorkingModel(endpoint, preferPro)
                if (cacheKey != null) {
                    if (fastResponseCache.size >= FAST_CACHE_MAX_ENTRIES) {
                        fastResponseCache.clear()
                    }
                    outcome.result.getOrNull()?.let { resp ->
                        fastResponseCache[cacheKey] = CachedFastReply(resp, System.currentTimeMillis())
                    }
                }
                return@withContext outcome.result
            }
            if (isThinkingConfigRejected(outcome.httpCode, outcome.rawErrorBody) && !strippedThinking && req.generationConfig?.thinkingConfig != null) {
                strippedThinking = true
                thinkingUnsupportedModels.add(endpoint)
                req = req.copy(generationConfig = req.generationConfig?.copy(thinkingConfig = null))
                tried.remove(endpoint)
                continue
            }
            if (isToolsConfigRejected(outcome.httpCode, outcome.rawErrorBody) && !strippedTools && !req.tools.isNullOrEmpty()) {
                strippedTools = true
                req = req.copy(tools = null)
                tried.remove(endpoint)
                continue
            }
            if (outcome.modelMissing || outcome.overloaded) {
                if (outcome.modelMissing) markModelDead(endpoint) else markModelOverloaded(endpoint)
                val suggested = if (outcome.modelMissing) extractSuggestedModelFromError(outcome.rawErrorBody) else null
                val (nextEndpoint, fetched) = pickNextFailoverModel(
                    apiKey = key,
                    currentEndpoint = endpoint,
                    triedModels = tried,
                    preferPro = preferPro,
                    suggestedFromError = suggested,
                    discoveredFetched = discoveredFetched
                )
                discoveredFetched = fetched
                if (nextEndpoint != null) {
                    endpoint = nextEndpoint
                    req = request.withSaneDefaults(endpoint).let { r ->
                        if (strippedTools) r.copy(tools = null) else r
                    }
                    strippedThinking = false
                    continue
                }
            }
            return@withContext outcome.result
        }
        Result.failure(NexoraAiApiException("All Nexora AI models are temporarily busy. Please retry in a moment."))
    }

    /**
     * Streams text chunk-by-chunk (SSE) with low-latency fast-first model routing and instant failover.
     */
    fun streamGenerate(
        request: NexoraAiRequest,
        model: String = "nexora-smart"
    ): Flow<String> = flow {
        if (hasNoKey()) {
            val offline = offlineText(request)
            if (offline == null) {
                emit(NO_KEY_MESSAGE)
            } else {
                emit(offline)
            }
            return@flow
        }

        val key = getApiKey()
        val adapter = moshi.adapter(NexoraAiResponse::class.java)
        val preferPro = model.contains("pro", ignoreCase = true) || model.contains("reason", ignoreCase = true)
        var endpoint = resolveApiEndpointModel(model)
        var req = request.withSaneDefaults(endpoint)
        val triedModels = linkedSetOf<String>()
        var discoveredFetched = false
        var sameModelRetryCount = 0
        var strippedThinkingConfig = false
        var strippedToolsConfig = false
        val maxModelHops = 4

        while (true) {
            triedModels.add(endpoint)
            var errorMessage: String? = null
            var retrySameModel = false
            val response = try {
                apiService.streamGenerateContent(model = endpoint, apiKey = key, request = req)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                errorMessage = "Network problem — check your internet connection and try again."
                retrySameModel = sameModelRetryCount < 1
                null
            } catch (e: Exception) {
                errorMessage = "Unexpected error: ${e.message ?: e.javaClass.simpleName}"
                null
            }

            if (response != null && !response.isSuccessful) {
                val code = response.code()
                val errBody = try { response.errorBody()?.string() } catch (e: Exception) { null }

                if (isThinkingConfigRejected(code, errBody) && !strippedThinkingConfig && req.generationConfig?.thinkingConfig != null) {
                    strippedThinkingConfig = true
                    thinkingUnsupportedModels.add(endpoint)
                    req = req.copy(generationConfig = req.generationConfig?.copy(thinkingConfig = null))
                    triedModels.remove(endpoint)
                    continue
                }
                if (isToolsConfigRejected(code, errBody) && !strippedToolsConfig && !req.tools.isNullOrEmpty()) {
                    strippedToolsConfig = true
                    req = req.copy(tools = null)
                    triedModels.remove(endpoint)
                    continue
                }

                val missing = isModelMissing(code, errBody)
                val overloaded = isOverloadedOrQuota(code, errBody)

                if ((missing || overloaded) && triedModels.size < maxModelHops) {
                    if (missing) markModelDead(endpoint) else markModelOverloaded(endpoint)
                    val suggested = if (missing) extractSuggestedModelFromError(errBody) else null
                    val (nextEndpoint, fetched) = pickNextFailoverModel(
                        apiKey = key,
                        currentEndpoint = endpoint,
                        triedModels = triedModels,
                        preferPro = preferPro,
                        suggestedFromError = suggested,
                        discoveredFetched = discoveredFetched
                    )
                    discoveredFetched = fetched
                    if (nextEndpoint != null) {
                        endpoint = nextEndpoint
                        req = request.withSaneDefaults(endpoint).let { r ->
                            if (strippedToolsConfig) r.copy(tools = null) else r
                        }
                        strippedThinkingConfig = false
                        sameModelRetryCount = 0
                        continue
                    }
                }
                errorMessage = friendlyError(code, errBody)
            }

            if (response == null || !response.isSuccessful) {
                if (retrySameModel) {
                    sameModelRetryCount++
                    delay(250L)
                    continue
                }
                // Last-resort fallback: try non-streaming generate() in case SSE streaming endpoint alone was congested
                val nonStreamFallback = generate(request = req, model = model)
                val fallbackText = nonStreamFallback.getOrNull()?.textOrNull()
                if (!fallbackText.isNullOrBlank()) {
                    emit(fallbackText)
                    return@flow
                }
                emit("⚠️ ${errorMessage ?: "Generation failed."}")
                return@flow
            }

            rememberWorkingModel(endpoint, preferPro)

            // ---- read the SSE stream (preserving native Gemini thought parts in <think>...</think>)
            val body = response.body()
            if (body == null) {
                emit("⚠️ Empty response from Nexora Smart AI.")
                return@flow
            }
            var emittedAny = false
            var inNativeThoughtBlock = false
            var finishReason: String? = null
            var streamError: IOException? = null
            val groundingLinks = linkedMapOf<String, String>() // uri -> title
            val reader = body.byteStream().bufferedReader()
            try {
                while (true) {
                    val line: String? = try {
                        reader.readLine()
                    } catch (e: IOException) {
                        streamError = e
                        null
                    }
                    if (line == null) break
                    val current = line.trim()
                    if (!current.startsWith("data:")) continue
                    val json = current.removePrefix("data:").trim()
                    if (json.isEmpty() || json == "[DONE]") continue
                    val parsed = (try { adapter.fromJson(json) } catch (e: Exception) { null }) ?: continue
                    val cand = parsed.candidates?.firstOrNull()
                    if (cand?.finishReason != null) finishReason = cand.finishReason

                    cand?.groundingMetadata?.groundingChunks?.forEach { chunk ->
                        val webUri = chunk.web?.uri?.takeIf { it.isNotBlank() }
                        val webTitle = chunk.web?.title?.takeIf { it.isNotBlank() }
                        if (webUri != null) {
                            groundingLinks[webUri] = webTitle ?: webUri
                        }
                        val mapUri = chunk.maps?.uri?.takeIf { it.isNotBlank() }
                        val mapName = chunk.maps?.placeName?.takeIf { it.isNotBlank() }
                        if (mapUri != null) {
                            groundingLinks[mapUri] = mapName ?: mapUri
                        }
                    }

                    val parts = cand?.content?.parts.orEmpty()
                    for (part in parts) {
                        val txt = part.text
                        if (txt.isNullOrEmpty()) continue
                        if (part.thought == true) {
                            if (!inNativeThoughtBlock) {
                                inNativeThoughtBlock = true
                                emit("<think>\n")
                            }
                            emittedAny = true
                            emit(txt)
                        } else {
                            if (inNativeThoughtBlock) {
                                inNativeThoughtBlock = false
                                emit("\n</think>\n\n")
                            }
                            emittedAny = true
                            emit(txt)
                        }
                    }
                }
            } finally {
                try { reader.close() } catch (e: Exception) { }
            }

            if (inNativeThoughtBlock) {
                emit("\n</think>\n")
            }

            if (groundingLinks.isNotEmpty() && emittedAny) {
                val sourcesBlock = buildString {
                    append("\n\n**Verified Sources**\n")
                    groundingLinks.entries.take(5).forEachIndexed { idx, (uri, title) ->
                        append("${idx + 1}. $title — $uri\n")
                    }
                }
                emit(sourcesBlock)
            }

            if (!emittedAny) {
                if (streamError != null && sameModelRetryCount < 1) {
                    sameModelRetryCount++
                    delay(900L)
                    continue
                }
                if (triedModels.size < maxModelHops) {
                    markModelOverloaded(endpoint)
                    val (nextEndpoint, fetched) = pickNextFailoverModel(
                        apiKey = key,
                        currentEndpoint = endpoint,
                        triedModels = triedModels,
                        preferPro = preferPro,
                        suggestedFromError = null,
                        discoveredFetched = discoveredFetched
                    )
                    discoveredFetched = fetched
                    if (nextEndpoint != null) {
                        endpoint = nextEndpoint
                        sameModelRetryCount = 0
                        continue
                    }
                }
                emit("⚠️ ${emptyReasonMessage(finishReason)}")
            } else if (streamError != null) {
                emit("\n\n⚠️ Connection lost while generating — tap regenerate to continue.")
            } else if (finishReason == "MAX_TOKENS") {
                emit("\n\n⚠️ The answer hit the length limit. Ask me to \"continue\" to get the rest.")
            }
            return@flow
        }
    }.catch { e ->
        if (e is CancellationException) throw e
        emit("⚠️ Generation failed: ${e.message ?: e.javaClass.simpleName}")
    }.flowOn(Dispatchers.IO)

    // ----------------------------------------------------------------- images

    private val IMAGE_MODELS = listOf(
        "gemini-2.5-flash-image",
        "gemini-3.1-flash-image-preview"
    )

    private suspend fun runImageRequest(request: NexoraAiRequest): Result<Pair<NexoraAiInlineData, String?>> {
        var lastError: Exception = NexoraAiApiException("Image generation failed.")
        for (m in IMAGE_MODELS) {
            val r = executeGenerate(m, request)
            val resp = r.getOrNull()
            val parts = resp?.candidates?.firstOrNull()?.content?.parts
            val inline = parts?.firstOrNull { it.inlineData != null && it.inlineData.data.isNotBlank() }?.inlineData
            if (inline != null) {
                val text = parts?.firstOrNull { !it.text.isNullOrBlank() }?.text
                return Result.success(inline to text)
            }
            val ex = r.exceptionOrNull()
            if (ex is NexoraAiApiException) {
                lastError = ex
                // Key/quota problems will not be fixed by another model
                if (ex.httpCode == 401 || ex.httpCode == 403 || ex.httpCode == 429) break
            } else if (r.isSuccess) {
                lastError = NexoraAiApiException("The model answered with text but no image. Try a more visual prompt.")
            }
        }
        return Result.failure(lastError)
    }

    private fun offlineArtworkBase64(prompt: String, aspectRatio: String, png: Boolean): String {
        val bitmap = com.example.util.DeviceMediaFileManager.synthesizeArtwork(
            prompt = prompt,
            style = "Photorealistic",
            aspectRatio = aspectRatio
        )
        val out = java.io.ByteArrayOutputStream()
        if (png) bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 95, out)
        else bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, out)
        return android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP)
    }

    suspend fun generateImageWithOutput(
        prompt: String,
        aspectRatio: String = "1:1",
        imageSize: String = "1K",
        offlineSubject: String? = null
    ): Result<NexoraAiImageOutput> = withContext(Dispatchers.IO) {
        if (hasNoKey()) {
            return@withContext Result.success(
                NexoraAiImageOutput(
                    dataUrl = "data:image/png;base64,${offlineArtworkBase64(offlineSubject ?: prompt, aspectRatio, true)}",
                    text = "Offline preview drawn from your prompt. Add GEMINI_API_KEY (Secrets panel or .env) to generate real AI images.",
                    model = "offline-preview"
                )
            )
        }
        val request = NexoraAiRequest(
            contents = listOf(NexoraAiContent(role = "user", parts = listOf(NexoraAiPart(text = prompt)))),
            generationConfig = NexoraAiGenerationConfig(
                responseModalities = listOf("TEXT", "IMAGE"),
                imageConfig = NexoraAiImageConfig(aspectRatio = aspectRatio, imageSize = imageSize)
            )
        )
        runImageRequest(request).map { (inline, text) ->
            val mime = inline.mimeType.ifBlank { "image/png" }
            NexoraAiImageOutput(dataUrl = "data:$mime;base64,${inline.data}", text = text)
        }
    }

    suspend fun generateImage(
        prompt: String,
        aspectRatio: String = "1:1",
        imageSize: String = "1K"
    ): Result<String> {
        return generateImageWithOutput(prompt, aspectRatio, imageSize).map { it.dataUrl }
    }

    /** Image generation and editing. Returns raw base64 image data. */
    suspend fun generateOrEditImage(
        prompt: String,
        baseImageBase64: String? = null,
        aspectRatio: String = "1:1",
        imageSize: String = "1K"
    ): Result<String> = withContext(Dispatchers.IO) {
        if (hasNoKey()) {
            return@withContext Result.success(offlineArtworkBase64(prompt, aspectRatio, false))
        }
        val parts = mutableListOf<NexoraAiPart>()
        if (!baseImageBase64.isNullOrBlank()) {
            val clean = if (baseImageBase64.contains("base64,")) baseImageBase64.substringAfter("base64,") else baseImageBase64
            parts.add(NexoraAiPart(inlineData = NexoraAiInlineData(mimeType = "image/jpeg", data = clean)))
        }
        parts.add(NexoraAiPart(text = prompt))
        val request = NexoraAiRequest(
            contents = listOf(NexoraAiContent(role = "user", parts = parts)),
            generationConfig = NexoraAiGenerationConfig(
                responseModalities = listOf("TEXT", "IMAGE"),
                imageConfig = NexoraAiImageConfig(aspectRatio = aspectRatio, imageSize = imageSize)
            )
        )
        runImageRequest(request).map { (inline, _) -> inline.data }
    }

    // ------------------------------------------------------------------ music

    suspend fun generateMusic(
        prompt: String,
        isShortClip: Boolean = true,
        genre: String = "",
        mood: String = "",
        tempoBpm: Int = 120
    ): Result<String> = withContext(Dispatchers.IO) {
        if (hasNoKey()) {
            val wav = com.example.util.DeviceMediaFileManager.synthesizeMusicWav(
                genre = genre.ifBlank { "Lo-Fi" },
                mood = mood.ifBlank { "Focused" },
                tempoBpm = tempoBpm,
                durationSeconds = if (isShortClip) 12 else 24
            )
            return@withContext Result.success(android.util.Base64.encodeToString(wav, android.util.Base64.NO_WRAP))
        }
        val model = if (isShortClip) "lyria-3-clip-preview" else "lyria-3-pro-preview"
        val fullPrompt = buildString {
            append("Create an audio track: ").append(prompt)
            if (genre.isNotBlank()) append(", Genre: ").append(genre)
            if (mood.isNotBlank()) append(", Mood: ").append(mood)
            append(", Tempo: ").append(tempoBpm).append(" BPM.")
            if (isShortClip) append(" Duration: up to 30 seconds.") else append(" Duration: Full-length composition.")
        }
        val request = NexoraAiRequest(
            contents = listOf(NexoraAiContent(role = "user", parts = listOf(NexoraAiPart(text = fullPrompt)))),
            generationConfig = NexoraAiGenerationConfig(responseModalities = listOf("AUDIO"))
        )
        val result = executeGenerate(model, request)
        val audio = result.getOrNull()?.candidates?.firstOrNull()?.content?.parts
            ?.firstOrNull { it.inlineData != null && it.inlineData.data.isNotBlank() }?.inlineData?.data
        if (audio != null) Result.success(audio)
        else Result.failure(result.exceptionOrNull() ?: NexoraAiApiException("Music generation returned no audio."))
    }

    // ------------------------------------------------------------------ video

    private val videoClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .readTimeout(120, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Real Nexora Video generation: start long-running operation, poll until done, download the mp4.
     * Returns the absolute path of the saved video file.
     */
    suspend fun generateVideo(
        prompt: String,
        baseImageBase64: String? = null,
        aspectRatio: String = "16:9",
        outputDir: File = File(System.getProperty("java.io.tmpdir") ?: "/data/local/tmp")
    ): Result<String> = withContext(Dispatchers.IO) {
        if (hasNoKey()) return@withContext Result.failure(NexoraAiApiException(NO_KEY_MESSAGE))
        val key = getApiKey()
        val jsonType = "application/json".toMediaType()
        try {
            val instance = JSONObject().put("prompt", prompt)
            if (!baseImageBase64.isNullOrBlank()) {
                val clean = if (baseImageBase64.contains("base64,")) baseImageBase64.substringAfter("base64,") else baseImageBase64
                instance.put("image", JSONObject().put("bytesBase64Encoded", clean).put("mimeType", "image/jpeg"))
            }
            val payload = JSONObject()
                .put("instances", JSONArray().put(instance))
                .put("parameters", JSONObject().put("aspectRatio", if (aspectRatio == "9:16") "9:16" else "16:9"))

            val startReq = Request.Builder()
                .url("${BASE_URL}v1beta/models/veo-3.1-fast-generate-preview:predictLongRunning")
                .header("x-goog-api-key", key)
                .post(payload.toString().toRequestBody(jsonType))
                .build()
            val opName = videoClient.newCall(startReq).execute().use { r ->
                val text = r.body?.string()
                if (!r.isSuccessful) {
                    return@withContext Result.failure(NexoraAiApiException(friendlyError(r.code, text), r.code))
                }
                JSONObject(text ?: "{}").optString("name")
            }
            if (opName.isBlank()) {
                return@withContext Result.failure(NexoraAiApiException("Video service did not return an operation id."))
            }

            // Poll up to ~8 minutes
            var videoUri: String? = null
            for (i in 0 until 60) {
                delay(8000)
                val pollReq = Request.Builder()
                    .url("${BASE_URL}v1beta/$opName")
                    .header("x-goog-api-key", key)
                    .get()
                    .build()
                val done = videoClient.newCall(pollReq).execute().use { r ->
                    val text = r.body?.string()
                    if (!r.isSuccessful) {
                        return@withContext Result.failure(NexoraAiApiException(friendlyError(r.code, text), r.code))
                    }
                    val obj = JSONObject(text ?: "{}")
                    if (obj.optBoolean("done", false)) {
                        val err = obj.optJSONObject("error")
                        if (err != null) {
                            return@withContext Result.failure(NexoraAiApiException("Video generation failed: ${err.optString("message")}"))
                        }
                        val samples = obj.optJSONObject("response")
                            ?.optJSONObject("generateVideoResponse")
                            ?.optJSONArray("generatedSamples")
                        videoUri = samples?.optJSONObject(0)?.optJSONObject("video")?.optString("uri")
                        true
                    } else false
                }
                if (done) break
            }
            val uri = videoUri
            if (uri.isNullOrBlank()) {
                return@withContext Result.failure(
                    NexoraAiApiException("Video was not produced (it may have been blocked by safety filters, or timed out). Try a different prompt.")
                )
            }

            outputDir.mkdirs()
            val outFile = File(outputDir, "veo_${System.currentTimeMillis()}.mp4")
            val dlReq = Request.Builder().url(uri).header("x-goog-api-key", key).get().build()
            videoClient.newCall(dlReq).execute().use { r ->
                val bodyStream = r.body?.byteStream()
                if (!r.isSuccessful || bodyStream == null) {
                    return@withContext Result.failure(NexoraAiApiException("Could not download the generated video (HTTP ${r.code}).", r.code))
                }
                outFile.outputStream().use { out -> bodyStream.copyTo(out) }
            }
            Result.success(outFile.absolutePath)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(NexoraAiApiException("Network problem during video generation — try again."))
        } catch (e: Exception) {
            Result.failure(NexoraAiApiException("Video generation error: ${e.message ?: e.javaClass.simpleName}"))
        }
    }

    // ---------------------------------------------------------- transcription

    suspend fun transcribeAudio(
        audioBase64: String,
        mimeType: String = "audio/wav"
    ): Result<String> = withContext(Dispatchers.IO) {
        if (hasNoKey()) return@withContext Result.failure(NexoraAiApiException(NO_KEY_MESSAGE))
        val request = NexoraAiRequest(
            contents = listOf(
                NexoraAiContent(
                    role = "user",
                    parts = listOf(
                        NexoraAiPart(text = "Transcribe the spoken audio verbatim with clear punctuation. Output only the transcript."),
                        NexoraAiPart(inlineData = NexoraAiInlineData(mimeType = mimeType, data = audioBase64))
                    )
                )
            )
        )
        generate(request, model = PRIMARY_FAST_MODEL).mapCatching { resp ->
            resp.textOrNull() ?: throw NexoraAiApiException("No speech was detected in the audio.")
        }
    }
}
