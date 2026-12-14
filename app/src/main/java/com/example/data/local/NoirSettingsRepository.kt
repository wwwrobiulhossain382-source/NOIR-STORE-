package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GraphicsMode
import com.example.data.model.TextScaleOption
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.noirSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "noir_store_settings"
)

data class NoirUserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: String = "English (Global)",
    val textScale: TextScaleOption = TextScaleOption.STANDARD,
    val graphicsMode: GraphicsMode = GraphicsMode.HIGH,
    val reducedAnimations: Boolean = false,
    val batteryConsciousMode: Boolean = false,
    val wifiOnlyDownloads: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val notifyNewApps: Boolean = true,
    val notifyUpdates: Boolean = true,
    val notifyImportantNotices: Boolean = true,
    val notifyMaintenance: Boolean = true,
    val screenReaderHints: Boolean = true,
    val privacyMinimalTelemetry: Boolean = true
)

class NoirSettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val TEXT_SCALE = stringPreferencesKey("text_scale")
        val GRAPHICS_MODE = stringPreferencesKey("graphics_mode")
        val REDUCED_ANIMATIONS = booleanPreferencesKey("reduced_animations")
        val BATTERY_CONSCIOUS = booleanPreferencesKey("battery_conscious")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val NOTIFY_NEW_APPS = booleanPreferencesKey("notify_new_apps")
        val NOTIFY_UPDATES = booleanPreferencesKey("notify_updates")
        val NOTIFY_IMPORTANT = booleanPreferencesKey("notify_important")
        val NOTIFY_MAINTENANCE = booleanPreferencesKey("notify_maintenance")
        val SCREEN_READER_HINTS = booleanPreferencesKey("screen_reader_hints")
        val PRIVACY_MINIMAL = booleanPreferencesKey("privacy_minimal_telemetry")
    }

    val settingsFlow: Flow<NoirUserSettings> = context.noirSettingsDataStore.data.map { prefs ->
        NoirUserSettings(
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.DARK,
            language = prefs[Keys.LANGUAGE] ?: "English (Global)",
            textScale = TextScaleOption.entries.firstOrNull { it.name == prefs[Keys.TEXT_SCALE] } ?: TextScaleOption.STANDARD,
            graphicsMode = GraphicsMode.entries.firstOrNull { it.name == prefs[Keys.GRAPHICS_MODE] } ?: GraphicsMode.HIGH,
            reducedAnimations = prefs[Keys.REDUCED_ANIMATIONS] ?: false,
            batteryConsciousMode = prefs[Keys.BATTERY_CONSCIOUS] ?: false,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: false,
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            notifyNewApps = prefs[Keys.NOTIFY_NEW_APPS] ?: true,
            notifyUpdates = prefs[Keys.NOTIFY_UPDATES] ?: true,
            notifyImportantNotices = prefs[Keys.NOTIFY_IMPORTANT] ?: true,
            notifyMaintenance = prefs[Keys.NOTIFY_MAINTENANCE] ?: true,
            screenReaderHints = prefs[Keys.SCREEN_READER_HINTS] ?: true,
            privacyMinimalTelemetry = prefs[Keys.PRIVACY_MINIMAL] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.noirSettingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: String) {
        context.noirSettingsDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setTextScale(option: TextScaleOption) {
        context.noirSettingsDataStore.edit { it[Keys.TEXT_SCALE] = option.name }
    }

    suspend fun setGraphicsMode(mode: GraphicsMode) {
        context.noirSettingsDataStore.edit { it[Keys.GRAPHICS_MODE] = mode.name }
    }

    suspend fun setReducedAnimations(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.REDUCED_ANIMATIONS] = enabled }
    }

    suspend fun setBatteryConsciousMode(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.BATTERY_CONSCIOUS] = enabled }
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    suspend fun setNotifyNewApps(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.NOTIFY_NEW_APPS] = enabled }
    }

    suspend fun setNotifyUpdates(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.NOTIFY_UPDATES] = enabled }
    }

    suspend fun setNotifyImportantNotices(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.NOTIFY_IMPORTANT] = enabled }
    }

    suspend fun setNotifyMaintenance(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.NOTIFY_MAINTENANCE] = enabled }
    }

    suspend fun setScreenReaderHints(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.SCREEN_READER_HINTS] = enabled }
    }

    suspend fun setPrivacyMinimalTelemetry(enabled: Boolean) {
        context.noirSettingsDataStore.edit { it[Keys.PRIVACY_MINIMAL] = enabled }
    }
}
