package com.m3e.breath478.haptics

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.BreathPlan
import com.m3e.breath478.data.BreathPosition
import com.m3e.breath478.data.BreathStore
import com.m3e.breath478.data.HapticStyle
import kotlinx.coroutines.delay

enum class HapticTier {
    ENVELOPE,
    HD_WAVE,
    BASIC
}

data class MotorInfo(
    val tier: HapticTier,
    val vibratorCount: Int,
    val amplitudeControl: Boolean,
    val envelopeSupported: Boolean,
    val supportedEffectsCount: Int,
    val supportedPrimitives: List<String>,
    val resonantFrequencyHz: Float?,
    val qFactor: Float?,
    val freqRangeHz: Pair<Float, Float>?,
    val maxAccelerationGs: Float?
)

/**
 * Multi-tier Android linear-motor (LRA) engine for 4-7-8 breathing guidance.
 * Plays unbroken full-phase smooth waveforms (and Android 16 hardware envelopes
 * where full phase duration is supported) tuned for wideband X-axis LRAs.
 */
object BreathHaptics {

    private data class Capabilities(
        val detectedTier: HapticTier,
        val vibratorCount: Int,
        val envMaxSize: Int,
        val envMinCpMs: Long,
        val envMaxCpMs: Long,
        val envMaxDurationMs: Long,
        val amplitudeControl: Boolean,
        val envelopeSupported: Boolean,
        val supportedEffectsCount: Int,
        val supportedPrimitives: Set<Prim>,
        val resonantHz: Float?,
        val qFactor: Float?,
        val freqRangeHz: Pair<Float, Float>?,
        val maxAccelerationGs: Float?
    )

    @Volatile
    private var cached: Capabilities? = null

    @Volatile
    private var envelopeBlocked: Boolean = false

    fun playPhase(context: Context, position: BreathPosition) {
        val phase = position.phase
        if (phase == BreathPhase.REST || phase == BreathPhase.DONE) {
            cancel(context)
            return
        }
        val vibrator = resolveVibrator(context) ?: return
        val caps = resolveCapabilities(context, vibrator)
        val tier = effectiveTier(caps)
        val style = BreathStore.hapticStyle.value
        val intensity = BreathStore.hapticIntensity.value
        val holdHeartbeat = BreathStore.holdHeartbeat.value

        if (tier == HapticTier.ENVELOPE && style == HapticStyle.WAVE && phase == BreathPhase.INHALE) {
            val envOutcome = buildPhaseEnvelopeOutcome(
                caps = caps,
                phase = phase,
                phaseDurationMs = position.phaseDurationMs,
                startOffsetMs = position.phaseElapsedMs,
                intensity = intensity
            )
            if (envOutcome != null && dispatch(context, vibrator, envOutcome)) {
                return
            }
            // If envelope build or vibrate fails (or phase exceeds HAL envelope window),
            // play seamless HD_WAVE for this phase; permanently disable envelope only if dispatch threw.
        }

        val waveTier = if (caps.amplitudeControl) HapticTier.HD_WAVE else HapticTier.BASIC
        when (waveTier) {
            HapticTier.HD_WAVE -> {
                val steps = BreathHapticDesigner.phaseWaveform(
                    phase = phase,
                    phaseDurationMs = position.phaseDurationMs,
                    startOffsetMs = position.phaseElapsedMs,
                    intensity = intensity,
                    style = style,
                    holdHeartbeat = holdHeartbeat
                )
                if (steps.isEmpty()) {
                    cancel(context)
                    return
                }
                buildWaveformEffect(steps)?.let { dispatch(context, vibrator, it) }
            }

            HapticTier.BASIC, HapticTier.ENVELOPE -> {
                val ms = when (phase) {
                    BreathPhase.INHALE -> 280L
                    BreathPhase.HOLD -> 90L
                    BreathPhase.EXHALE -> 360L
                    BreathPhase.PREPARE -> 30L
                    BreathPhase.REST, BreathPhase.DONE -> {
                        cancel(context)
                        return
                    }
                }
                dispatch(context, vibrator, VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    suspend fun playPhasePreview(context: Context, phase: BreathPhase) {
        val plan = BreathPlan(cycles = 1, pace = BreathStore.pace.value, prepareMs = 0L)
        val durationMs = when (phase) {
            BreathPhase.INHALE -> plan.inhaleMs
            BreathPhase.HOLD -> plan.holdMs
            BreathPhase.EXHALE -> plan.exhaleMs
            BreathPhase.PREPARE -> 3000L
            BreathPhase.REST, BreathPhase.DONE -> return
        }
        val pos = BreathPosition(
            phase = phase,
            cycleIndex = 0,
            phaseElapsedMs = 0L,
            phaseDurationMs = durationMs,
            secondIndex = 0,
            phaseSeconds = ((durationMs + 999L) / 1000L).toInt().coerceAtLeast(1)
        )
        try {
            playPhase(context, pos)
            delay(durationMs)
        } finally {
            cancel(context)
        }
    }

    fun playCompletion(context: Context) {
        val vibrator = resolveVibrator(context) ?: return
        val caps = resolveCapabilities(context, vibrator)
        val tier = effectiveTier(caps)
        val intensity = BreathStore.hapticIntensity.value

        if (tier == HapticTier.ENVELOPE) {
            val steps = BreathHapticDesigner.completion(
                intensity = intensity,
                maxSize = caps.envMaxSize,
                minCpMs = caps.envMinCpMs,
                maxCpMs = caps.envMaxCpMs
            )
            val envEffect = if (steps.isNotEmpty()) buildEnvelopeEffect(steps) else null
            if (envEffect != null && dispatch(context, vibrator, envEffect)) {
                return
            }
        }

        val effect = if (caps.amplitudeControl) {
            buildWaveformEffect(BreathHapticDesigner.completionWaveform(intensity))
        } else {
            VibrationEffect.createWaveform(longArrayOf(0L, 120L, 120L, 90L, 120L, 60L), -1)
        }
        if (effect != null) dispatch(context, vibrator, effect)
    }

    fun cancel(context: Context) {
        runCatching { resolveVibrator(context)?.cancel() }
    }

    fun motorInfo(context: Context): MotorInfo {
        val vibrator = resolveVibrator(context)
        if (vibrator == null) {
            return MotorInfo(
                tier = HapticTier.BASIC,
                vibratorCount = 0,
                amplitudeControl = false,
                envelopeSupported = false,
                supportedEffectsCount = 0,
                supportedPrimitives = emptyList(),
                resonantFrequencyHz = null,
                qFactor = null,
                freqRangeHz = null,
                maxAccelerationGs = null
            )
        }
        val caps = resolveCapabilities(context, vibrator)
        return MotorInfo(
            tier = effectiveTier(caps),
            vibratorCount = caps.vibratorCount,
            amplitudeControl = caps.amplitudeControl,
            envelopeSupported = caps.envelopeSupported,
            supportedEffectsCount = caps.supportedEffectsCount,
            supportedPrimitives = caps.supportedPrimitives.map { it.name },
            resonantFrequencyHz = caps.resonantHz,
            qFactor = caps.qFactor,
            freqRangeHz = caps.freqRangeHz,
            maxAccelerationGs = caps.maxAccelerationGs
        )
    }

    private fun buildPhaseEnvelopeOutcome(
        caps: Capabilities,
        phase: BreathPhase,
        phaseDurationMs: Long,
        startOffsetMs: Long,
        intensity: Float
    ): VibrationEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return null
        val steps = BreathHapticDesigner.phaseEnvelope(
            phase = phase,
            phaseDurationMs = phaseDurationMs,
            startOffsetMs = startOffsetMs,
            intensity = intensity,
            maxSize = caps.envMaxSize,
            minCpMs = caps.envMinCpMs,
            maxCpMs = caps.envMaxCpMs,
            maxDurationMs = caps.envMaxDurationMs
        )
        if (steps.isEmpty()) return null
        val effect = buildEnvelopeEffect(steps)
        if (effect == null) {
            envelopeBlocked = true
        }
        return effect
    }

    private fun buildEnvelopeEffect(steps: List<EnvelopeStep>): VibrationEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return null
        return runCatching {
            val builder = VibrationEffect.BasicEnvelopeBuilder()
                .setInitialSharpness(steps.first().sharpness.coerceIn(0f, 1f))
            for (step in steps) {
                builder.addControlPoint(
                    step.intensity.coerceIn(0f, 1f),
                    step.sharpness.coerceIn(0f, 1f),
                    step.durationMs
                )
            }
            builder.build()
        }.getOrNull()
    }

    private fun buildWaveformEffect(steps: List<WaveStep>): VibrationEffect? {
        return runCatching {
            val timings = LongArray(steps.size) { steps[it].durationMs.coerceAtLeast(1L) }
            val amps = IntArray(steps.size) { steps[it].amplitude.coerceIn(0, 255) }
            VibrationEffect.createWaveform(timings, amps, -1)
        }.getOrNull()
    }

    private fun dispatch(context: Context, vibrator: Vibrator, effect: VibrationEffect): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val screenOff = pm != null && !pm.isInteractive
        val useAlarmUsage = BreathStore.bypassSilent.value || screenOff
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val usage = if (useAlarmUsage) {
                    VibrationAttributes.USAGE_ALARM
                } else {
                    VibrationAttributes.USAGE_MEDIA
                }
                val attrs = VibrationAttributes.Builder().setUsage(usage).build()
                vibrator.vibrate(effect, attrs)
            } else {
                @Suppress("DEPRECATION")
                val attrs = AudioAttributes.Builder()
                    .setUsage(if (useAlarmUsage) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect, attrs)
            }
            true
        }.getOrDefault(false)
    }

    private fun primToAndroidId(prim: Prim): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return when (prim) {
            Prim.CLICK -> VibrationEffect.Composition.PRIMITIVE_CLICK
            Prim.TICK -> VibrationEffect.Composition.PRIMITIVE_TICK
            Prim.LOW_TICK -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibrationEffect.Composition.PRIMITIVE_LOW_TICK
            } else null
            Prim.THUD -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibrationEffect.Composition.PRIMITIVE_THUD
            } else null
            Prim.SPIN -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibrationEffect.Composition.PRIMITIVE_SPIN
            } else null
            Prim.QUICK_RISE -> VibrationEffect.Composition.PRIMITIVE_QUICK_RISE
            Prim.SLOW_RISE -> VibrationEffect.Composition.PRIMITIVE_SLOW_RISE
            Prim.QUICK_FALL -> VibrationEffect.Composition.PRIMITIVE_QUICK_FALL
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        val v = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        return v?.takeIf { it.hasVibrator() }
    }

    private fun resolveCapabilities(context: Context, vibrator: Vibrator): Capabilities {
        cached?.let { return it }

        val vibratorCount = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.vibratorIds?.size ?: 1
            }.getOrDefault(1).coerceAtLeast(1)
        } else {
            1
        }

        val amplitudeControl = vibrator.hasAmplitudeControl()

        var resonantHz: Float? = null
        var qFactor: Float? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            resonantHz = runCatching { vibrator.resonantFrequency }.getOrNull()
                ?.takeIf { !it.isNaN() && it > 0f }
            qFactor = runCatching { vibrator.qFactor }.getOrNull()
                ?.takeIf { !it.isNaN() && it > 0f }
        }

        var supportedEffectsCount = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val effectIds = intArrayOf(
                VibrationEffect.EFFECT_CLICK,
                VibrationEffect.EFFECT_DOUBLE_CLICK,
                VibrationEffect.EFFECT_HEAVY_CLICK,
                VibrationEffect.EFFECT_TICK
            )
            val res = runCatching { vibrator.areEffectsSupported(*effectIds) }.getOrNull()
            if (res != null) {
                supportedEffectsCount = res.count { it == Vibrator.VIBRATION_EFFECT_SUPPORT_YES }
            }
        }

        val supportedPrims = LinkedHashSet<Prim>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val pairs = Prim.entries.mapNotNull { p -> primToAndroidId(p)?.let { id -> p to id } }
            if (pairs.isNotEmpty()) {
                val flags = runCatching {
                    vibrator.arePrimitivesSupported(*pairs.map { it.second }.toIntArray())
                }.getOrNull()
                if (flags != null && flags.size == pairs.size) {
                    pairs.forEachIndexed { idx, (prim, _) ->
                        if (flags[idx]) supportedPrims.add(prim)
                    }
                }
            }
        }

        var envelopeSupported = false
        var envMaxSize = 0
        var envMinCpMs = 20L
        var envMaxCpMs = 1000L
        var envMaxDurationMs = 0L
        var freqRangeHz: Pair<Float, Float>? = null
        var maxAccelerationGs: Float? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            val supported = runCatching { vibrator.areEnvelopeEffectsSupported() }.getOrDefault(false)
            if (supported) {
                val info = runCatching { vibrator.envelopeEffectInfo }.getOrNull()
                if (info != null && info.maxSize >= 4 && info.maxDurationMillis >= 1000L) {
                    envelopeSupported = true
                    envMaxSize = info.maxSize
                    envMinCpMs = info.minControlPointDurationMillis.coerceAtLeast(10L)
                    envMaxCpMs = info.maxControlPointDurationMillis.coerceAtLeast(envMinCpMs)
                    envMaxDurationMs = info.maxDurationMillis
                }
            }
            runCatching { vibrator.frequencyProfile }.getOrNull()?.let { fp ->
                val minF = fp.minFrequencyHz
                val maxF = fp.maxFrequencyHz
                val maxG = fp.maxOutputAccelerationGs
                if (!minF.isNaN() && !maxF.isNaN() && maxF > minF && minF > 0f) {
                    freqRangeHz = minF to maxF
                }
                if (!maxG.isNaN() && maxG > 0f) {
                    maxAccelerationGs = maxG
                }
            }
        }

        val tier = when {
            envelopeSupported -> HapticTier.ENVELOPE
            amplitudeControl -> HapticTier.HD_WAVE
            else -> HapticTier.BASIC
        }

        return Capabilities(
            detectedTier = tier,
            vibratorCount = vibratorCount,
            envMaxSize = envMaxSize,
            envMinCpMs = envMinCpMs,
            envMaxCpMs = envMaxCpMs,
            envMaxDurationMs = envMaxDurationMs,
            amplitudeControl = amplitudeControl,
            envelopeSupported = envelopeSupported,
            supportedEffectsCount = supportedEffectsCount,
            supportedPrimitives = supportedPrims,
            resonantHz = resonantHz,
            qFactor = qFactor,
            freqRangeHz = freqRangeHz,
            maxAccelerationGs = maxAccelerationGs
        ).also { cached = it }
    }

    private fun effectiveTier(caps: Capabilities): HapticTier {
        if (caps.detectedTier == HapticTier.ENVELOPE && envelopeBlocked) {
            return if (caps.amplitudeControl) HapticTier.HD_WAVE else HapticTier.BASIC
        }
        return caps.detectedTier
    }
}
