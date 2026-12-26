package com.ustaka.toolbox.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.ustaka.toolbox.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdate(
    val version: String,
    val apkUrl: String,
    val releaseUrl: String,
    val notes: String
)

object UpdateManager {
    suspend fun check(): AppUpdate? = withContext(Dispatchers.IO) {
        val repository = BuildConfig.GITHUB_REPOSITORY
        require(!repository.startsWith("YOUR_GITHUB")) {
            "Сначала укажи GitHub-репозиторий в настройках сборки."
        }
        val connection = (URL("https://api.github.com/repos/$repository/releases/latest")
            .openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 12000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("GitHub вернул HTTP ${connection.responseCode}")
            }
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val tag = json.optString("tag_name").removePrefix("v")
            val apk = json.optJSONArray("assets")
                ?.let { assets -> (0 until assets.length()).map { assets.getJSONObject(it) } }
                ?.firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) }
                ?.optString("browser_download_url")
                .orEmpty()
            if (tag.isBlank() || apk.isBlank() || !isNewer(tag, BuildConfig.VERSION_NAME)) null
            else AppUpdate(tag, apk, json.optString("html_url"), json.optString("body"))
        } finally {
            connection.disconnect()
        }
    }

    fun openDownload(context: Context, update: AppUpdate) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun isNewer(remote: String, current: String): Boolean {
        fun parts(value: String) = value.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val a = parts(remote)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val left = a.getOrElse(i) { 0 }
            val right = b.getOrElse(i) { 0 }
            if (left != right) return left > right
        }
        return false
    }
}
