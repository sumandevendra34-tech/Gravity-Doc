package com.gravity.docs.data.local

import android.content.Context
import android.os.Build
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gravity.docs.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.dataStore by preferencesDataStore(name = "gravity_settings")

enum class SortOrder(val label: String) {
    LAST_OPENED("Last opened by me"),
    LAST_MODIFIED("Last modified"),
    TITLE("Title (A–Z)")
}

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val isGridView: Boolean = false,
    val sortOrder: SortOrder = SortOrder.LAST_OPENED,
    val createWordFiles: Boolean = false,
    val autoSnapshotOnExit: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = ""
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val CREATE_WORD_FILES = booleanPreferencesKey("create_word_files")
        val AUTO_SNAPSHOT = booleanPreferencesKey("auto_snapshot")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN = stringPreferencesKey("app_lock_pin")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = runCatching {
                AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name)
            }.getOrDefault(AppThemeMode.SYSTEM),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            isGridView = prefs[Keys.IS_GRID_VIEW] ?: false,
            sortOrder = runCatching {
                SortOrder.valueOf(prefs[Keys.SORT_ORDER] ?: SortOrder.LAST_OPENED.name)
            }.getOrDefault(SortOrder.LAST_OPENED),
            createWordFiles = prefs[Keys.CREATE_WORD_FILES] ?: false,
            autoSnapshotOnExit = prefs[Keys.AUTO_SNAPSHOT] ?: true,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            appLockPin = prefs[Keys.APP_LOCK_PIN] ?: ""
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setGridView(isGrid: Boolean) {
        context.dataStore.edit { it[Keys.IS_GRID_VIEW] = isGrid }
    }

    suspend fun setSortOrder(order: SortOrder) {
        context.dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setCreateWordFiles(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CREATE_WORD_FILES] = enabled }
    }

    suspend fun setAutoSnapshot(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SNAPSHOT] = enabled }
    }

    suspend fun setAppLock(enabled: Boolean, pin: String? = null) {
        context.dataStore.edit {
            it[Keys.APP_LOCK_ENABLED] = enabled
            if (pin != null) {
                it[Keys.APP_LOCK_PIN] = if (pin.isBlank()) "" else hashPin(pin)
            }
        }
    }

    companion object {
        private const val HASH_PREFIX_SHA256 = "pbkdf2v1:"
        private const val HASH_PREFIX_SHA1 = "pbkdf2s1:"
        private const val ALGO_SHA256 = "PBKDF2WithHmacSHA256"
        private const val ALGO_SHA1 = "PBKDF2WithHmacSHA1"
        private const val ITERATIONS = 120_000
        private const val SALT_BYTES = 16
        private const val KEY_BITS = 256

        fun isHashedPin(storedValue: String): Boolean =
            storedValue.startsWith(HASH_PREFIX_SHA256) || storedValue.startsWith(HASH_PREFIX_SHA1)

        fun hashPin(pin: String): String {
            val useSha256 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            val algo = if (useSha256) ALGO_SHA256 else ALGO_SHA1
            val prefix = if (useSha256) HASH_PREFIX_SHA256 else HASH_PREFIX_SHA1
            val salt = ByteArray(SALT_BYTES)
            SecureRandom().nextBytes(salt)
            val derived = deriveKey(pin, salt, algo)
            val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
            val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)
            return "$prefix$saltB64:$hashB64"
        }

        fun verifyPin(enteredPin: String, storedValue: String): Boolean {
            if (enteredPin.isEmpty() || storedValue.isEmpty()) return false
            val (algo, payload) = when {
                storedValue.startsWith(HASH_PREFIX_SHA256) ->
                    ALGO_SHA256 to storedValue.removePrefix(HASH_PREFIX_SHA256)
                storedValue.startsWith(HASH_PREFIX_SHA1) ->
                    ALGO_SHA1 to storedValue.removePrefix(HASH_PREFIX_SHA1)
                else -> {
                    // Backward-compatible constant-time check for legacy plaintext PINs
                    return MessageDigest.isEqual(
                        enteredPin.toByteArray(Charsets.UTF_8),
                        storedValue.toByteArray(Charsets.UTF_8)
                    )
                }
            }
            val parts = payload.split(":")
            if (parts.size != 2) return false
            return runCatching {
                val salt = Base64.decode(parts[0], Base64.NO_WRAP)
                val expectedHash = Base64.decode(parts[1], Base64.NO_WRAP)
                val actualHash = deriveKey(enteredPin, salt, algo)
                MessageDigest.isEqual(actualHash, expectedHash)
            }.getOrDefault(false)
        }

        private fun deriveKey(pin: String, salt: ByteArray, algo: String): ByteArray {
            val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
            return try {
                SecretKeyFactory.getInstance(algo).generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        }
    }
}
