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
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            // Never log request URLs (they carry the API key) in release builds
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })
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

    fun resolveApiEndpointModel(model: String): String {
        val lower = model.lowercase().trim()
        return when {
            lower == "gemini-nano-banana-2.1" || lower == "nano-banana-2.1" || lower == "banana" -> "gemini-nano-banana-2.1"
            lower == "gemini-2.5-flash-image" || lower == "gemini-3.1-flash-image-preview" || lower == "nexora-image" || lower == "image" -> "gemini-nano-banana-2.1"
            lower == "nexora-smart" || lower == "nexora-fast" || lower == "fast" || lower == "quantum-fast" -> "gemini-3.5-flash"
            lower == "nexora-reasoning" || lower == "reasoning" || lower == "deep-thinking" || lower == "world-best-thinking" -> "gemini-3.1-pro-preview"
            lower == "nexora-vision" -> "gemini-3.1-flash-image-preview"
            lower == "nexora-creative" -> "gemini-3.1-pro-preview"
            lower == "claude-3-7-sonnet" || lower == "deepseek-r1" || lower == "gpt-4o" -> "gemini-3.1-pro-preview"
            lower == "veo-fast" || lower == "video" -> "veo-3.1-fast-generate-preview"
            lower == "veo-hd" -> "veo-3.1-generate-preview"
            // Live/audio-only models cannot serve generateContent text requests
            lower.contains("live") -> "gemini-3.5-flash"
            model.startsWith("gemini-") || model.startsWith("veo-") -> model
            else -> "gemini-3.5-flash"
        }
    }

    /** Stable model used when a preview/unknown model id is rejected with 404. */
    private fun fallbackModel(endpoint: String): String = when {
        endpoint.contains("image") -> "gemini-2.5-flash-image"
        endpoint.contains("pro") -> "gemini-2.5-pro"
        else -> "gemini-2.5-flash"
    }

    // ---------------------------------------------------------------- errors

    private fun isModelMissing(code: Int, body: String?): Boolean {
        if (code == 404) return true
        val b = body?.lowercase() ?: return false
        return code == 400 && (b.contains("is not found") || b.contains("not supported for generatecontent"))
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
            code == 429 -> "Rate limit or free quota reached (429). Wait a minute and retry, or enable billing."
            code in 500..599 -> "Nexora Smart AI is temporarily overloaded (HTTP $code). Please retry."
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

    /** Thinking models spend output tokens on reasoning; a low cap truncates or empties answers. */
    private fun NexoraAiRequest.withSaneDefaults(): NexoraAiRequest {
        val cfg = generationConfig ?: NexoraAiGenerationConfig()
        if (cfg.responseModalities != null) return this // image / audio requests: leave untouched
        val tokens = maxOf(cfg.maxOutputTokens ?: 0, 16384)
        return copy(generationConfig = cfg.copy(maxOutputTokens = tokens))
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

    private suspend fun executeGenerate(endpointModel: String, request: NexoraAiRequest): Result<NexoraAiResponse> {
        val key = getApiKey()
        var attempt = 0
        while (true) {
            try {
                val response = apiService.generateContent(model = endpointModel, apiKey = key, request = request)
                if (response.isSuccessful) {
                    val body = response.body()
                        ?: return Result.failure(NexoraAiApiException("Empty response from Nexora Smart AI."))
                    val cand = body.candidates?.firstOrNull()
                    val hasContent = cand?.content?.parts?.any { !it.text.isNullOrEmpty() || it.inlineData != null } == true
                    if (!hasContent) {
                        return Result.failure(NexoraAiApiException(emptyReasonMessage(cand?.finishReason)))
                    }
                    return Result.success(body)
                }
                val code = response.code()
                val err = response.errorBody()?.string()
                if (code in RETRYABLE_CODES && attempt < 2) {
                    attempt++
                    delay(1500L * attempt)
                    continue
                }
                return Result.failure(NexoraAiApiException(friendlyError(code, err), code, isModelMissing(code, err)))
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                if (attempt < 2) {
                    attempt++
                    delay(1500L * attempt)
                    continue
                }
                return Result.failure(NexoraAiApiException("Network problem — check your internet connection and try again."))
            } catch (e: Exception) {
                return Result.failure(NexoraAiApiException("Unexpected error: ${e.message ?: e.javaClass.simpleName}"))
            }
        }
    }

    /**
     * Single-shot generation. Returns a real failure (with a readable message) instead of fake text.
     */
    suspend fun generate(
        request: NexoraAiRequest,
        model: String = "gemini-3.5-flash"
    ): Result<NexoraAiResponse> = withContext(Dispatchers.IO) {
        if (hasNoKey()) {
            val text = offlineText(request)
                ?: return@withContext Result.failure(NexoraAiApiException(NO_KEY_MESSAGE))
            return@withContext Result.success(textResponse(text))
        }
        val req = request.withSaneDefaults()
        val endpoint = resolveApiEndpointModel(model)
        val first = executeGenerate(endpoint, req)
        val err = first.exceptionOrNull() as? NexoraAiApiException
        if (first.isFailure && err?.modelMissing == true) {
            val fb = fallbackModel(endpoint)
            if (fb != endpoint) return@withContext executeGenerate(fb, req)
        }
        first
    }

    /**
     * Streams text chunk-by-chunk (SSE). Errors are emitted as a readable "⚠️ ..." message.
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
                for (word in offline.split(" ")) {
                    delay(25)
                    emit("$word ")
                }
            }
            return@flow
        }

        val key = getApiKey()
        val req = request.withSaneDefaults()
        val adapter = moshi.adapter(NexoraAiResponse::class.java)
        var endpoint = resolveApiEndpointModel(model)
        var attempt = 0
        var triedFallback = false

        while (true) {
            // ---- open the connection (no emit inside try/catch)
            var errorMessage: String? = null
            var retry = false
            val response = try {
                apiService.streamGenerateContent(model = endpoint, apiKey = key, request = req)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                errorMessage = "Network problem — check your internet connection and try again."
                retry = attempt < 2
                null
            } catch (e: Exception) {
                errorMessage = "Unexpected error: ${e.message ?: e.javaClass.simpleName}"
                null
            }

            if (response != null && !response.isSuccessful) {
                val code = response.code()
                val errBody = try { response.errorBody()?.string() } catch (e: Exception) { null }
                if (code in RETRYABLE_CODES && attempt < 2) {
                    retry = true
                } else if (isModelMissing(code, errBody) && !triedFallback && fallbackModel(endpoint) != endpoint) {
                    triedFallback = true
                    endpoint = fallbackModel(endpoint)
                    continue
                }
                errorMessage = friendlyError(code, errBody)
            }

            if (response == null || !response.isSuccessful) {
                if (retry) {
                    attempt++
                    delay(1500L * attempt)
                    continue
                }
                emit("⚠️ ${errorMessage ?: "Generation failed."}")
                return@flow
            }

            // ---- read the stream
            val body = response.body()
            if (body == null) {
                emit("⚠️ Empty response from Nexora Smart AI.")
                return@flow
            }
            var emittedAny = false
            var finishReason: String? = null
            var streamError: IOException? = null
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
                    val chunk = cand?.content?.parts
                        ?.filter { it.thought != true && !it.text.isNullOrEmpty() }
                        ?.joinToString("") { it.text ?: "" }
                    if (!chunk.isNullOrEmpty()) {
                        emittedAny = true
                        emit(chunk)
                    }
                }
            } finally {
                try { reader.close() } catch (e: Exception) { }
            }

            if (!emittedAny) {
                if (streamError != null && attempt < 2) {
                    attempt++
                    delay(1500L * attempt)
                    continue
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
        "gemini-nano-banana-2.1",
        "gemini-3.1-flash-image-preview",
        "gemini-2.5-flash-image"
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
        generate(request, model = "gemini-3.5-flash").mapCatching { resp ->
            resp.textOrNull() ?: throw NexoraAiApiException("No speech was detected in the audio.")
        }
    }
}
