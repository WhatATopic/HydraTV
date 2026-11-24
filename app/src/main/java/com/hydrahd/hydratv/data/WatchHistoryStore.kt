package com.hydrahd.hydratv.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hydrahd.hydratv.model.Media
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

private val Context.watchHistoryDataStore by preferencesDataStore(
    name = "watch_progress"
)

class WatchHistoryStore(
    private val context: Context
) {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun getAllProgress(): List<Media> {
        val preferences = context.watchHistoryDataStore.data.first()

        return preferences.asMap()
            .filterKeys { key ->
                key.name.startsWith("progress_")
            }
            .values
            .mapNotNull { value ->
                if (value is String) {
                    try {
                        json.decodeFromString<Media>(value)
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }
            }
    }

    private fun keyFor(mediaUrl: String) =
        stringPreferencesKey("progress_${mediaUrl.hashCode()}")

    suspend fun saveProgress(media: Media) {
        context.watchHistoryDataStore.edit { preferences ->
            preferences[keyFor(media.mediaUrl)] =
                json.encodeToString(media)
        }
    }

    suspend fun getProgress(media: Media): Media? {
        val preferences = context.watchHistoryDataStore.data.first()

        return preferences[keyFor(media.mediaUrl)]?.let { value ->
            json.decodeFromString<Media>(value)
        }
    }

    suspend fun removeProgress(media: Media) {
        context.watchHistoryDataStore.edit { preferences ->
            preferences.remove(keyFor(media.mediaUrl))
        }
    }

    suspend fun clearAllProgress() {
        context.watchHistoryDataStore.edit { preferences ->
            val progressKeys = preferences.asMap().keys.filter {
                it.name.startsWith("progress_")
            }

            progressKeys.forEach { key ->
                preferences.remove(key)
            }
        }
    }
}