package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.security.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "raay_equb_prefs")

data class SecuritySettingsState(
    val deviceId: String = "",
    val deviceSignature: String = "",
    val isDeviceBindingValid: Boolean = true,
    val adminPinHash: String = SecurityUtils.defaultAdminPinHash(),
    val autoTimeCheckEnabled: Boolean = true,
    val webAppUrl: String = "",
    val lastSyncTimestamp: Long = 0L,
    val hasSeededDefault: Boolean = false,
    val hasUnlockedWithPinOnce: Boolean = false,
    val biometricEnabled: Boolean = true
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val DEVICE_ID = stringPreferencesKey("device_id")
        val DEVICE_SIGNATURE = stringPreferencesKey("device_signature")
        val ADMIN_PIN_HASH = stringPreferencesKey("admin_pin_hash")
        val AUTO_TIME_CHECK_ENABLED = booleanPreferencesKey("auto_time_check_enabled")
        val WEB_APP_URL = stringPreferencesKey("web_app_url")
        val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
        val HAS_SEEDED_DEFAULT = booleanPreferencesKey("has_seeded_default")
        val HAS_UNLOCKED_WITH_PIN_ONCE = booleanPreferencesKey("has_unlocked_with_pin_once")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    }

    val settingsFlow: Flow<SecuritySettingsState> = context.dataStore.data.map { prefs ->
        val deviceId = prefs[Keys.DEVICE_ID] ?: ""
        val signature = prefs[Keys.DEVICE_SIGNATURE] ?: ""
        val bindingValid = if (deviceId.isEmpty() && signature.isEmpty()) {
            true
        } else {
            SecurityUtils.verifyDeviceBinding(deviceId, signature)
        }
        SecuritySettingsState(
            deviceId = deviceId,
            deviceSignature = signature,
            isDeviceBindingValid = bindingValid,
            adminPinHash = prefs[Keys.ADMIN_PIN_HASH] ?: SecurityUtils.defaultAdminPinHash(),
            autoTimeCheckEnabled = prefs[Keys.AUTO_TIME_CHECK_ENABLED] ?: true,
            webAppUrl = prefs[Keys.WEB_APP_URL] ?: "",
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TIMESTAMP] ?: 0L,
            hasSeededDefault = prefs[Keys.HAS_SEEDED_DEFAULT] ?: false,
            hasUnlockedWithPinOnce = prefs[Keys.HAS_UNLOCKED_WITH_PIN_ONCE] ?: false,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true
        )
    }

    suspend fun ensureDeviceBindingInitialized(): Boolean {
        var valid = true
        context.dataStore.edit { prefs ->
            val existingId = prefs[Keys.DEVICE_ID]
            val existingSig = prefs[Keys.DEVICE_SIGNATURE]
            if (existingId.isNullOrBlank() || existingSig.isNullOrBlank()) {
                val newId = SecurityUtils.generateDeviceId()
                prefs[Keys.DEVICE_ID] = newId
                prefs[Keys.DEVICE_SIGNATURE] = SecurityUtils.computeDeviceSignature(newId)
                if (prefs[Keys.ADMIN_PIN_HASH].isNullOrBlank()) {
                    prefs[Keys.ADMIN_PIN_HASH] = SecurityUtils.defaultAdminPinHash()
                }
                valid = true
            } else {
                valid = SecurityUtils.verifyDeviceBinding(existingId, existingSig)
            }
        }
        return valid
    }

    suspend fun rebindCurrentDevice() {
        context.dataStore.edit { prefs ->
            val newId = SecurityUtils.generateDeviceId()
            prefs[Keys.DEVICE_ID] = newId
            prefs[Keys.DEVICE_SIGNATURE] = SecurityUtils.computeDeviceSignature(newId)
        }
    }

    suspend fun getSnapshot(): SecuritySettingsState = settingsFlow.first()

    suspend fun markSeededDefault() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_DEFAULT] = true
        }
    }

    suspend fun verifyAdminPin(pin: String): Boolean {
        val currentHash = getSnapshot().adminPinHash
        return SecurityUtils.hashPin(pin) == currentHash
    }

    suspend fun updateAdminPin(newPin: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ADMIN_PIN_HASH] = SecurityUtils.hashPin(newPin)
        }
    }

    suspend fun setAutoTimeCheckEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_TIME_CHECK_ENABLED] = enabled
        }
    }

    suspend fun saveWebAppUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WEB_APP_URL] = url.trim()
        }
    }

    suspend fun updateLastSyncTimestamp(timestamp: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_TIMESTAMP] = timestamp
        }
    }

    suspend fun markUnlockedWithPinOnce() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAS_UNLOCKED_WITH_PIN_ONCE] = true
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENABLED] = enabled
        }
    }
}
