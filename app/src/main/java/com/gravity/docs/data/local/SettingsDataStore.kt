package com.gravity.docs.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gravity.docs.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "gravity_settings")

enum class SortOrder(val label: String) {
    LAST_OPENED("Last opened by me"),
    LAST_MODIFIED("Last modified"),
    TITLE("Title (A–Z)")
}

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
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
            if (pin != null) it[Keys.APP_LOCK_PIN] = pin
        }
    }
}
