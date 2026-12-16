package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "vault_prefs")

class VaultPreferences(private val context: Context) {
    companion object {
        private val SECRET_PIN_KEY = stringPreferencesKey("secret_pin")
        private val DECOY_PIN_KEY = stringPreferencesKey("decoy_pin")
        private val DISGUISE_MODE_KEY = stringPreferencesKey("disguise_mode")
    }

    val secretPinFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[SECRET_PIN_KEY] ?: "1234#" // Default secret PIN
        }

    val decoyPinFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[DECOY_PIN_KEY] ?: "0000#" // Default decoy PIN
        }

    val disguiseModeFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[DISGUISE_MODE_KEY] ?: "Dialer" // Dialer, Calculator, Clock
        }

    suspend fun saveSecretPin(pin: String) {
        context.dataStore.edit { preferences ->
            preferences[SECRET_PIN_KEY] = pin
        }
    }

    suspend fun saveDecoyPin(pin: String) {
        context.dataStore.edit { preferences ->
            preferences[DECOY_PIN_KEY] = pin
        }
    }

    suspend fun saveDisguiseMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[DISGUISE_MODE_KEY] = mode
        }
    }
}
