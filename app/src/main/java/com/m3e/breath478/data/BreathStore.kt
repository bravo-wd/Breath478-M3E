package com.m3e.breath478.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

object BreathStore {
    private const val PREFS_NAME = "breath_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_OLED_MODE = "oled_mode"
    private const val KEY_COLOR_SEED = "color_seed"
    private const val KEY_APP_LANGUAGE = "app_language"
    private const val KEY_UI_HAPTICS = "ui_haptics"
    private const val KEY_GUIDE_HAPTICS = "guide_haptics"
    private const val KEY_HAPTIC_STYLE = "haptic_style"
    private const val KEY_HAPTIC_INTENSITY = "haptic_intensity"
    private const val KEY_HOLD_HEARTBEAT = "hold_heartbeat"
    private const val KEY_BYPASS_SILENT = "bypass_silent"
    private const val KEY_DEFAULT_CYCLES = "default_cycles"
    private const val KEY_PACE = "pace"
    private const val KEY_PREPARE_COUNTDOWN = "prepare_countdown"
    private const val KEY_DIM_SCREEN = "dim_screen"
    private const val KEY_SCREEN_OFF_CONTINUE = "screen_off_continue"
    private const val KEY_RECORDS_JSON = "records_json"
    private const val MAX_RECORDS = 500

    private val lock = Any()
    private lateinit var prefs: SharedPreferences

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _isOled = MutableStateFlow(false)
    val isOled: StateFlow<Boolean> = _isOled.asStateFlow()

    private val _colorSeed = MutableStateFlow(PulseColorSeed.ORION)
    val colorSeed: StateFlow<PulseColorSeed> = _colorSeed.asStateFlow()

    private val _appLanguage = MutableStateFlow(AppLanguage.SYSTEM)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _uiHaptics = MutableStateFlow(true)
    val uiHaptics: StateFlow<Boolean> = _uiHaptics.asStateFlow()

    private val _guideHaptics = MutableStateFlow(true)
    val guideHaptics: StateFlow<Boolean> = _guideHaptics.asStateFlow()

    private val _hapticStyle = MutableStateFlow(HapticStyle.WAVE)
    val hapticStyle: StateFlow<HapticStyle> = _hapticStyle.asStateFlow()

    private val _hapticIntensity = MutableStateFlow(0.7f)
    val hapticIntensity: StateFlow<Float> = _hapticIntensity.asStateFlow()

    private val _holdHeartbeat = MutableStateFlow(true)
    val holdHeartbeat: StateFlow<Boolean> = _holdHeartbeat.asStateFlow()

    private val _bypassSilent = MutableStateFlow(true)
    val bypassSilent: StateFlow<Boolean> = _bypassSilent.asStateFlow()

    private val _defaultCycles = MutableStateFlow(4)
    val defaultCycles: StateFlow<Int> = _defaultCycles.asStateFlow()

    private val _pace = MutableStateFlow(BreathPace.STANDARD)
    val pace: StateFlow<BreathPace> = _pace.asStateFlow()

    private val _prepareCountdown = MutableStateFlow(true)
    val prepareCountdown: StateFlow<Boolean> = _prepareCountdown.asStateFlow()

    private val _dimScreen = MutableStateFlow(true)
    val dimScreen: StateFlow<Boolean> = _dimScreen.asStateFlow()

    private val _screenOffContinue = MutableStateFlow(true)
    val screenOffContinue: StateFlow<Boolean> = _screenOffContinue.asStateFlow()

    private val _records = MutableStateFlow<List<SessionRecord>>(emptyList())
    val records: StateFlow<List<SessionRecord>> = _records.asStateFlow()

    fun init(context: Context) {
        synchronized(lock) {
            if (::prefs.isInitialized) return
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            _themeMode.value = when (prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)) {
                ThemeMode.DARK.name -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
            _isOled.value = prefs.getBoolean(KEY_OLED_MODE, false)
            _colorSeed.value = runCatching {
                PulseColorSeed.valueOf(prefs.getString(KEY_COLOR_SEED, PulseColorSeed.ORION.name) ?: "")
            }.getOrDefault(PulseColorSeed.ORION)
            _appLanguage.value = runCatching {
                AppLanguage.valueOf(prefs.getString(KEY_APP_LANGUAGE, AppLanguage.SYSTEM.name) ?: "")
            }.getOrDefault(AppLanguage.SYSTEM)

            _uiHaptics.value = prefs.getBoolean(KEY_UI_HAPTICS, true)
            _guideHaptics.value = prefs.getBoolean(KEY_GUIDE_HAPTICS, true)
            _hapticStyle.value = runCatching {
                HapticStyle.valueOf(prefs.getString(KEY_HAPTIC_STYLE, HapticStyle.WAVE.name) ?: "")
            }.getOrDefault(HapticStyle.WAVE)
            _hapticIntensity.value = prefs.getFloat(KEY_HAPTIC_INTENSITY, 0.7f).coerceIn(0.2f, 1.0f)
            _holdHeartbeat.value = prefs.getBoolean(KEY_HOLD_HEARTBEAT, true)
            _bypassSilent.value = prefs.getBoolean(KEY_BYPASS_SILENT, true)

            _defaultCycles.value = prefs.getInt(KEY_DEFAULT_CYCLES, 4).let {
                if (it in setOf(4, 6, 8, 10)) it else 4
            }
            _pace.value = runCatching {
                BreathPace.valueOf(prefs.getString(KEY_PACE, BreathPace.STANDARD.name) ?: "")
            }.getOrDefault(BreathPace.STANDARD)
            _prepareCountdown.value = prefs.getBoolean(KEY_PREPARE_COUNTDOWN, true)
            _dimScreen.value = prefs.getBoolean(KEY_DIM_SCREEN, true)
            _screenOffContinue.value = prefs.getBoolean(KEY_SCREEN_OFF_CONTINUE, true)

            _records.value = loadRecords()
        }
    }

    fun setThemeMode(mode: ThemeMode) = updatePref {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun setOledMode(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_OLED_MODE, enabled).apply()
        _isOled.value = enabled
    }

    fun setColorSeed(seed: PulseColorSeed) = updatePref {
        prefs.edit().putString(KEY_COLOR_SEED, seed.name).apply()
        _colorSeed.value = seed
    }

    fun setAppLanguage(language: AppLanguage) = updatePref {
        prefs.edit().putString(KEY_APP_LANGUAGE, language.name).apply()
        _appLanguage.value = language
    }

    fun setUiHaptics(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_UI_HAPTICS, enabled).apply()
        _uiHaptics.value = enabled
    }

    fun setGuideHaptics(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_GUIDE_HAPTICS, enabled).apply()
        _guideHaptics.value = enabled
    }

    fun setHapticStyle(style: HapticStyle) = updatePref {
        prefs.edit().putString(KEY_HAPTIC_STYLE, style.name).apply()
        _hapticStyle.value = style
    }

    fun setHapticIntensity(value: Float) = updatePref {
        val clamped = value.coerceIn(0.2f, 1.0f)
        prefs.edit().putFloat(KEY_HAPTIC_INTENSITY, clamped).apply()
        _hapticIntensity.value = clamped
    }

    fun setHoldHeartbeat(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_HOLD_HEARTBEAT, enabled).apply()
        _holdHeartbeat.value = enabled
    }

    fun setBypassSilent(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_BYPASS_SILENT, enabled).apply()
        _bypassSilent.value = enabled
    }

    fun setDefaultCycles(cycles: Int) = updatePref {
        val valid = if (cycles in setOf(4, 6, 8, 10)) cycles else 4
        prefs.edit().putInt(KEY_DEFAULT_CYCLES, valid).apply()
        _defaultCycles.value = valid
    }

    fun setPace(pace: BreathPace) = updatePref {
        prefs.edit().putString(KEY_PACE, pace.name).apply()
        _pace.value = pace
    }

    fun setPrepareCountdown(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_PREPARE_COUNTDOWN, enabled).apply()
        _prepareCountdown.value = enabled
    }

    fun setDimScreen(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_DIM_SCREEN, enabled).apply()
        _dimScreen.value = enabled
    }

    fun setScreenOffContinue(enabled: Boolean) = updatePref {
        prefs.edit().putBoolean(KEY_SCREEN_OFF_CONTINUE, enabled).apply()
        _screenOffContinue.value = enabled
    }

    fun addRecord(record: SessionRecord) {
        if (record.cyclesCompleted < 1) return
        synchronized(lock) {
            val next = (listOf(record) + _records.value).take(MAX_RECORDS)
            _records.value = next
            persistRecords(next)
        }
    }

    fun removeRecord(id: String): SessionRecord? {
        synchronized(lock) {
            val removed = _records.value.firstOrNull { it.id == id } ?: return null
            val next = _records.value.filterNot { it.id == id }
            _records.value = next
            persistRecords(next)
            return removed
        }
    }

    fun restoreRecord(record: SessionRecord) {
        synchronized(lock) {
            if (_records.value.any { it.id == record.id }) return
            val next = (_records.value + record)
                .sortedByDescending { it.startedAt }
                .take(MAX_RECORDS)
            _records.value = next
            persistRecords(next)
        }
    }

    fun clearRecords() {
        synchronized(lock) {
            _records.value = emptyList()
            if (::prefs.isInitialized) {
                prefs.edit().remove(KEY_RECORDS_JSON).apply()
            }
        }
    }

    private inline fun updatePref(block: () -> Unit) {
        synchronized(lock) {
            if (!::prefs.isInitialized) return
            block()
        }
    }

    private fun loadRecords(): List<SessionRecord> {
        val raw = prefs.getString(KEY_RECORDS_JSON, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> SessionRecord.fromJson(arr.getJSONObject(i)) }
                .sortedByDescending { it.startedAt }
                .take(MAX_RECORDS)
        }.getOrDefault(emptyList())
    }

    private fun persistRecords(list: List<SessionRecord>) {
        if (!::prefs.isInitialized) return
        val arr = JSONArray()
        for (item in list) arr.put(item.toJson())
        prefs.edit().putString(KEY_RECORDS_JSON, arr.toString()).apply()
    }
}
