package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage(val label: String, val nativeLabel: String) {
    ENGLISH("English", "English"),
    ARABIC("Arabic", "العربية"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Daylight"),
    DARK("Night"),
}

enum class WebThemeStyle(val label: String) {
    AUTO_MATCH("Match App"),
    SOFT_PAPER("Soft Paper"),
    SEPIA("Warm Sepia"),
    HIGH_CONTRAST("High Contrast"),
}

data class ComfortSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val webThemeStyle: WebThemeStyle = WebThemeStyle.AUTO_MATCH,
    val webTextScale: Float = 1.0f,
    val webLineHeight: Float = 1.65f,
    val webHorizontalPadding: Int = 12,
    val showCodeExamples: Boolean = true,
    val warmEyeCareOverlay: Boolean = false,
    val showBeginnerTips: Boolean = true,
    val autoCacheOffline: Boolean = true,
    val activeStageId: Int = 1,
)

private val Context.comfortDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "codequest_comfort_prefs"
)

class ComfortPreferences(private val context: Context) {
    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val WEB_THEME_STYLE = stringPreferencesKey("web_theme_style")
        val WEB_TEXT_SCALE = floatPreferencesKey("web_text_scale")
        val WEB_LINE_HEIGHT = floatPreferencesKey("web_line_height")
        val WEB_PADDING = intPreferencesKey("web_horizontal_padding")
        val SHOW_CODE_EXAMPLES = booleanPreferencesKey("show_code_examples")
        val WARM_EYE_CARE = booleanPreferencesKey("warm_eye_care_overlay")
        val SHOW_BEGINNER_TIPS = booleanPreferencesKey("show_beginner_tips")
        val AUTO_CACHE = booleanPreferencesKey("auto_cache_offline")
        val ACTIVE_STAGE_ID = intPreferencesKey("active_stage_id")
    }

    val settingsFlow: Flow<ComfortSettings> = context.comfortDataStore.data.map { prefs ->
        val langName = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.ENGLISH.name
        val language = AppLanguage.entries.firstOrNull { it.name == langName } ?: AppLanguage.ENGLISH
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
        val webStyleName = prefs[Keys.WEB_THEME_STYLE] ?: WebThemeStyle.AUTO_MATCH.name
        val webStyle = WebThemeStyle.entries.firstOrNull { it.name == webStyleName } ?: WebThemeStyle.AUTO_MATCH

        ComfortSettings(
            language = language,
            themeMode = themeMode,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            webThemeStyle = webStyle,
            webTextScale = (prefs[Keys.WEB_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            webLineHeight = (prefs[Keys.WEB_LINE_HEIGHT] ?: 1.65f).coerceIn(1.35f, 2.0f),
            webHorizontalPadding = (prefs[Keys.WEB_PADDING] ?: 12).coerceIn(4, 24),
            showCodeExamples = prefs[Keys.SHOW_CODE_EXAMPLES] ?: true,
            warmEyeCareOverlay = prefs[Keys.WARM_EYE_CARE] ?: false,
            showBeginnerTips = prefs[Keys.SHOW_BEGINNER_TIPS] ?: true,
            autoCacheOffline = prefs[Keys.AUTO_CACHE] ?: true,
            activeStageId = (prefs[Keys.ACTIVE_STAGE_ID] ?: 1).coerceIn(1, 12),
        )
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.comfortDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.comfortDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.comfortDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setWebThemeStyle(style: WebThemeStyle) {
        context.comfortDataStore.edit { it[Keys.WEB_THEME_STYLE] = style.name }
    }

    suspend fun setWebTextScale(scale: Float) {
        context.comfortDataStore.edit { it[Keys.WEB_TEXT_SCALE] = scale.coerceIn(0.85f, 1.4f) }
    }

    suspend fun setWebLineHeight(lineHeight: Float) {
        context.comfortDataStore.edit { it[Keys.WEB_LINE_HEIGHT] = lineHeight.coerceIn(1.35f, 2.0f) }
    }

    suspend fun setWebHorizontalPadding(paddingDp: Int) {
        context.comfortDataStore.edit { it[Keys.WEB_PADDING] = paddingDp.coerceIn(4, 24) }
    }

    suspend fun setShowCodeExamples(show: Boolean) {
        context.comfortDataStore.edit { it[Keys.SHOW_CODE_EXAMPLES] = show }
    }

    suspend fun setWarmEyeCareOverlay(enabled: Boolean) {
        context.comfortDataStore.edit { it[Keys.WARM_EYE_CARE] = enabled }
    }

    suspend fun setShowBeginnerTips(show: Boolean) {
        context.comfortDataStore.edit { it[Keys.SHOW_BEGINNER_TIPS] = show }
    }

    suspend fun setAutoCacheOffline(enabled: Boolean) {
        context.comfortDataStore.edit { it[Keys.AUTO_CACHE] = enabled }
    }

    suspend fun setActiveStageId(stageId: Int) {
        context.comfortDataStore.edit { it[Keys.ACTIVE_STAGE_ID] = stageId.coerceIn(1, 12) }
    }
}
