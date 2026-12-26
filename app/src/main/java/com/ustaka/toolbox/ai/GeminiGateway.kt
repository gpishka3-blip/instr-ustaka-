package com.ustaka.toolbox.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Calls a user-owned HTTPS proxy. Never put a Gemini API key in the Android APK. */
object GeminiGateway {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun ask(endpoint: String, prompt: String): String = withContext(Dispatchers.IO) {
        require(endpoint.startsWith("https://")) { "Используй HTTPS-адрес защищённого сервера" }
        val body = JSONObject().put("prompt", prompt).put("app", "USTAKA_TOOLBOX").toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder().url(endpoint).post(body).build()
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) error("Сервер вернул HTTP ${response.code}: ${text.take(300)}")
            val json = JSONObject(text)
            json.optString("answer").ifBlank { json.optString("text").ifBlank { text } }
        }
    }
}
