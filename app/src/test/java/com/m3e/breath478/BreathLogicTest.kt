package com.m3e.breath478

import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.BreathPlan
import com.m3e.breath478.data.BreathStats
import com.m3e.breath478.data.HapticStyle
import com.m3e.breath478.data.SessionRecord
import com.m3e.breath478.haptics.BreathHapticDesigner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class BreathLogicTest {

    @Test
    fun breathPlanStandardAndSlowTimingsWithRestGap() {
        val standard = BreathPlan(cycles = 4, pace = BreathPace.STANDARD, prepareMs = 3000L)
        assertEquals(4000L, standard.inhaleMs)
        assertEquals(7000L, standard.holdMs)
        assertEquals(8000L, standard.exhaleMs)
        assertEquals(19000L, standard.cycleMs)
        assertEquals(1500L, standard.safeRestMs)
        // 3000 + 4*19000 + 3*1500 = 83500
        assertEquals(83500L, standard.totalMs)

        val pInhale0 = standard.positionAt(3000L)
        assertEquals(BreathPhase.INHALE, pInhale0.phase)
        assertEquals(0, pInhale0.cycleIndex)

        val pHold0 = standard.positionAt(3000L + 4000L)
        assertEquals(BreathPhase.HOLD, pHold0.phase)
        assertEquals(0, pHold0.cycleIndex)

        val pExhale0 = standard.positionAt(3000L + 11000L)
        assertEquals(BreathPhase.EXHALE, pExhale0.phase)
        assertEquals(0, pExhale0.cycleIndex)

        val pRest0 = standard.positionAt(3000L + 19000L)
        assertEquals(BreathPhase.REST, pRest0.phase)
        assertEquals(0, pRest0.cycleIndex)
        assertEquals(1500L, pRest0.phaseDurationMs)

        val pInhale1 = standard.positionAt(3000L + 20500L)
        assertEquals(BreathPhase.INHALE, pInhale1.phase)
        assertEquals(1, pInhale1.cycleIndex)

        // Final cycle has no REST after EXHALE
        val pLastExhaleEnd = standard.positionAt(standard.totalMs - 1L)
        assertEquals(BreathPhase.EXHALE, pLastExhaleEnd.phase)
        assertEquals(3, pLastExhaleEnd.cycleIndex)

        val pDone = standard.positionAt(83500L)
        assertEquals(BreathPhase.DONE, pDone.phase)

        val slow = BreathPlan(cycles = 4, pace = BreathPace.SLOW, prepareMs = 0L)
        assertEquals(8750L, slow.holdMs)
        val pSlowHold = slow.positionAt(slow.inhaleMs)
        assertEquals(BreathPhase.HOLD, pSlowHold.phase)
        assertEquals(9, pSlowHold.phaseSeconds)
    }

    @Test
    fun breathStatsStreakAndLast7Days() {
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 12, 22, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = nowCal.timeInMillis
        val dayMs = 24L * 60L * 60L * 1000L

        assertEquals(0, BreathStats.currentStreak(emptyList(), now))

        val recToday = SessionRecord("1", now, 76_000L, 4, 4, BreathPace.STANDARD, true)
        val recYesterday = SessionRecord("2", now - dayMs, 76_000L, 4, 4, BreathPace.STANDARD, true)
        val recThreeDaysAgo = SessionRecord("3", now - 3 * dayMs, 38_000L, 2, 4, BreathPace.STANDARD, false)

        assertEquals(2, BreathStats.currentStreak(listOf(recToday, recYesterday), now))
        assertEquals(1, BreathStats.currentStreak(listOf(recToday, recThreeDaysAgo), now))

        val last7 = BreathStats.last7Days(listOf(recToday, recYesterday, recThreeDaysAgo), now)
        assertEquals(7, last7.size)
        assertEquals(4, last7[6])
        assertEquals(4, last7[5])
        assertEquals(0, last7[4])
        assertEquals(2, last7[3])
    }

    @Test
    fun hapticDesignerFullPhaseWavesAndEnvelopesValid() {
        val phases = listOf(
            BreathPhase.PREPARE to 3000L,
            BreathPhase.INHALE to 4000L,
            BreathPhase.HOLD to 7000L,
            BreathPhase.EXHALE to 8000L,
            BreathPhase.REST to 1500L
        )

        for (style in HapticStyle.entries) {
            for ((phase, dur) in phases) {
                for (hb in listOf(true, false)) {
                    val steps = BreathHapticDesigner.phaseWaveform(
                        phase = phase,
                        phaseDurationMs = dur,
                        startOffsetMs = 0L,
                        intensity = 0.75f,
                        style = style,
                        holdHeartbeat = hb
                    )
                    if (phase == BreathPhase.REST) {
                        assertTrue("REST must stay silent", steps.isEmpty())
                        continue
                    }
                    assertTrue("steps non-empty for $phase $style hb=$hb", steps.isNotEmpty())
                    assertEquals("last step must settle to 0 for $phase $style", 0, steps.last().amplitude)
                    val total = steps.sumOf { it.durationMs }
                    assertTrue("total $total <= dur $dur for $phase $style", total <= dur + 25L)
                    for (s in steps) {
                        assertTrue("amp in 0..255", s.amplitude in 0..255)
                        assertTrue("duration > 0", s.durationMs > 0L)
                    }
                }
            }
        }

        // Verify EXHALE WAVE produces velvety receding ripples with silent troughs and a quiet tail
        val exhaleWave = BreathHapticDesigner.phaseWaveform(
            phase = BreathPhase.EXHALE,
            phaseDurationMs = 8000L,
            startOffsetMs = 0L,
            intensity = 0.8f,
            style = HapticStyle.WAVE,
            holdHeartbeat = true
        )
        assertTrue("exhaleWave has receding bell ripples", exhaleWave.size >= 20)
        assertTrue("exhaleWave includes calm silent troughs", exhaleWave.any { it.amplitude == 0 })
        assertTrue("exhaleWave ends ~650ms early for quiet tail", exhaleWave.sumOf { it.durationMs } <= 7450L)

        // Verify PULSE inhale & exhale produce sculpted steps
        val inhalePulse = BreathHapticDesigner.phaseWaveform(
            phase = BreathPhase.INHALE,
            phaseDurationMs = 4000L,
            startOffsetMs = 0L,
            intensity = 0.8f,
            style = HapticStyle.PULSE,
            holdHeartbeat = true
        )
        assertTrue("inhalePulse non-empty", inhalePulse.size >= 10)
        assertEquals("inhalePulse settles to 0", 0, inhalePulse.last().amplitude)

        val exhalePulse = BreathHapticDesigner.phaseWaveform(
            phase = BreathPhase.EXHALE,
            phaseDurationMs = 8000L,
            startOffsetMs = 0L,
            intensity = 0.8f,
            style = HapticStyle.PULSE,
            holdHeartbeat = true
        )
        assertTrue("exhalePulse non-empty", exhalePulse.size >= 10)
        assertEquals("exhalePulse settles to 0", 0, exhalePulse.last().amplitude)
        assertTrue("exhalePulse ends early", exhalePulse.sumOf { it.durationMs } <= 7450L)

        // Verify phaseEnvelope constraints when HAL envelope duration fits
        for (phase in listOf(BreathPhase.INHALE, BreathPhase.EXHALE)) {
            val dur = if (phase == BreathPhase.INHALE) 4000L else 8000L
            val env = BreathHapticDesigner.phaseEnvelope(
                phase = phase,
                phaseDurationMs = dur,
                startOffsetMs = 0L,
                intensity = 0.8f,
                maxSize = 10,
                minCpMs = 20L,
                maxCpMs = 2000L,
                maxDurationMs = 10_000L
            )
            assertTrue("phaseEnvelope non-empty for $phase", env.isNotEmpty())
            assertTrue("size <= 10", env.size <= 10)
            assertEquals("last intensity == 0", 0f, env.last().intensity, 1e-6f)
            assertTrue("sum <= dur", env.sumOf { it.durationMs } <= dur)
            for (step in env) {
                assertTrue("cp in bounds", step.durationMs in 20L..2000L)
                assertTrue("intensity in 0..1", step.intensity in 0f..1f)
                assertTrue("sharpness in 0..1", step.sharpness in 0f..1f)
            }
        }
    }
}
