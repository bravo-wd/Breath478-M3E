package com.m3e.breath478.session

import android.content.Context
import android.os.PowerManager
import android.os.SystemClock
import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.BreathPlan
import com.m3e.breath478.data.BreathPosition
import com.m3e.breath478.data.BreathStore
import com.m3e.breath478.data.SessionRecord
import com.m3e.breath478.haptics.BreathHaptics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Process-scoped session engine shared by the UI ViewModel and foreground service
 * so 4-7-8 timing and LRA haptic transitions stay rock-solid even when the screen turns off.
 */
object BreathSessionController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _ui = MutableStateFlow(SessionUi())
    val ui: StateFlow<SessionUi> = _ui.asStateFlow()

    private var tickerJob: Job? = null
    private var accumulatedMs: Long = 0L
    private var resumeAtRealtime: Long = 0L
    private var sessionStartedWallMs: Long = 0L
    private var lastCuePhaseKey: Pair<Int, BreathPhase>? = null
    private var wakeLock: PowerManager.WakeLock? = null

    @Volatile
    var onSessionNotificationUpdate: ((SessionUi) -> Unit)? = null

    fun start(context: Context, cycles: Int, pace: BreathPace) {
        val appCtx = context.applicationContext
        stopInternal(appCtx, savePartial = false)
        val prepMs = if (BreathStore.prepareCountdown.value) 3000L else 0L
        val plan = BreathPlan(cycles = cycles, pace = pace, prepareMs = prepMs)
        accumulatedMs = 0L
        sessionStartedWallMs = System.currentTimeMillis()
        lastCuePhaseKey = null

        val initialPos = plan.positionAt(0L)
        val initial = SessionUi(
            status = SessionStatus.RUNNING,
            plan = plan,
            position = initialPos,
            elapsedMs = 0L,
            lastSummary = null
        )
        _ui.value = initial
        acquireWakeLock(appCtx, plan.totalMs + 30_000L)
        launchLoop(appCtx, plan)
    }

    fun pause(context: Context) {
        val appCtx = context.applicationContext
        val current = _ui.value
        if (current.status != SessionStatus.RUNNING) return
        tickerJob?.cancel()
        tickerJob = null
        val now = SystemClock.elapsedRealtime()
        accumulatedMs = (accumulatedMs + (now - resumeAtRealtime)).coerceAtMost(current.plan.totalMs)
        BreathHaptics.cancel(appCtx)
        releaseWakeLock()
        val paused = current.copy(
            status = SessionStatus.PAUSED,
            elapsedMs = accumulatedMs,
            position = current.plan.positionAt(accumulatedMs)
        )
        _ui.value = paused
        onSessionNotificationUpdate?.invoke(paused)
    }

    fun resume(context: Context) {
        val appCtx = context.applicationContext
        val current = _ui.value
        if (current.status != SessionStatus.PAUSED) return
        lastCuePhaseKey = null
        val remaining = (current.plan.totalMs - accumulatedMs).coerceAtLeast(5_000L)
        acquireWakeLock(appCtx, remaining + 30_000L)
        val resumed = current.copy(status = SessionStatus.RUNNING)
        _ui.value = resumed
        onSessionNotificationUpdate?.invoke(resumed)
        launchLoop(appCtx, current.plan)
    }

    fun stop(context: Context) {
        stopInternal(context.applicationContext, savePartial = true)
    }

    fun reset(context: Context) {
        stopInternal(context.applicationContext, savePartial = false)
    }

    private fun stopInternal(appCtx: Context, savePartial: Boolean) {
        val current = _ui.value
        tickerJob?.cancel()
        tickerJob = null
        BreathHaptics.cancel(appCtx)
        releaseWakeLock()

        if (savePartial && (current.status == SessionStatus.RUNNING || current.status == SessionStatus.PAUSED)) {
            val elapsed = if (current.status == SessionStatus.RUNNING) {
                (accumulatedMs + (SystemClock.elapsedRealtime() - resumeAtRealtime)).coerceAtMost(current.plan.totalMs)
            } else {
                accumulatedMs
            }
            val activeMs = (elapsed - current.plan.prepareMs).coerceAtLeast(0L)
            val completedCycles = (activeMs / current.plan.slotMs).toInt()
                .let { base ->
                    // Also count final cycle if completed up to cycleMs without REST tail
                    val rem = activeMs - base * current.plan.slotMs
                    val extra = if (rem >= current.plan.cycleMs - 200L) 1 else 0
                    (base + extra).coerceAtMost(current.plan.cycles)
                }
            if (completedCycles >= 1) {
                val record = SessionRecord(
                    id = "${sessionStartedWallMs}_${completedCycles}",
                    startedAt = sessionStartedWallMs,
                    durationMs = activeMs,
                    cyclesCompleted = completedCycles,
                    cyclesTarget = current.plan.cycles,
                    pace = current.plan.pace,
                    completed = false
                )
                BreathStore.addRecord(record)
            }
        }

        val prepMs = if (BreathStore.prepareCountdown.value) 3000L else 0L
        val plan = BreathPlan(
            cycles = BreathStore.defaultCycles.value,
            pace = BreathStore.pace.value,
            prepareMs = prepMs
        )
        accumulatedMs = 0L
        lastCuePhaseKey = null
        val idle = SessionUi(
            status = SessionStatus.IDLE,
            plan = plan,
            position = plan.positionAt(0L),
            elapsedMs = 0L,
            lastSummary = null
        )
        _ui.value = idle
        onSessionNotificationUpdate?.invoke(idle)
    }

    private fun launchLoop(appCtx: Context, plan: BreathPlan) {
        tickerJob?.cancel()
        resumeAtRealtime = SystemClock.elapsedRealtime()
        val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager

        tickerJob = scope.launch {
            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                val elapsed = (accumulatedMs + (now - resumeAtRealtime)).coerceAtMost(plan.totalMs)
                val pos = plan.positionAt(elapsed)

                if (pos.phase == BreathPhase.DONE) {
                    if (BreathStore.guideHaptics.value) {
                        BreathHaptics.playCompletion(appCtx)
                    }
                    releaseWakeLock()
                    val activeDuration = (plan.totalMs - plan.prepareMs).coerceAtLeast(0L)
                    val record = SessionRecord(
                        id = "${sessionStartedWallMs}_${plan.cycles}",
                        startedAt = sessionStartedWallMs,
                        durationMs = activeDuration,
                        cyclesCompleted = plan.cycles,
                        cyclesTarget = plan.cycles,
                        pace = plan.pace,
                        completed = true
                    )
                    BreathStore.addRecord(record)
                    val finished = SessionUi(
                        status = SessionStatus.FINISHED,
                        plan = plan,
                        position = pos,
                        elapsedMs = plan.totalMs,
                        lastSummary = SessionSummary(
                            cyclesCompleted = plan.cycles,
                            cyclesTarget = plan.cycles,
                            durationMs = activeDuration,
                            completed = true
                        )
                    )
                    _ui.value = finished
                    onSessionNotificationUpdate?.invoke(finished)
                    return@launch
                }

                val updated = _ui.value.copy(
                    status = SessionStatus.RUNNING,
                    plan = plan,
                    position = pos,
                    elapsedMs = elapsed
                )
                _ui.value = updated

                // Fire full-phase haptic choreography cleanly once per (cycleIndex, phase) transition.
                val phaseKey = pos.cycleIndex to pos.phase
                if (phaseKey != lastCuePhaseKey) {
                    lastCuePhaseKey = phaseKey
                    if (BreathStore.guideHaptics.value) {
                        BreathHaptics.playPhase(appCtx, pos)
                    }
                    onSessionNotificationUpdate?.invoke(updated)
                }

                val screenInteractive = pm?.isInteractive ?: true
                val phaseRemaining = pos.phaseRemainingMs.coerceAtLeast(16L)
                val step = if (screenInteractive) {
                    minOf(phaseRemaining, 48L)
                } else {
                    // When screen is off, wake directly at the exact phase boundary to save battery.
                    phaseRemaining
                }
                delay(step)
            }
        }
    }

    private fun acquireWakeLock(appCtx: Context, timeoutMs: Long) {
        releaseWakeLock()
        val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        runCatching {
            val wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "breath478:session")
            wl.setReferenceCounted(false)
            wl.acquire(timeoutMs.coerceIn(10_000L, 1_800_000L))
            wakeLock = wl
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }
}
