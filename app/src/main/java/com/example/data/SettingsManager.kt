package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {
    companion object {
        val NUMLOOK_KEY = stringPreferencesKey("numlook_api_key")
        val SHODAN_KEY = stringPreferencesKey("shodan_api_key")
        val VT_KEY = stringPreferencesKey("vt_api_key")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    }

    val numlookApiKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[NUMLOOK_KEY]?.takeIf { it.isNotBlank() }
    }

    val shodanApiKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SHODAN_KEY]?.takeIf { it.isNotBlank() }
    }

    val vtApiKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[VT_KEY]?.takeIf { it.isNotBlank() }
    }

    val isBiometricEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[BIOMETRIC_ENABLED] ?: true
    }

    suspend fun saveNumlookKey(key: String) {
        context.dataStore.edit { preferences ->
            val cleaned = key.trim()
            if (cleaned.isEmpty()) {
                preferences.remove(NUMLOOK_KEY)
            } else {
                preferences[NUMLOOK_KEY] = cleaned
            }
        }
    }

    suspend fun saveShodanKey(key: String) {
        context.dataStore.edit { preferences ->
            val cleaned = key.trim()
            if (cleaned.isEmpty()) {
                preferences.remove(SHODAN_KEY)
            } else {
                preferences[SHODAN_KEY] = cleaned
            }
        }
    }

    suspend fun saveVtKey(key: String) {
        context.dataStore.edit { preferences ->
            val cleaned = key.trim()
            if (cleaned.isEmpty()) {
                preferences.remove(VT_KEY)
            } else {
                preferences[VT_KEY] = cleaned
            }
        }
    }

    suspend fun removeNumlookKey() {
        context.dataStore.edit { it.remove(NUMLOOK_KEY) }
    }

    suspend fun removeShodanKey() {
        context.dataStore.edit { it.remove(SHODAN_KEY) }
    }

    suspend fun removeVtKey() {
        context.dataStore.edit { it.remove(VT_KEY) }
    }

    suspend fun clearAllKeys() {
        context.dataStore.edit {
            it.remove(NUMLOOK_KEY)
            it.remove(SHODAN_KEY)
            it.remove(VT_KEY)
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[BIOMETRIC_ENABLED] = enabled
        }
    }
}
