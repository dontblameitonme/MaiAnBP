package io.maian.bp.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.maian.bp.domain.BpGuideline
import io.maian.bp.ocr.OcrMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "maian_settings")

enum class AppThemePalette(val id: String, val label: String, val seedColorHex: Long, val containerPreviewHex: Long) {
    TEAL("teal", "青瓷", 0xFF006A60, 0xFF9EF2E4),
    COBALT("cobalt", "蔚蓝", 0xFF355CA8, 0xFFD6E3FF),
    IRIS("iris", "紫鸢", 0xFF6750A4, 0xFFEADDFF),
    ROSE("rose", "绯樱", 0xFF9C4146, 0xFFFFDAD9),
    AMBER("amber", "琥珀", 0xFF8F4E00, 0xFFFFDCC1),
    FOREST("forest", "松烟", 0xFF3B6939, 0xFFBCF0B4),
    SLATE("slate", "青岚", 0xFF2D6383, 0xFFC7E7FF),
    MAUVE("mauve", "藕荷", 0xFF824B74, 0xFFFFD7F0);

    companion object {
        fun fromId(id: String): AppThemePalette = when (id) {
            "blue" -> COBALT
            "plum" -> ROSE
            "sage" -> FOREST
            else -> entries.firstOrNull { it.id == id } ?: TEAL
        }
    }
}

enum class DarkModePref(val id: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色"),
    DARK("dark", "深色");

    companion object {
        fun fromId(id: String): DarkModePref = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class AppSettings(
    val guideline: BpGuideline = BpGuideline.CN_HOME,
    val palette: AppThemePalette = AppThemePalette.TEAL,
    val darkMode: DarkModePref = DarkModePref.SYSTEM,
    val dynamicColor: Boolean = false,
    val defaultArm: String = "左手",
    val ocrMode: OcrMode = OcrMode.HYBRID,
    val apiBaseUrl: String = "https://generativelanguage.googleapis.com/v1beta/openai",
    val apiModel: String = "gemini-2.5-flash",
    val apiKey: String = "",
    val morningReminderEnabled: Boolean = false,
    val morningHour: Int = 7,
    val morningMinute: Int = 30,
    val eveningReminderEnabled: Boolean = false,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 15,
    val showTargetLine: Boolean = true,
    val showPulseLine: Boolean = false
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val GUIDELINE = stringPreferencesKey("guideline")
        val PALETTE = stringPreferencesKey("palette")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val DEFAULT_ARM = stringPreferencesKey("default_arm")
        val OCR_MODE = stringPreferencesKey("ocr_mode")
        val API_BASE = stringPreferencesKey("api_base")
        val API_MODEL = stringPreferencesKey("api_model")
        val API_KEY_ENC = stringPreferencesKey("api_key_enc")
        val AM_ENABLED = booleanPreferencesKey("am_enabled")
        val AM_HOUR = intPreferencesKey("am_hour")
        val AM_MIN = intPreferencesKey("am_min")
        val PM_ENABLED = booleanPreferencesKey("pm_enabled")
        val PM_HOUR = intPreferencesKey("pm_hour")
        val PM_MIN = intPreferencesKey("pm_min")
        val SHOW_TARGET = booleanPreferencesKey("show_target")
        val SHOW_PULSE = booleanPreferencesKey("show_pulse")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            guideline = BpGuideline.fromId(p[Keys.GUIDELINE] ?: "cn_home"),
            palette = AppThemePalette.fromId(p[Keys.PALETTE] ?: "teal"),
            darkMode = DarkModePref.fromId(p[Keys.DARK_MODE] ?: "system"),
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: false,
            defaultArm = p[Keys.DEFAULT_ARM] ?: "左手",
            ocrMode = OcrMode.fromId(p[Keys.OCR_MODE] ?: "hybrid"),
            apiBaseUrl = p[Keys.API_BASE] ?: "https://generativelanguage.googleapis.com/v1beta/openai",
            apiModel = p[Keys.API_MODEL] ?: "gemini-2.5-flash",
            apiKey = SecureKeyCipher.decrypt(p[Keys.API_KEY_ENC] ?: ""),
            morningReminderEnabled = p[Keys.AM_ENABLED] ?: false,
            morningHour = p[Keys.AM_HOUR] ?: 7,
            morningMinute = p[Keys.AM_MIN] ?: 30,
            eveningReminderEnabled = p[Keys.PM_ENABLED] ?: false,
            eveningHour = p[Keys.PM_HOUR] ?: 21,
            eveningMinute = p[Keys.PM_MIN] ?: 15,
            showTargetLine = p[Keys.SHOW_TARGET] ?: true,
            showPulseLine = p[Keys.SHOW_PULSE] ?: false
        )
    }

    suspend fun setGuideline(g: BpGuideline) {
        context.dataStore.edit { it[Keys.GUIDELINE] = g.id }
    }

    suspend fun setPalette(palette: AppThemePalette) {
        context.dataStore.edit { it[Keys.PALETTE] = palette.id }
    }

    suspend fun setDarkMode(mode: DarkModePref) {
        context.dataStore.edit { it[Keys.DARK_MODE] = mode.id }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setDefaultArm(arm: String) {
        context.dataStore.edit { it[Keys.DEFAULT_ARM] = arm }
    }

    suspend fun setOcrMode(mode: OcrMode) {
        context.dataStore.edit { it[Keys.OCR_MODE] = mode.id }
    }

    suspend fun saveApiConfig(baseUrl: String, model: String, apiKey: String) {
        context.dataStore.edit {
            it[Keys.API_BASE] = baseUrl.trim()
            it[Keys.API_MODEL] = model.trim()
            it[Keys.API_KEY_ENC] = SecureKeyCipher.encrypt(apiKey.trim())
        }
    }

    suspend fun setMorningReminder(enabled: Boolean, hour: Int = 7, minute: Int = 30) {
        context.dataStore.edit {
            it[Keys.AM_ENABLED] = enabled
            it[Keys.AM_HOUR] = hour
            it[Keys.AM_MIN] = minute
        }
    }

    suspend fun setEveningReminder(enabled: Boolean, hour: Int = 21, minute: Int = 15) {
        context.dataStore.edit {
            it[Keys.PM_ENABLED] = enabled
            it[Keys.PM_HOUR] = hour
            it[Keys.PM_MIN] = minute
        }
    }

    suspend fun setShowTargetLine(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TARGET] = show }
    }

    suspend fun setShowPulseLine(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_PULSE] = show }
    }
}
