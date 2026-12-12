package com.m3e.breath478.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.m3e.breath478.data.BreathStore

/**
 * UI tactile feedback helper using USAGE_TOUCH, gated by BreathStore.uiHaptics.
 */
object TouchHaptics {
    @Volatile
    private var capabilitiesResolved = false

    @Volatile
    private var supportsClickPrimitive = false

    @Volatile
    private var supportsTickPrimitive = false

    @Volatile
    private var supportsLowTickPrimitive = false

    fun navClick(context: Context) {
        if (!BreathStore.uiHaptics.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClickPrimitive -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.72f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            }
            else -> VibrationEffect.createOneShot(10L, 145)
        }
        triggerTouch(vibrator, effect)
    }

    fun toggleSwitch(context: Context, turnedOn: Boolean, force: Boolean = false) {
        if (!force && !BreathStore.uiHaptics.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = if (turnedOn) {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    supportsTickPrimitive && supportsClickPrimitive -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.42f, 0)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.86f, 14)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClickPrimitive -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                }
                else -> VibrationEffect.createOneShot(14L, 185)
            }
        } else {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTickPrimitive -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTickPrimitive -> {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.48f)
                        .compose()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                }
                else -> VibrationEffect.createOneShot(8L, 100)
            }
        }
        triggerTouch(vibrator, effect)
    }

    fun lightTick(context: Context) {
        if (!BreathStore.uiHaptics.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTickPrimitive -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.52f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            }
            else -> VibrationEffect.createOneShot(7L, 95)
        }
        triggerTouch(vibrator, effect)
    }

    fun longPressConfirm(context: Context) {
        if (!BreathStore.uiHaptics.value) return
        val vibrator = resolveVibrator(context) ?: return
        resolveCapabilities(vibrator)

        val effect = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClickPrimitive -> {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.90f)
                    .compose()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            }
            else -> VibrationEffect.createOneShot(18L, 210)
        }
        triggerTouch(vibrator, effect)
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        return vibrator?.takeIf { it.hasVibrator() }
    }

    private fun resolveCapabilities(vibrator: Vibrator) {
        if (capabilitiesResolved) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            supportsClickPrimitive = vibrator.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_CLICK
            )
            supportsTickPrimitive = vibrator.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_TICK
            )
            supportsLowTickPrimitive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                vibrator.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_LOW_TICK
                )
            } else {
                false
            }
        }
        capabilitiesResolved = true
    }

    private fun triggerTouch(vibrator: Vibrator, effect: VibrationEffect) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect)
            }
        }
    }
}
