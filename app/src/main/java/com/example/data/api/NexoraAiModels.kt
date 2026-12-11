package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NexoraAiRequest(
    @Json(name = "contents") val contents: List<NexoraAiContent>,
    @Json(name = "generationConfig") val generationConfig: NexoraAiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: NexoraAiContent? = null,
    @Json(name = "tools") val tools: List<NexoraAiTool>? = null,
    @Json(name = "safetySettings") val safetySettings: List<NexoraAiSafetySetting>? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiTool(
    @Json(name = "googleSearch") val googleSearch: Map<String, String>? = null,
    @Json(name = "googleMaps") val googleMaps: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiContent(
    @Json(name = "role") val role: String? = null, // "user", "model"
    @Json(name = "parts") val parts: List<NexoraAiPart>
)

@JsonClass(generateAdapter = true)
data class NexoraAiPart(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: NexoraAiInlineData? = null,
    @Json(name = "thought") val thought: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiInlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String // Base64 encoded
)

@JsonClass(generateAdapter = true)
data class NexoraAiGenerationConfig(
    @Json(name = "temperature") val temperature: Float? = 0.7f,
    @Json(name = "topP") val topP: Float? = 0.95f,
    @Json(name = "topK") val topK: Int? = 40,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = 4096,
    @Json(name = "responseModalities") val responseModalities: List<String>? = null,
    @Json(name = "imageConfig") val imageConfig: NexoraAiImageConfig? = null,
    @Json(name = "speechConfig") val speechConfig: NexoraAiSpeechConfig? = null,
    @Json(name = "thinkingConfig") val thinkingConfig: NexoraAiThinkingConfig? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiThinkingConfig(
    @Json(name = "includeThoughts") val includeThoughts: Boolean = true,
    @Json(name = "thinkingBudget") val thinkingBudget: Int? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiImageConfig(
    @Json(name = "aspectRatio") val aspectRatio: String? = "1:1",
    @Json(name = "imageSize") val imageSize: String? = "1K"
)

@JsonClass(generateAdapter = true)
data class NexoraAiSpeechConfig(
    @Json(name = "voiceConfig") val voiceConfig: NexoraAiVoiceConfig? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiVoiceConfig(
    @Json(name = "prebuiltVoiceConfig") val prebuiltVoiceConfig: NexoraAiPrebuiltVoiceConfig? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiPrebuiltVoiceConfig(
    @Json(name = "voiceName") val voiceName: String = "Kore"
)

@JsonClass(generateAdapter = true)
data class NexoraAiSafetySetting(
    @Json(name = "category") val category: String,
    @Json(name = "threshold") val threshold: String
)

@JsonClass(generateAdapter = true)
data class NexoraAiResponse(
    @Json(name = "candidates") val candidates: List<NexoraAiCandidate>? = null,
    @Json(name = "usageMetadata") val usageMetadata: NexoraAiUsageMetadata? = null,
    @Json(name = "error") val error: NexoraAiError? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiCandidate(
    @Json(name = "content") val content: NexoraAiContent? = null,
    @Json(name = "finishReason") val finishReason: String? = null,
    @Json(name = "groundingMetadata") val groundingMetadata: NexoraAiGroundingMetadata? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiGroundingMetadata(
    @Json(name = "webSearchQueries") val webSearchQueries: List<String>? = null,
    @Json(name = "groundingChunks") val groundingChunks: List<NexoraAiGroundingChunk>? = null,
    @Json(name = "searchEntryPoint") val searchEntryPoint: NexoraAiSearchEntryPoint? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiGroundingChunk(
    @Json(name = "web") val web: NexoraAiWebChunk? = null,
    @Json(name = "maps") val maps: NexoraAiMapsChunk? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiWebChunk(
    @Json(name = "uri") val uri: String? = null,
    @Json(name = "title") val title: String? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiMapsChunk(
    @Json(name = "placeName") val placeName: String? = null,
    @Json(name = "address") val address: String? = null,
    @Json(name = "uri") val uri: String? = null,
    @Json(name = "rating") val rating: Float? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiSearchEntryPoint(
    @Json(name = "renderedContent") val renderedContent: String? = null
)

@JsonClass(generateAdapter = true)
data class NexoraAiUsageMetadata(
    @Json(name = "promptTokenCount") val promptTokenCount: Int? = 0,
    @Json(name = "candidatesTokenCount") val candidatesTokenCount: Int? = 0,
    @Json(name = "totalTokenCount") val totalTokenCount: Int? = 0
)

@JsonClass(generateAdapter = true)
data class NexoraAiError(
    @Json(name = "code") val code: Int? = 0,
    @Json(name = "message") val message: String? = null,
    @Json(name = "status") val status: String? = null
)

// --- Nexora Video Video Generation Models ---
@JsonClass(generateAdapter = true)
data class NexoraVideoRequest(
    @Json(name = "prompt") val prompt: String,
    @Json(name = "image") val image: NexoraAiInlineData? = null,
    @Json(name = "config") val config: NexoraVideoConfig? = null
)

@JsonClass(generateAdapter = true)
data class NexoraVideoConfig(
    @Json(name = "aspectRatio") val aspectRatio: String = "16:9", // "16:9" or "9:16"
    @Json(name = "resolution") val resolution: String = "1080p",
    @Json(name = "numberOfVideos") val numberOfVideos: Int = 1,
    @Json(name = "durationSeconds") val durationSeconds: Int = 5
)
