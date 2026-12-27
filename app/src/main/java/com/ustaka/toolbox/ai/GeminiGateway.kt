package com.ustaka.toolbox.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Calls a user-owned HTTPS Cloudflare Worker proxy. Never store a Gemini API key inside the APK. */
object GeminiGateway {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun sanitizeUrl(url: String): String =
        url.trim().substringBefore("](").trimEnd(']', ')', '/')

    fun isValidHttpsUrl(url: String): Boolean {
        val trimmed = sanitizeUrl(url)
        return trimmed.startsWith("https://") && trimmed.length > 10
    }

    suspend fun checkHealth(endpoint: String): String = withContext(Dispatchers.IO) {
        val cleanEndpoint = sanitizeUrl(endpoint)
        require(isValidHttpsUrl(cleanEndpoint)) { "Используй HTTPS-адрес Cloudflare Worker" }
        val request = Request.Builder()
            .url(cleanEndpoint)
            .header("User-Agent", "INSTRO-PRO/Android")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("Worker вернул HTTP ${response.code}: ${text.take(200)}")
            }
            val json = try { JSONObject(text) } catch (_: Exception) { null }
            val status = json?.optString("status").orEmpty()
            val model = json?.optString("model").orEmpty()
            if (status == "ok") {
                "Сервер доступен${if (model.isNotBlank()) " (модель: $model)" else ""}"
            } else {
                "Ответ получен (HTTP ${response.code})"
            }
        }
    }

    suspend fun ask(endpoint: String, prompt: String, lang: String = "ru"): String =
        askWithImage(endpoint = endpoint, prompt = prompt, imageBase64 = null, lang = lang)

    suspend fun askWithImage(
        endpoint: String,
        prompt: String,
        imageBase64: String?,
        imageMimeType: String = "image/jpeg",
        lang: String = "ru"
    ): String = withContext(Dispatchers.IO) {
        val cleanEndpoint = sanitizeUrl(endpoint)
        require(isValidHttpsUrl(cleanEndpoint)) { "Используй HTTPS-адрес защищённого сервера" }
        val payload = JSONObject()
            .put("prompt", prompt.trim())
            .put("app", "INSTRO_PRO")
            .put("lang", lang)
        if (!imageBase64.isNullOrBlank()) {
            payload.put("imageBase64", imageBase64)
            payload.put("imageMimeType", imageMimeType)
        }
        val body = payload
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(cleanEndpoint)
            .header("User-Agent", "INSTRO-PRO/Android")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("Сервер вернул HTTP ${response.code}: ${text.take(300)}")
            }
            val json = try { JSONObject(text) } catch (_: Exception) { null }
            json?.optString("answer")
                ?.ifBlank { json.optString("text") }
                ?.ifBlank { text }
                ?: text
        }
    }
}
