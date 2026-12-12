package com.m3e.breath478.ui.theme

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.m3e.breath478.data.AppLanguage
import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.HapticStyle
import com.m3e.breath478.data.PulseColorSeed
import com.m3e.breath478.data.ThemeMode
import com.m3e.breath478.haptics.HapticTier

data class AppStrings(
    val isEnglish: Boolean,
    val appTitle: String,
    val tabBreathe: String,
    val tabRecords: String,
    val tabSettings: String,
    val phasePrepare: String,
    val phaseInhale: String,
    val phaseHold: String,
    val phaseExhale: String,
    val phaseRest: String,
    val phaseReady: String,
    val phaseDone: String,
    val cycleUnit: (Int) -> String,
    val cycleProgress: (Int, Int) -> String,
    val btnStart: String,
    val btnPause: String,
    val btnResume: String,
    val btnStop: String,
    val btnAgain: String,
    val btnCancel: String,
    val btnConfirm: String,
    val btnUndo: String,
    val labelCycles: String,
    val labelPace: String,
    val paceFast: String,
    val paceStandard: String,
    val paceSlow: String,
    val summaryTitle: String,
    val summaryCycles: (Int) -> String,
    val statSessions: String,
    val statMinutes: String,
    val statStreak: String,
    val chartLast7Days: String,
    val emptyRecordsTitle: String,
    val emptyRecordsBody: String,
    val recordCompleted: String,
    val recordPartial: String,
    val deleteRecordToast: String,
    val todayLabel: String,
    val yesterdayLabel: String,
    val sectionBreathing: String,
    val settingDefaultCycles: String,
    val settingPace: String,
    val settingPrepare: String,
    val settingDimScreen: String,
    val settingScreenOff: String,
    val settingScreenOffSub: String,
    val sectionHaptics: String,
    val settingGuideHaptics: String,
    val settingHapticStyle: String,
    val styleWave: String,
    val stylePulse: String,
    val settingIntensity: String,
    val settingHoldHeartbeat: String,
    val settingHoldHeartbeatSub: String,
    val settingBypassSilent: String,
    val settingPreview: String,
    val motorInfoTitle: String,
    val motorFreqLabel: String,
    val motorQLabel: String,
    val motorRangeLabel: String,
    val motorAccelLabel: String,
    val motorPrimitivesLabel: String,
    val motorNone: String,
    val motorCapAmplitude: String,
    val motorCapEffects: (Int) -> String,
    val motorCapEnvelope: String,
    val motorCapChannels: (Int) -> String,
    val motorHalHiddenHint: String,
    val sessionChannelName: String,
    val sessionNotifBody: (Int, Int, String) -> String,
    val sessionNotifPaused: (Int, Int) -> String,
    val sectionAppearance: String,
    val amoledTitle: String,
    val settingLanguage: String,
    val langSystem: String,
    val langZh: String,
    val langEn: String,
    val settingUiHaptics: String,
    val sectionData: String,
    val clearRecords: String,
    val clearRecordsTitle: String,
    val clearRecordsBody: (Int) -> String,
    val clearRecordsDone: String,
    val appVersion: String,
    val previewPlaying: (String) -> String
) {
    fun phaseLabel(phase: BreathPhase): String = when (phase) {
        BreathPhase.PREPARE -> phasePrepare
        BreathPhase.INHALE -> phaseInhale
        BreathPhase.HOLD -> phaseHold
        BreathPhase.EXHALE -> phaseExhale
        BreathPhase.REST -> phaseRest
        BreathPhase.DONE -> phaseDone
    }

    fun paceLabel(pace: BreathPace): String = when (pace) {
        BreathPace.FAST -> paceFast
        BreathPace.STANDARD -> paceStandard
        BreathPace.SLOW -> paceSlow
    }

    fun hapticStyleLabel(style: HapticStyle): String = when (style) {
        HapticStyle.WAVE -> styleWave
        HapticStyle.PULSE -> stylePulse
    }

    fun themeModeLabel(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> if (isEnglish) "Auto" else "自动"
        ThemeMode.DARK -> if (isEnglish) "Dark" else "暗色"
    }

    fun colorSeedLabel(seed: PulseColorSeed): String = when (seed) {
        PulseColorSeed.ORION -> if (isEnglish) "Orion" else "星云靛"
        PulseColorSeed.OCEAN -> if (isEnglish) "Ocean" else "晴海蓝"
        PulseColorSeed.FOREST -> if (isEnglish) "Forest" else "森屿绿"
        PulseColorSeed.DYNAMIC -> if (isEnglish) "Wallpaper" else "壁纸色"
    }

    fun tierLabel(tier: HapticTier): String = when (tier) {
        HapticTier.ENVELOPE -> if (isEnglish) "Envelope Engine" else "硬件包络"
        HapticTier.HD_WAVE -> if (isEnglish) "HD Linear Wave" else "高清线性波形"
        HapticTier.BASIC -> if (isEnglish) "Basic Vibration" else "基础震动"
    }

    companion object {
        fun resolve(context: Context, language: AppLanguage): AppStrings {
            val english = when (language) {
                AppLanguage.SYSTEM -> {
                    val locale = context.resources.configuration.locales[0]
                    !locale.language.equals("zh", ignoreCase = true)
                }
                AppLanguage.ZH -> false
                AppLanguage.EN -> true
            }
            return if (english) English else Chinese
        }

        val Chinese = AppStrings(
            isEnglish = false,
            appTitle = "息眠",
            tabBreathe = "呼吸",
            tabRecords = "记录",
            tabSettings = "设置",
            phasePrepare = "准备",
            phaseInhale = "吸气",
            phaseHold = "屏息",
            phaseExhale = "呼气",
            phaseRest = "换气",
            phaseReady = "4-7-8",
            phaseDone = "完成",
            cycleUnit = { "${it} 轮" },
            cycleProgress = { cur, total -> "$cur / $total" },
            btnStart = "开始",
            btnPause = "暂停",
            btnResume = "继续",
            btnStop = "结束",
            btnAgain = "再来一次",
            btnCancel = "取消",
            btnConfirm = "确定",
            btnUndo = "撤销",
            labelCycles = "轮数",
            labelPace = "节奏",
            paceFast = "快",
            paceStandard = "标准",
            paceSlow = "慢",
            summaryTitle = "本次完成",
            summaryCycles = { "完成 $it 轮" },
            statSessions = "总次数",
            statMinutes = "总分钟",
            statStreak = "连续天",
            chartLast7Days = "近 7 天轮数",
            emptyRecordsTitle = "暂无呼吸记录",
            emptyRecordsBody = "完成至少 1 轮后自动记录",
            recordCompleted = "完整",
            recordPartial = "部分",
            deleteRecordToast = "已删除记录",
            todayLabel = "今天",
            yesterdayLabel = "昨天",
            sectionBreathing = "呼吸",
            settingDefaultCycles = "默认轮数",
            settingPace = "节奏",
            settingPrepare = "准备倒计时",
            settingDimScreen = "屏幕调暗",
            settingScreenOff = "息屏继续",
            settingScreenOffSub = "锁屏或切后台时继续震动引导",
            sectionHaptics = "震动引导",
            settingGuideHaptics = "震动引导",
            settingHapticStyle = "震感风格",
            styleWave = "潮汐连续",
            stylePulse = "律动微脉",
            settingIntensity = "震动强度",
            settingHoldHeartbeat = "屏气微搏",
            settingHoldHeartbeatSub = "7秒屏息时的极轻慢拍",
            settingBypassSilent = "静音时仍震动",
            settingPreview = "试感",
            motorInfoTitle = "马达信息",
            motorFreqLabel = "谐振频率",
            motorQLabel = "Q 值",
            motorRangeLabel = "支持频宽",
            motorAccelLabel = "峰值加速度",
            motorPrimitivesLabel = "支持原语",
            motorNone = "系统未公开原语清单",
            motorCapAmplitude = "255 级振幅",
            motorCapEffects = { "硬件触感 $it/4" },
            motorCapEnvelope = "包络调制",
            motorCapChannels = { "${it} 通道马达" },
            motorHalHiddenHint = "系统已隐藏底层频率参数，已启用全相位高精度波形",
            sessionChannelName = "呼吸引导进行中",
            sessionNotifBody = { cur, total, ph -> "第 $cur/$total 轮 · $ph" },
            sessionNotifPaused = { cur, total -> "第 $cur/$total 轮 · 已暂停" },
            sectionAppearance = "外观",
            amoledTitle = "AMOLED 纯黑",
            settingLanguage = "语言",
            langSystem = "跟随系统",
            langZh = "中文",
            langEn = "English",
            settingUiHaptics = "界面触感",
            sectionData = "数据",
            clearRecords = "清空记录",
            clearRecordsTitle = "清空记录？",
            clearRecordsBody = { "将删除本地 $it 条记录" },
            clearRecordsDone = "记录已清空",
            appVersion = "版本",
            previewPlaying = { "试感：$it" }
        )

        val English = AppStrings(
            isEnglish = true,
            appTitle = "Breath478",
            tabBreathe = "Breathe",
            tabRecords = "Records",
            tabSettings = "Settings",
            phasePrepare = "Ready",
            phaseInhale = "Inhale",
            phaseHold = "Hold",
            phaseExhale = "Exhale",
            phaseRest = "Rest",
            phaseReady = "4-7-8",
            phaseDone = "Done",
            cycleUnit = { "$it cycles" },
            cycleProgress = { cur, total -> "$cur / $total" },
            btnStart = "Start",
            btnPause = "Pause",
            btnResume = "Resume",
            btnStop = "Stop",
            btnAgain = "Again",
            btnCancel = "Cancel",
            btnConfirm = "OK",
            btnUndo = "Undo",
            labelCycles = "Cycles",
            labelPace = "Pace",
            paceFast = "Fast",
            paceStandard = "Standard",
            paceSlow = "Slow",
            summaryTitle = "Session Complete",
            summaryCycles = { "$it cycles" },
            statSessions = "Sessions",
            statMinutes = "Minutes",
            statStreak = "Streak",
            chartLast7Days = "Last 7 Days",
            emptyRecordsTitle = "No sessions yet",
            emptyRecordsBody = "Complete at least 1 cycle to save",
            recordCompleted = "Full",
            recordPartial = "Partial",
            deleteRecordToast = "Record deleted",
            todayLabel = "Today",
            yesterdayLabel = "Yesterday",
            sectionBreathing = "Breathing",
            settingDefaultCycles = "Default cycles",
            settingPace = "Pace",
            settingPrepare = "Prepare countdown",
            settingDimScreen = "Dim screen",
            settingScreenOff = "Run with screen off",
            settingScreenOffSub = "Keep vibrating when screen locks",
            sectionHaptics = "Haptic Guide",
            settingGuideHaptics = "Haptic guidance",
            settingHapticStyle = "Haptic style",
            styleWave = "Tidal Wave",
            stylePulse = "Taptic Pulse",
            settingIntensity = "Intensity",
            settingHoldHeartbeat = "Hold micro-pulse",
            settingHoldHeartbeatSub = "Soft slow pulse during 7s hold",
            settingBypassSilent = "Vibrate in silent",
            settingPreview = "Feel test",
            motorInfoTitle = "Motor Info",
            motorFreqLabel = "Resonant freq",
            motorQLabel = "Q factor",
            motorRangeLabel = "Freq band",
            motorAccelLabel = "Max accel",
            motorPrimitivesLabel = "Primitives",
            motorNone = "Not exposed by HAL",
            motorCapAmplitude = "255-level amp",
            motorCapEffects = { "HW effects $it/4" },
            motorCapEnvelope = "Envelope API",
            motorCapChannels = { "$it vibrator(s)" },
            motorHalHiddenHint = "Low-level HAL metrics hidden; full-phase HD waveform active",
            sessionChannelName = "Active breathing guide",
            sessionNotifBody = { cur, total, ph -> "Cycle $cur/$total · $ph" },
            sessionNotifPaused = { cur, total -> "Cycle $cur/$total · Paused" },
            sectionAppearance = "Appearance",
            amoledTitle = "AMOLED Black",
            settingLanguage = "Language",
            langSystem = "System",
            langZh = "中文",
            langEn = "English",
            settingUiHaptics = "UI haptics",
            sectionData = "Data",
            clearRecords = "Clear records",
            clearRecordsTitle = "Clear records?",
            clearRecordsBody = { "Deletes $it local records" },
            clearRecordsDone = "Records cleared",
            appVersion = "Version",
            previewPlaying = { "Preview: $it" }
        )
    }
}

val LocalStrings = staticCompositionLocalOf { AppStrings.Chinese }
