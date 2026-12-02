package com.example.data.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface NexoraAiApiService {

    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String = "gemini-3.5-flash",
        @Query("key") apiKey: String,
        @Body request: NexoraAiRequest
    ): Response<NexoraAiResponse>

    @POST("v1beta/models/{model}:streamGenerateContent")
    @Streaming
    suspend fun streamGenerateContent(
        @Path("model") model: String = "gemini-3.5-flash",
        @Query("key") apiKey: String,
        @Query("alt") alt: String = "sse",
        @Body request: NexoraAiRequest
    ): Response<ResponseBody>

    @POST("v1beta/models/{model}:generateVideos")
    suspend fun generateVideos(
        @Path("model") model: String = "veo-3.1-fast-generate-preview",
        @Query("key") apiKey: String,
        @Body request: NexoraVideoRequest
    ): Response<ResponseBody>
}
