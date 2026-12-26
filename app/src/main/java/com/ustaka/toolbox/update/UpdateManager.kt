package com.ustaka.toolbox.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.ustaka.toolbox.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class AppUpdate(
    val version: String,
    val apkName: String,
    val apkUrl: String,
    val assetApiUrl: String,
    val releaseUrl: String,
    val notes: String,
    val sha256: String? = null,
    val sizeBytes: Long = 0L
)

sealed interface DownloadState {
    data class Progress(val percent: Int, val downloadedBytes: Long, val totalBytes: Long) : DownloadState
    data class Completed(val file: File, val shaVerified: Boolean?) : DownloadState
    data class Error(val message: String) : DownloadState
}

object UpdateManager {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun resolveRepository(userOverride: String?): String {
        val cleaned = userOverride?.trim().orEmpty()
        return if (cleaned.isNotBlank()) cleaned else BuildConfig.GITHUB_REPOSITORY
    }

    fun isRepositoryConfigured(repository: String): Boolean =
        repository.contains("/") && !repository.startsWith("YOUR_GITHUB")

    private fun Request.Builder.withGitHubAuth(token: String?): Request.Builder {
        val clean = token?.trim().orEmpty()
        if (clean.isNotBlank()) {
            header("Authorization", "Bearer $clean")
        }
        return this
    }

    suspend fun check(
        repositoryOverride: String? = null,
        githubToken: String? = null
    ): AppUpdate? = withContext(Dispatchers.IO) {
        val repository = resolveRepository(repositoryOverride)
        require(isRepositoryConfigured(repository)) {
            "Укажи GitHub-репозиторий (например, username/USTAKA-TOOLBOX) в настройках обновления."
        }
        val cleanToken = githubToken?.trim().orEmpty()

        val request = Request.Builder()
            .url("https://api.github.com/repos/$repository/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .header("User-Agent", "USTAKA-TOOLBOX/${BuildConfig.VERSION_NAME} (Android)")
            .withGitHubAuth(cleanToken)
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.code == 401 || response.code == 403) {
                error("Доступ отклонён (HTTP ${response.code}). Проверь Fine-Grained токен (Contents: Read-only).")
            }
            if (response.code == 404) {
                val hint = if (cleanToken.isBlank()) {
                    "Если репозиторий приватный, добавь Read-only токен в настройках (⚙️) или вынеси релизы в отдельный публичный репозиторий."
                } else {
                    "Релиз не найден. Проверь имя репозитория и что GitHub Actions уже опубликовал первый Release."
                }
                error("GitHub 404: $hint")
            }
            if (!response.isSuccessful) {
                error("GitHub вернул HTTP ${response.code}")
            }

            val json = JSONObject(body)
            val tag = json.optString("tag_name").removePrefix("v").trim()
            val assets = json.optJSONArray("assets")
                ?.let { arr -> (0 until arr.length()).map { arr.getJSONObject(it) } }
                .orEmpty()

            val apkAsset = assets.firstOrNull {
                it.optString("name").endsWith(".apk", ignoreCase = true)
            } ?: return@withContext null

            val manifestAsset = assets.firstOrNull {
                it.optString("name").equals("update-manifest.json", ignoreCase = true)
            }
            val expectedSha = manifestAsset?.let { asset ->
                val url = if (cleanToken.isNotBlank()) {
                    asset.optString("url").ifBlank { asset.optString("browser_download_url") }
                } else {
                    asset.optString("browser_download_url")
                }
                url.takeIf { it.isNotBlank() }?.let { fetchManifestSha(it, cleanToken) }
            }

            val browserUrl = apkAsset.optString("browser_download_url")
            val apiUrl = apkAsset.optString("url")
            val apkName = apkAsset.optString("name", "ustaka-toolbox-$tag.apk")
            val sizeBytes = apkAsset.optLong("size", 0L)

            if (tag.isBlank() || (browserUrl.isBlank() && apiUrl.isBlank()) || !isNewer(tag, BuildConfig.VERSION_NAME)) {
                null
            } else {
                AppUpdate(
                    version = tag,
                    apkName = apkName,
                    apkUrl = browserUrl.ifBlank { apiUrl },
                    assetApiUrl = apiUrl.ifBlank { browserUrl },
                    releaseUrl = json.optString("html_url"),
                    notes = json.optString("body"),
                    sha256 = expectedSha,
                    sizeBytes = sizeBytes
                )
            }
        }
    }

    private fun fetchManifestSha(url: String, token: String): String? = try {
        val req = Request.Builder()
            .url(url)
            .header("Accept", if (token.isNotBlank() && url.contains("/releases/assets/")) "application/octet-stream" else "application/json")
            .header("User-Agent", "USTAKA-TOOLBOX/${BuildConfig.VERSION_NAME} (Android)")
            .withGitHubAuth(token)
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val json = JSONObject(resp.body?.string().orEmpty())
            json.optString("sha256").takeIf { it.length == 64 }
        }
    } catch (_: Exception) {
        null
    }

    fun downloadApk(
        context: Context,
        update: AppUpdate,
        githubToken: String? = null
    ): Flow<DownloadState> = flow {
        try {
            val cleanToken = githubToken?.trim().orEmpty()
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { old -> if (old.extension == "apk") old.delete() }
            val targetFile = File(updatesDir, update.apkName.ifBlank { "ustaka-toolbox-${update.version}.apk" })

            // For private repos, GitHub requires downloading via API asset URL with Accept: application/octet-stream.
            // OkHttp automatically strips the Authorization header when redirecting to GitHub's S3/CDN host.
            val useApiUrl = cleanToken.isNotBlank() && update.assetApiUrl.isNotBlank()
            val targetUrl = if (useApiUrl) update.assetApiUrl else update.apkUrl

            val request = Request.Builder()
                .url(targetUrl)
                .header("Accept", if (useApiUrl) "application/octet-stream" else "*/*")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", "USTAKA-TOOLBOX/${BuildConfig.VERSION_NAME} (Android)")
                .withGitHubAuth(if (useApiUrl) cleanToken else null)
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    emit(DownloadState.Error("Ошибка скачивания APK: HTTP ${response.code}"))
                    return@flow
                }
                val body = response.body ?: run {
                    emit(DownloadState.Error("Пустой ответ при загрузке APK"))
                    return@flow
                }
                val total = if (body.contentLength() > 0) body.contentLength() else update.sizeBytes
                val digest = MessageDigest.getInstance("SHA-256")
                var downloaded = 0L
                var lastEmitPercent = -1

                body.byteStream().use { input ->
                    targetFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            downloaded += read
                            val percent = if (total > 0) ((downloaded * 100) / total).toInt().coerceIn(0, 100) else 0
                            if (percent != lastEmitPercent) {
                                lastEmitPercent = percent
                                emit(DownloadState.Progress(percent, downloaded, total))
                            }
                        }
                    }
                }

                val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                val expectedSha = update.sha256?.lowercase()
                val verified = expectedSha?.let { it == actualSha }
                if (verified == false) {
                    targetFile.delete()
                    emit(DownloadState.Error("Контрольная сумма SHA-256 не совпала. Установка отменена."))
                } else {
                    emit(DownloadState.Completed(targetFile, verified))
                }
            }
        } catch (e: Exception) {
            emit(DownloadState.Error(e.message ?: "Не удалось скачать обновление"))
        }
    }.flowOn(Dispatchers.IO)

    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }

    fun openDownload(context: Context, update: AppUpdate) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun isNewer(remote: String, current: String): Boolean {
        fun parts(value: String): List<Int> =
            value.removePrefix("v").substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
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
