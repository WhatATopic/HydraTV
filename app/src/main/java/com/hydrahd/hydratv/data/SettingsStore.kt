package com.hydrahd.hydratv.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(
    name = "app_settings"
)

class SettingsStore(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    companion object {
        private val BASE_URL = stringPreferencesKey("base_url")
        const val DEFAULT_BASE_URL = "https://hydrahd.gd"

        private val AUTO_RESUME = booleanPreferencesKey("auto_resume")
    }

    suspend fun getBaseUrl(): String {
        return dataStore.data.first()[BASE_URL] ?: DEFAULT_BASE_URL
    }

    suspend fun setBaseUrl(url: String) {
        dataStore.edit { preferences ->
            preferences[BASE_URL] = url.trim().trimEnd('/')
        }
    }
    suspend fun getAutoResume(): Boolean {
        return dataStore.data.first()[AUTO_RESUME] ?: false
    }

    suspend fun setAutoResume(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AUTO_RESUME] = enabled
        }
    }
}