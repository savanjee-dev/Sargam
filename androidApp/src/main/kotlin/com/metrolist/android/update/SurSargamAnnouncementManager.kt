package com.metrolist.android.update

import android.content.Context
import com.metrolist.shared.network.sharedOkHttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Request

/**
 * Fetches SurSargam-owned release announcements independently of the upstream app updater.
 *
 * Publish changes by editing sursargam-announcement.json on the repository's default branch.
 */
@Serializable
data class SurSargamAnnouncement(
    val id: String,
    val enabled: Boolean = true,
    val title: String,
    val message: String,
    val artworkUrl: String? = null,
    val releaseUrl: String? = null,
    val actionLabel: String? = null,
    val critical: Boolean = false,
)

object SurSargamAnnouncementManager {
    private const val ANNOUNCEMENT_URL =
        "https://raw.githubusercontent.com/savanjee-dev/Sargam/main/sursargam-announcement.json"
    private const val PREFERENCES = "sursargam_release_announcements"
    private const val CACHED_ANNOUNCEMENT = "cached_announcement_json"
    private const val DISMISSED_IDS = "dismissed_announcement_ids"

    private val client = sharedOkHttpClient.newBuilder().build()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetch(context: Context): SurSargamAnnouncement? =
        withContext(Dispatchers.IO) {
            val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val request =
                Request.Builder()
                    .url(ANNOUNCEMENT_URL)
                    .header("Cache-Control", "no-cache")
                    .build()

            val latestRaw =
                runCatching {
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) return@use null
                        response.body?.string()
                    }
                }.getOrNull()
            val latest = latestRaw?.let(::decode)

            if (latest != null) {
                // Cache disabled manifests too, so turning an announcement off takes effect immediately.
                preferences.edit().putString(CACHED_ANNOUNCEMENT, latestRaw).apply()
                return@withContext latest.takeIf { it.enabled }
            }

            val cached = preferences.getString(CACHED_ANNOUNCEMENT, null) ?: return@withContext null
            decode(cached)?.takeIf { it.enabled }
        }

    fun shouldShow(context: Context, announcement: SurSargamAnnouncement): Boolean {
        if (!announcement.enabled || announcement.id.isBlank()) return false
        val dismissed = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getStringSet(DISMISSED_IDS, emptySet())
            .orEmpty()
            .toSet()
        return announcement.id !in dismissed
    }

    fun dismiss(context: Context, announcementId: String) {
        if (announcementId.isBlank()) return
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val dismissed = preferences.getStringSet(DISMISSED_IDS, emptySet()).orEmpty().toSet().toMutableSet()
        dismissed += announcementId
        preferences.edit().putStringSet(DISMISSED_IDS, dismissed).apply()
    }

    private fun decode(raw: String): SurSargamAnnouncement? =
        runCatching {
            json.decodeFromString<SurSargamAnnouncement>(raw)
        }.getOrNull()?.takeIf {
            it.id.isNotBlank() && it.title.isNotBlank() && it.message.isNotBlank()
        }
}
