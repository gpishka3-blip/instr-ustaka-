package com.ustaka.toolbox.data

import android.content.Context
import com.ustaka.toolbox.BuildConfig
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "ustaka_toolbox_prefs")

data class HistoryEntry(
    val id: Long,
    val category: String,
    val text: String,
    val timestampMs: Long
)

data class AppPrefs(
    val githubRepository: String = "",
    val githubToken: String = "",
    val autoUpdateEnabled: Boolean = true,
    val lastUpdateCheckMs: Long = 0L,
    val geminiEndpoint: String = BuildConfig.GEMINI_ENDPOINT,
    val language: String = "ru",
    val levelOffsetPitchDeg: Double = 0.0,
    val levelOffsetRollDeg: Double = 0.0,
    val history: List<HistoryEntry> = emptyList()
)

object AppPreferencesStore {
    private val KEY_GITHUB_REPO = stringPreferencesKey("github_repository")
    private val KEY_GITHUB_TOKEN = stringPreferencesKey("github_token_readonly")
    private val KEY_AUTO_UPDATE = booleanPreferencesKey("auto_update_enabled")
    private val KEY_LAST_CHECK = longPreferencesKey("last_update_check_ms")
    private val KEY_GEMINI_ENDPOINT = stringPreferencesKey("gemini_endpoint")
    private val KEY_LANGUAGE = stringPreferencesKey("app_language")
    private val KEY_LEVEL_PITCH = doublePreferencesKey("level_offset_pitch")
    private val KEY_LEVEL_ROLL = doublePreferencesKey("level_offset_roll")
    private val KEY_HISTORY = stringPreferencesKey("history_json")
    private const val MAX_HISTORY = 100

    fun observe(context: Context): Flow<AppPrefs> = context.dataStore.data.map { prefs ->
        AppPrefs(
            githubRepository = prefs[KEY_GITHUB_REPO].orEmpty(),
            githubToken = prefs[KEY_GITHUB_TOKEN].orEmpty(),
            autoUpdateEnabled = prefs[KEY_AUTO_UPDATE] ?: true,
            lastUpdateCheckMs = prefs[KEY_LAST_CHECK] ?: 0L,
            geminiEndpoint = prefs[KEY_GEMINI_ENDPOINT]?.takeIf { it.isNotBlank() } ?: BuildConfig.GEMINI_ENDPOINT,
            language = prefs[KEY_LANGUAGE] ?: "ru",
            levelOffsetPitchDeg = prefs[KEY_LEVEL_PITCH] ?: 0.0,
            levelOffsetRollDeg = prefs[KEY_LEVEL_ROLL] ?: 0.0,
            history = decodeHistory(prefs[KEY_HISTORY].orEmpty())
        )
    }

    suspend fun snapshot(context: Context): AppPrefs = observe(context).first()

    suspend fun setGithubRepository(context: Context, repo: String) {
        context.dataStore.edit { it[KEY_GITHUB_REPO] = repo.trim() }
    }

    suspend fun setGithubToken(context: Context, token: String) {
        context.dataStore.edit { it[KEY_GITHUB_TOKEN] = token.trim() }
    }

    suspend fun setAutoUpdateEnabled(context: Context, enabled: Boolean) {
        context.dataStore.edit { it[KEY_AUTO_UPDATE] = enabled }
    }

    suspend fun setLastUpdateCheckMs(context: Context, timestampMs: Long) {
        context.dataStore.edit { it[KEY_LAST_CHECK] = timestampMs }
    }

    suspend fun setLanguage(context: Context, langCode: String) {
        context.dataStore.edit { it[KEY_LANGUAGE] = if (langCode == "uz") "uz" else "ru" }
    }

    suspend fun setGeminiEndpoint(context: Context, endpoint: String) {
        context.dataStore.edit { it[KEY_GEMINI_ENDPOINT] = endpoint.trim() }
    }

    suspend fun setLevelCalibration(context: Context, pitchDeg: Double, rollDeg: Double) {
        context.dataStore.edit {
            it[KEY_LEVEL_PITCH] = pitchDeg
            it[KEY_LEVEL_ROLL] = rollDeg
        }
    }

    suspend fun addHistory(context: Context, category: String, text: String) {
        context.dataStore.edit { prefs ->
            val current = decodeHistory(prefs[KEY_HISTORY].orEmpty())
            val next = listOf(
                HistoryEntry(
                    id = System.currentTimeMillis(),
                    category = category,
                    text = text,
                    timestampMs = System.currentTimeMillis()
                )
            ) + current
            prefs[KEY_HISTORY] = encodeHistory(next.take(MAX_HISTORY))
        }
    }

    suspend fun deleteHistoryItem(context: Context, id: Long) {
        context.dataStore.edit { prefs ->
            val filtered = decodeHistory(prefs[KEY_HISTORY].orEmpty()).filterNot { it.id == id }
            prefs[KEY_HISTORY] = encodeHistory(filtered)
        }
    }

    suspend fun clearHistory(context: Context) {
        context.dataStore.edit { it[KEY_HISTORY] = "[]" }
    }

    private fun encodeHistory(list: List<HistoryEntry>): String {
        val arr = JSONArray()
        list.forEach { entry ->
            arr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("category", entry.category)
                    .put("text", entry.text)
                    .put("timestampMs", entry.timestampMs)
            )
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String): List<HistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                HistoryEntry(
                    id = obj.optLong("id", i.toLong()),
                    category = obj.optString("category", "Расчёт"),
                    text = obj.optString("text", ""),
                    timestampMs = obj.optLong("timestampMs", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
