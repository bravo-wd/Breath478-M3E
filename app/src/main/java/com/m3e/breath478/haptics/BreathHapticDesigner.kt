package com.m3e.breath478.haptics

import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.HapticStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin

data class EnvelopeStep(
    val intensity: Float,
    val sharpness: Float,
    val durationMs: Long
)

enum class Prim {
    CLICK,
    TICK,
    LOW_TICK,
    THUD,
    SPIN,
    QUICK_RISE,
    SLOW_RISE,
    QUICK_FALL
}

data class PrimStep(
    val prim: Prim,
    val scale: Float,
    val delayMs: Int = 0
)

data class WaveStep(
    val durationMs: Long,
    val amplitude: Int
)

/**
 * Pure Kotlin haptic choreography designer for 4-7-8 breathing across flagship X-axis LRAs.
 */
object BreathHapticDesigner {

    fun phaseWaveform(
        phase: BreathPhase,
        phaseDurationMs: Long,
        startOffsetMs: Long = 0L,
        intensity: Float,
        style: HapticStyle = HapticStyle.WAVE,
        holdHeartbeat: Boolean = true
    ): List<WaveStep> {
        val remainingMs = (phaseDurationMs - startOffsetMs).coerceAtLeast(0L)
        if (phaseDurationMs <= 0L || remainingMs < 40L) return emptyList()
        if (phase == BreathPhase.REST || phase == BreathPhase.DONE) return emptyList()

        val i = intensity.coerceIn(0.1f, 1.0f)

        return when (phase) {
            BreathPhase.PREPARE -> prepareWaveform(phaseDurationMs, startOffsetMs, i)
            BreathPhase.INHALE -> when (style) {
                HapticStyle.WAVE -> inhaleWave(phaseDurationMs, startOffsetMs, i)
                HapticStyle.PULSE -> inhalePulse(phaseDurationMs, startOffsetMs, i)
            }
            BreathPhase.HOLD -> holdWaveform(phaseDurationMs, startOffsetMs, i, holdHeartbeat)
            BreathPhase.EXHALE -> when (style) {
                HapticStyle.WAVE -> exhaleWave(phaseDurationMs, startOffsetMs, i)
                HapticStyle.PULSE -> exhalePulse(phaseDurationMs, startOffsetMs, i)
            }
            BreathPhase.REST, BreathPhase.DONE -> emptyList()
        }
    }

    fun phaseEnvelope(
        phase: BreathPhase,
        phaseDurationMs: Long,
        startOffsetMs: Long = 0L,
        intensity: Float,
        maxSize: Int,
        minCpMs: Long,
        maxCpMs: Long,
        maxDurationMs: Long
    ): List<EnvelopeStep> {
        val remainingMs = (phaseDurationMs - startOffsetMs).coerceAtLeast(0L)
        if (maxSize < 4 || minCpMs <= 0L || maxCpMs < minCpMs) return emptyList()
        if (phase != BreathPhase.INHALE && phase != BreathPhase.EXHALE) return emptyList()

        val i = intensity.coerceIn(0.1f, 1.0f)
        val raw: List<EnvelopeStep> = when (phase) {
            BreathPhase.INHALE -> {
                if (remainingMs > maxDurationMs || remainingMs < minCpMs * 4) return emptyList()
                val steps = mutableListOf<EnvelopeStep>()
                var cursor = startOffsetMs
                if (startOffsetMs == 0L && maxSize >= 8 && remainingMs >= 600L) {
                    val t1 = 24L.coerceIn(minCpMs, maxCpMs)
                    val g1 = 66L.coerceIn(minCpMs, maxCpMs)
                    val t2 = 28L.coerceIn(minCpMs, maxCpMs)
                    val g2 = 102L.coerceIn(minCpMs, maxCpMs)
                    steps += EnvelopeStep((0.40f * i).coerceIn(0.05f, 1f), 0.90f, t1)
                    steps += EnvelopeStep(0f, 0.30f, g1)
                    steps += EnvelopeStep((0.58f * i).coerceIn(0.05f, 1f), 0.92f, t2)
                    steps += EnvelopeStep(0f, 0.25f, g2)
                    cursor += t1 + g1 + t2 + g2
                }
                val bodyRemaining = (phaseDurationMs - cursor - 60L).coerceAtLeast(minCpMs * 2)
                val bodyCount = (maxSize - steps.size).coerceIn(2, 6)
                val sliceMs = (bodyRemaining / bodyCount).coerceIn(minCpMs, maxCpMs)
                for (idx in 0 until bodyCount) {
                    val u = (idx + 1).toFloat() / bodyCount.toFloat()
                    val isLast = idx == bodyCount - 1
                    val swell = if (isLast) 0f else (0.12f + 0.56f * sin(PI / 2.0 * u).toFloat().pow(1.45f)) * i
                    val sharp = (0.22f + 0.36f * u).coerceIn(0f, 1f)
                    steps += EnvelopeStep(swell.coerceIn(0f, 1f), sharp, sliceMs)
                }
                steps
            }

            BreathPhase.EXHALE -> {
                val activeEnd = (phaseDurationMs - 600L).coerceAtLeast(phaseDurationMs / 2L)
                val activeRem = (activeEnd - startOffsetMs).coerceAtLeast(0L)
                if (activeRem < minCpMs * 4 || activeRem > maxDurationMs) return emptyList()
                val steps = mutableListOf<EnvelopeStep>()
                val easeMs = 350L.coerceIn(minCpMs, minOf(maxCpMs, activeRem / 3L))
                steps += EnvelopeStep((0.60f * i).coerceIn(0.08f, 1f), 0.36f, easeMs)
                val decayRem = (activeRem - easeMs).coerceAtLeast(minCpMs)
                val decayCount = (maxSize - 1).coerceIn(2, 7)
                val sliceMs = (decayRem / decayCount).coerceIn(minCpMs, maxCpMs)
                for (idx in 0 until decayCount) {
                    val u = (idx + 1).toFloat() / decayCount.toFloat()
                    val isLast = idx == decayCount - 1
                    val amp = if (isLast) 0f else (0.60f * i * cos(PI / 2.0 * u).toFloat().pow(1.7f))
                    val sharp = (0.36f - 0.24f * u).coerceIn(0f, 1f)
                    steps += EnvelopeStep(amp.coerceIn(0f, 1f), sharp, sliceMs)
                }
                steps
            }

            else -> emptyList()
        }

        return normalizeEnvelope(raw, remainingMs, maxSize, minCpMs, maxCpMs)
    }

    /**
     * Kept for single-chunk testing and legacy compatibility.
     */
    fun envelope(
        phase: BreathPhase,
        secondIndex: Int,
        phaseSeconds: Int,
        chunkMs: Long,
        intensity: Float,
        isPhaseStart: Boolean,
        holdHeartbeat: Boolean = true,
        maxSize: Int = 16,
        minCpMs: Long = 20L,
        maxCpMs: Long = 1000L
    ): List<EnvelopeStep> {
        if (chunkMs < minCpMs || maxSize < 2 || phase == BreathPhase.DONE || phase == BreathPhase.REST) {
            return emptyList()
        }
        val i = intensity.coerceIn(0.1f, 1.0f)
        val totalSecs = phaseSeconds.coerceAtLeast(1)
        val k = ((secondIndex + 1).toFloat() / totalSecs.toFloat()).coerceIn(0f, 1f)

        val raw = when (phase) {
            BreathPhase.INHALE -> {
                val peak = (i * (0.25f + 0.50f * k)).coerceIn(0.05f, 1f)
                val sharp = (0.25f + 0.30f * k).coerceIn(0f, 1f)
                val leadMs = if (isPhaseStart && maxSize >= 3 && chunkMs >= minCpMs * 3) {
                    40L.coerceIn(minCpMs, maxCpMs)
                } else 0L
                val bodyMs = (chunkMs - leadMs).coerceAtLeast(minCpMs * 2)
                val rampMs = (bodyMs * 0.70f).roundToLong().coerceIn(minCpMs, maxCpMs)
                val relMs = (bodyMs - rampMs).coerceIn(minCpMs, maxCpMs)
                buildList {
                    if (leadMs > 0L) add(EnvelopeStep((peak * 0.85f).coerceIn(0.05f, 1f), 0.80f, leadMs))
                    add(EnvelopeStep(peak, sharp, rampMs))
                    add(EnvelopeStep(0f, (sharp * 0.6f).coerceIn(0f, 1f), relMs))
                }
            }
            BreathPhase.HOLD -> {
                if (holdHeartbeat) {
                    listOf(
                        EnvelopeStep((i * 0.22f).coerceIn(0.05f, 1f), 0.60f, 60L.coerceIn(minCpMs, maxCpMs)),
                        EnvelopeStep(0f, 0.35f, 70L.coerceIn(minCpMs, maxCpMs))
                    )
                } else if (isPhaseStart) {
                    listOf(
                        EnvelopeStep((i * 0.24f).coerceIn(0.05f, 1f), 0.55f, 55L.coerceIn(minCpMs, maxCpMs)),
                        EnvelopeStep(0f, 0.30f, 90L.coerceIn(minCpMs, maxCpMs))
                    )
                } else emptyList()
            }
            BreathPhase.EXHALE -> {
                val peak = (i * (0.62f - 0.48f * k)).coerceIn(0.08f, 1f)
                val hitMs = 60L.coerceIn(minCpMs, maxCpMs)
                val decayMs = (chunkMs - hitMs).coerceIn(minCpMs, maxCpMs)
                listOf(
                    EnvelopeStep(peak, 0.28f, hitMs),
                    EnvelopeStep(0f, 0.14f, decayMs)
                )
            }
            BreathPhase.PREPARE -> listOf(
                EnvelopeStep((i * 0.40f).coerceIn(0.08f, 1f), 0.90f, 30L.coerceIn(minCpMs, maxCpMs)),
                EnvelopeStep(0f, 0.50f, 30L.coerceIn(minCpMs, maxCpMs))
            )
            BreathPhase.REST, BreathPhase.DONE -> emptyList()
        }
        return normalizeEnvelope(raw, chunkMs, maxSize, minCpMs, maxCpMs)
    }

    fun completion(
        intensity: Float,
        maxSize: Int = 16,
        minCpMs: Long = 20L,
        maxCpMs: Long = 1000L
    ): List<EnvelopeStep> {
        val i = intensity.coerceIn(0.1f, 1.0f)
        val raw = listOf(
            EnvelopeStep((0.50f * i).coerceIn(0.08f, 1f), 0.35f, 180L),
            EnvelopeStep(0f, 0.20f, 140L),
            EnvelopeStep((0.35f * i).coerceIn(0.06f, 1f), 0.28f, 200L),
            EnvelopeStep(0f, 0.18f, 140L),
            EnvelopeStep((0.20f * i).coerceIn(0.05f, 1f), 0.20f, 220L),
            EnvelopeStep(0f, 0.12f, 220L)
        )
        return normalizeEnvelope(raw, 1200L, maxSize, minCpMs, maxCpMs)
    }

    fun completionWaveform(intensity: Float): List<WaveStep> {
        val i = intensity.coerceIn(0.1f, 1.0f)
        return listOf(
            WaveStep(160L, (130f * i).roundToInt().coerceIn(25, 255)),
            WaveStep(120L, 0),
            WaveStep(180L, (92f * i).roundToInt().coerceIn(20, 255)),
            WaveStep(130L, 0),
            WaveStep(200L, (56f * i).roundToInt().coerceIn(15, 255)),
            WaveStep(60L, 0)
        )
    }

    private fun prepareWaveform(phaseDurationMs: Long, startOffsetMs: Long, i: Float): List<WaveStep> {
        val out = mutableListOf<WaveStep>()
        var cursor = startOffsetMs
        var beat = 0L
        val tickAmp = (105f * i).roundToInt().coerceIn(24, 255)
        while (beat <= phaseDurationMs - 200L) {
            if (beat >= cursor) {
                val wait = beat - cursor
                if (wait > 0L) out += WaveStep(wait, 0)
                out += WaveStep(24L, tickAmp)
                cursor = beat + 24L
            }
            beat += 1000L
        }
        if (out.isEmpty()) return emptyList()
        out += WaveStep(20L, 0)
        return out
    }

    private fun inhaleWave(phaseDurationMs: Long, startOffsetMs: Long, i: Float): List<WaveStep> {
        val out = mutableListOf<WaveStep>()
        var cursor = startOffsetMs

        // Crisp double-tap signals "New Cycle: 4s Inhale begins" with eyes closed.
        if (startOffsetMs == 0L && phaseDurationMs >= 800L) {
            out += WaveStep(24L, (105f * i).roundToInt().coerceIn(20, 255))
            out += WaveStep(66L, 0)
            out += WaveStep(28L, (150f * i).roundToInt().coerceIn(28, 255))
            out += WaveStep(102L, 0)
            cursor = 220L
        }

        val swellEnd = (phaseDurationMs - 60L).coerceAtLeast(cursor + 40L)
        val stepMs = 20L
        val totalSpan = (phaseDurationMs - 220L).coerceAtLeast(100L).toFloat()
        val steps = ((swellEnd - cursor) / stepMs).toInt().coerceAtLeast(2)

        for (idx in 0 until steps - 1) {
            val t = cursor + idx * stepMs
            val u = ((t - 220L).coerceAtLeast(0L).toFloat() / totalSpan).coerceIn(0f, 1f)
            val curve = sin(PI / 2.0 * u).toFloat().pow(1.45f)
            val taperOut = if (u > 0.88f) ((1f - u) / 0.12f).coerceIn(0f, 1f) else 1f
            val resumeIn = if (startOffsetMs > 0L) ((idx + 1).toFloat() / 6f).coerceIn(0f, 1f) else 1f
            val rawAmp = (14f + 156f * curve) * i * taperOut * resumeIn
            out += WaveStep(stepMs, rawAmp.roundToInt().coerceIn(0, 255))
        }
        out += WaveStep(stepMs, 0)
        return out
    }

    private fun inhalePulse(phaseDurationMs: Long, startOffsetMs: Long, i: Float): List<WaveStep> {
        val out = mutableListOf<WaveStep>()
        var cursor = startOffsetMs

        if (startOffsetMs == 0L && phaseDurationMs >= 800L) {
            out += WaveStep(22L, (102f * i).roundToInt().coerceIn(20, 255))
            out += WaveStep(64L, 0)
            out += WaveStep(26L, (148f * i).roundToInt().coerceIn(28, 255))
            out += WaveStep(150L, 0)
            cursor = 262L
        }

        val limit = (phaseDurationMs - 100L).coerceAtLeast(cursor)
        val span = (limit - 262L).coerceAtLeast(100L).toFloat()
        while (cursor + 28L <= limit) {
            val u = ((cursor - 262L).coerceAtLeast(0L).toFloat() / span).coerceIn(0f, 1f)
            val widthMs = (16f + 10f * u).roundToLong().coerceIn(14L, 28L)
            val curve = sin(PI / 2.0 * u).toFloat().pow(1.25f)
            val amp = ((38f + 130f * curve) * i).roundToInt().coerceIn(18, 255)
            out += WaveStep(widthMs, amp)
            cursor += widthMs
            val interval = (330f - 185f * u.pow(1.15f)).roundToLong().coerceAtLeast(120L)
            val gap = minOf(interval, limit - cursor)
            if (gap > 0L) {
                out += WaveStep(gap, 0)
                cursor += gap
            } else break
        }
        if (out.isEmpty() || out.last().amplitude != 0) {
            out += WaveStep(20L, 0)
        }
        return out
    }

    private fun holdWaveform(
        phaseDurationMs: Long,
        startOffsetMs: Long,
        i: Float,
        holdHeartbeat: Boolean
    ): List<WaveStep> {
        val out = mutableListOf<WaveStep>()
        var cursor = startOffsetMs

        // Soft low-energy transition thud marking start of 7s Hold.
        if (startOffsetMs == 0L && phaseDurationMs >= 300L) {
            out += WaveStep(20L, (55f * i).roundToInt().coerceIn(16, 255))
            out += WaveStep(25L, (82f * i).roundToInt().coerceIn(20, 255))
            out += WaveStep(25L, (45f * i).roundToInt().coerceIn(14, 255))
            cursor = 70L
        }

        if (holdHeartbeat) {
            val lubAmp = (52f * i).roundToInt().coerceIn(14, 255)
            val dubAmp = (30f * i).roundToInt().coerceIn(10, 255)
            var beatAt = 1850L
            while (beatAt <= phaseDurationMs - 450L) {
                if (beatAt >= cursor) {
                    val wait = beatAt - cursor
                    if (wait > 0L) out += WaveStep(wait, 0)
                    out += WaveStep(22L, lubAmp)
                    out += WaveStep(100L, 0)
                    out += WaveStep(16L, dubAmp)
                    cursor = beatAt + 138L
                }
                beatAt += 1850L
            }
        }

        if (out.isEmpty()) return emptyList()
        if (out.last().amplitude != 0) out += WaveStep(20L, 0)
        return out
    }

    private fun exhaleWave(phaseDurationMs: Long, startOffsetMs: Long, i: Float): List<WaveStep> {
        val activeEnd = (phaseDurationMs - 650L).coerceAtLeast(minOf(phaseDurationMs - 40L, 1000L))
        if (startOffsetMs >= activeEnd) return emptyList()

        // Velvety receding tide-ripples instead of continuous buzz
        val out = mutableListOf<WaveStep>()
        var cursor = startOffsetMs
        if (startOffsetMs == 0L && activeEnd > 300L) {
            out += WaveStep(120L, 0)
            cursor = 120L
        }

        val span = (activeEnd - 120L).coerceAtLeast(200L).toFloat()
        while (cursor + 80L <= activeEnd) {
            val u = ((cursor - 120L).coerceAtLeast(0L).toFloat() / span).coerceIn(0f, 1f)
            val peak = ((145f - 115f * u.pow(0.95f)) * i).coerceIn(16f, 255f)
            out += WaveStep(20L, (peak * 0.55f).roundToInt().coerceIn(10, 255))
            out += WaveStep(28L, peak.roundToInt().coerceIn(14, 255))
            out += WaveStep(32L, (peak * 0.45f).roundToInt().coerceIn(8, 255))
            cursor += 80L
            val interval = (340f + 820f * u.pow(1.25f)).roundToLong()
            val gap = minOf(interval, activeEnd - cursor)
            if (gap > 0L) {
                out += WaveStep(gap, 0)
                cursor += gap
            } else break
        }
        if (out.isEmpty()) return emptyList()
        if (out.last().amplitude != 0) out += WaveStep(20L, 0)
        return out
    }

    private fun exhalePulse(phaseDurationMs: Long, startOffsetMs: Long, i: Float): List<WaveStep> {
        val activeEnd = (phaseDurationMs - 650L).coerceAtLeast(minOf(phaseDurationMs - 40L, 1000L))
        if (startOffsetMs >= activeEnd) return emptyList()

        val out = mutableListOf<WaveStep>()
        var cursor = startOffsetMs
        if (startOffsetMs == 0L && activeEnd > 300L) {
            out += WaveStep(140L, 0)
            cursor = 140L
        }

        val span = (activeEnd - 140L).coerceAtLeast(200L).toFloat()
        while (cursor + 36L <= activeEnd) {
            val u = ((cursor - 140L).coerceAtLeast(0L).toFloat() / span).coerceIn(0f, 1f)
            val peak = ((142f - 114f * u.pow(0.90f)) * i).coerceIn(16f, 255f)
            val coreMs = (22f - 8f * u).roundToLong().coerceIn(12L, 24L)
            val tailMs = (14f - 4f * u).roundToLong().coerceIn(10L, 16L)
            out += WaveStep(coreMs, peak.roundToInt().coerceIn(14, 255))
            out += WaveStep(tailMs, (peak * 0.45f).roundToInt().coerceIn(8, 255))
            cursor += coreMs + tailMs
            val interval = (340f + 840f * u.pow(1.25f)).roundToLong()
            val gap = minOf(interval, activeEnd - cursor)
            if (gap > 0L) {
                out += WaveStep(gap, 0)
                cursor += gap
            } else break
        }
        if (out.isEmpty()) return emptyList()
        if (out.last().amplitude != 0) out += WaveStep(20L, 0)
        return out
    }

    private fun normalizeEnvelope(
        raw: List<EnvelopeStep>,
        chunkMs: Long,
        maxSize: Int,
        minCpMs: Long,
        maxCpMs: Long
    ): List<EnvelopeStep> {
        if (raw.isEmpty() || maxSize < 2 || chunkMs < minCpMs * 2) return emptyList()

        val clamped = raw.map {
            EnvelopeStep(
                intensity = it.intensity.coerceIn(0f, 1f),
                sharpness = it.sharpness.coerceIn(0f, 1f),
                durationMs = it.durationMs.coerceIn(minCpMs, maxCpMs)
            )
        }.toMutableList()

        while (clamped.size > maxSize) {
            clamped.removeAt(clamped.size - 2)
        }

        val last = clamped.last()
        if (last.intensity != 0f) {
            clamped[clamped.lastIndex] = last.copy(intensity = 0f)
        }

        while (clamped.size > 2 && clamped.size * minCpMs > chunkMs) {
            clamped.removeAt(clamped.size - 2)
        }

        val total = clamped.sumOf { it.durationMs }
        if (total > chunkMs && total > 0L) {
            val scale = chunkMs.toDouble() / total.toDouble()
            for (idx in clamped.indices) {
                val scaled = (clamped[idx].durationMs * scale).toLong().coerceIn(minCpMs, maxCpMs)
                clamped[idx] = clamped[idx].copy(durationMs = scaled)
            }
            var overflow = clamped.sumOf { it.durationMs } - chunkMs
            var idx = clamped.lastIndex
            while (overflow > 0L && idx >= 0) {
                val reducible = (clamped[idx].durationMs - minCpMs).coerceAtLeast(0L)
                val take = minOf(reducible, overflow)
                if (take > 0L) {
                    clamped[idx] = clamped[idx].copy(durationMs = clamped[idx].durationMs - take)
                    overflow -= take
                }
                idx -= 1
            }
        }

        return if (clamped.sumOf { it.durationMs } <= chunkMs) clamped else emptyList()
    }
}
