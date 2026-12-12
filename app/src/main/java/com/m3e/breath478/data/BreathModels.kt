package com.m3e.breath478.data

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToLong

enum class ThemeMode(val label: String) {
    SYSTEM("自动"),
    DARK("暗色模式")
}

enum class AppLanguage {
    SYSTEM,
    ZH,
    EN
}

enum class PulseColorSeed(val label: String, val accentArgb: Long, val tertiaryArgb: Long) {
    ORION("星云靛", 0xFF4C4ECD, 0xFFCCFE82),
    OCEAN("晴海蓝", 0xFF006591, 0xFFFD8D9A),
    FOREST("森屿绿", 0xFF196D33, 0xFFFFAD3B),
    DYNAMIC("壁纸色", 0xFF4C4ECD, 0xFFCCFE82)
}

enum class BreathPace(val factor: Float) {
    FAST(0.75f),
    STANDARD(1.0f),
    SLOW(1.25f)
}

enum class HapticStyle {
    WAVE,
    PULSE
}

enum class BreathPhase {
    PREPARE,
    INHALE,
    HOLD,
    EXHALE,
    REST,
    DONE
}

data class BreathPosition(
    val phase: BreathPhase,
    val cycleIndex: Int,
    val phaseElapsedMs: Long,
    val phaseDurationMs: Long,
    val secondIndex: Int,
    val phaseSeconds: Int
) {
    val phaseRemainingMs: Long
        get() = (phaseDurationMs - phaseElapsedMs).coerceAtLeast(0L)

    val countdownSeconds: Int
        get() = if (phaseDurationMs <= 0L) 0 else ceil(phaseRemainingMs / 1000.0).toInt().coerceAtLeast(1)

    val phaseProgress: Float
        get() = if (phaseDurationMs <= 0L) 0f else (phaseElapsedMs.toFloat() / phaseDurationMs.toFloat()).coerceIn(0f, 1f)
}

data class BreathPlan(
    val cycles: Int,
    val pace: BreathPace,
    val prepareMs: Long,
    val restMs: Long = 1500L
) {
    val inhaleMs: Long = (4000f * pace.factor).roundToLong()
    val holdMs: Long = (7000f * pace.factor).roundToLong()
    val exhaleMs: Long = (8000f * pace.factor).roundToLong()
    val cycleMs: Long = inhaleMs + holdMs + exhaleMs
    val safeRestMs: Long = restMs.coerceAtLeast(0L)
    val slotMs: Long = cycleMs + safeRestMs
    val totalMs: Long = prepareMs.coerceAtLeast(0L) +
        cycles.coerceAtLeast(1) * cycleMs +
        (cycles.coerceAtLeast(1) - 1) * safeRestMs

    fun positionAt(elapsedMs: Long): BreathPosition {
        val safeCycles = cycles.coerceAtLeast(1)
        val prep = prepareMs.coerceAtLeast(0L)
        val t = elapsedMs.coerceAtLeast(0L)

        if (t >= totalMs) {
            return BreathPosition(
                phase = BreathPhase.DONE,
                cycleIndex = safeCycles,
                phaseElapsedMs = 0L,
                phaseDurationMs = 0L,
                secondIndex = 0,
                phaseSeconds = 0
            )
        }

        if (prep > 0L && t < prep) {
            return BreathPosition(
                phase = BreathPhase.PREPARE,
                cycleIndex = 0,
                phaseElapsedMs = t,
                phaseDurationMs = prep,
                secondIndex = (t / 1000L).toInt(),
                phaseSeconds = ceil(prep / 1000.0).toInt()
            )
        }

        val active = t - prep
        val cycleIndex = (active / slotMs).toInt().coerceIn(0, safeCycles - 1)
        val inSlot = active - cycleIndex * slotMs

        val (phase, phaseElapsed, phaseDuration) = when {
            inSlot < inhaleMs -> Triple(BreathPhase.INHALE, inSlot, inhaleMs)
            inSlot < inhaleMs + holdMs -> Triple(BreathPhase.HOLD, inSlot - inhaleMs, holdMs)
            inSlot < cycleMs || safeRestMs == 0L || cycleIndex == safeCycles - 1 ->
                Triple(BreathPhase.EXHALE, inSlot - inhaleMs - holdMs, exhaleMs)
            else -> Triple(BreathPhase.REST, inSlot - cycleMs, safeRestMs)
        }

        return BreathPosition(
            phase = phase,
            cycleIndex = cycleIndex,
            phaseElapsedMs = phaseElapsed,
            phaseDurationMs = phaseDuration,
            secondIndex = (phaseElapsed / 1000L).toInt(),
            phaseSeconds = ceil(phaseDuration / 1000.0).toInt()
        )
    }

    fun nextWakeupElapsedMs(currentElapsedMs: Long): Long {
        val pos = positionAt(currentElapsedMs)
        if (pos.phase == BreathPhase.DONE) return totalMs
        val phaseStart = currentElapsedMs - pos.phaseElapsedMs
        val phaseEnd = phaseStart + pos.phaseDurationMs
        val nextSec = phaseStart + (pos.secondIndex + 1L) * 1000L
        return minOf(nextSec, phaseEnd).coerceAtMost(totalMs)
    }
}

data class SessionRecord(
    val id: String,
    val startedAt: Long,
    val durationMs: Long,
    val cyclesCompleted: Int,
    val cyclesTarget: Int,
    val pace: BreathPace,
    val completed: Boolean
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("startedAt", startedAt)
        put("durationMs", durationMs)
        put("cyclesCompleted", cyclesCompleted)
        put("cyclesTarget", cyclesTarget)
        put("pace", pace.name)
        put("completed", completed)
    }

    companion object {
        fun fromJson(obj: JSONObject): SessionRecord {
            val pace = runCatching {
                BreathPace.valueOf(obj.optString("pace", BreathPace.STANDARD.name))
            }.getOrDefault(BreathPace.STANDARD)
            return SessionRecord(
                id = obj.optString("id", obj.optLong("startedAt").toString()),
                startedAt = obj.optLong("startedAt", 0L),
                durationMs = obj.optLong("durationMs", 0L),
                cyclesCompleted = obj.optInt("cyclesCompleted", 0),
                cyclesTarget = obj.optInt("cyclesTarget", 4),
                pace = pace,
                completed = obj.optBoolean("completed", false)
            )
        }
    }
}

object BreathStats {
    fun dateKey(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun totalSessions(records: List<SessionRecord>): Int = records.size

    fun totalMinutes(records: List<SessionRecord>): Int =
        (records.sumOf { it.durationMs.coerceAtLeast(0L) } / 60_000L).toInt()

    fun currentStreak(records: List<SessionRecord>, nowMillis: Long): Int {
        if (records.isEmpty()) return 0
        val activeDays = records.mapTo(HashSet()) { dateKey(it.startedAt) }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayKey = dateKey(cal.timeInMillis)
        if (todayKey !in activeDays) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (dateKey(cal.timeInMillis) !in activeDays) return 0
        }
        var streak = 0
        while (dateKey(cal.timeInMillis) in activeDays) {
            streak += 1
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun last7Days(records: List<SessionRecord>, nowMillis: Long): List<Int> {
        val byDay = HashMap<String, Int>()
        for (r in records) {
            val k = dateKey(r.startedAt)
            byDay[k] = (byDay[k] ?: 0) + r.cyclesCompleted.coerceAtLeast(0)
        }
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -6)
        }
        return List(7) {
            val k = dateKey(cal.timeInMillis)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            byDay[k] ?: 0
        }
    }
}
