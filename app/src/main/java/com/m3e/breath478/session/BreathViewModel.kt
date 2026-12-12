package com.m3e.breath478.session

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.BreathPlan
import com.m3e.breath478.data.BreathPosition
import com.m3e.breath478.data.BreathStore
import kotlinx.coroutines.flow.StateFlow

enum class SessionStatus {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED
}

data class SessionSummary(
    val cyclesCompleted: Int,
    val cyclesTarget: Int,
    val durationMs: Long,
    val completed: Boolean
)

data class SessionUi(
    val status: SessionStatus = SessionStatus.IDLE,
    val plan: BreathPlan = BreathPlan(
        cycles = BreathStore.defaultCycles.value,
        pace = BreathStore.pace.value,
        prepareMs = if (BreathStore.prepareCountdown.value) 3000L else 0L
    ),
    val position: BreathPosition = BreathPosition(
        phase = BreathPhase.PREPARE,
        cycleIndex = 0,
        phaseElapsedMs = 0L,
        phaseDurationMs = 3000L,
        secondIndex = 0,
        phaseSeconds = 3
    ),
    val elapsedMs: Long = 0L,
    val lastSummary: SessionSummary? = null
)

class BreathViewModel(application: Application) : AndroidViewModel(application) {

    val ui: StateFlow<SessionUi> = BreathSessionController.ui

    fun start(cycles: Int, pace: BreathPace) {
        val ctx = getApplication<Application>()
        if (BreathStore.screenOffContinue.value) {
            runCatching { BreathSessionService.startSession(ctx, cycles, pace) }
                .onFailure { BreathSessionController.start(ctx, cycles, pace) }
        } else {
            BreathSessionController.start(ctx, cycles, pace)
        }
    }

    fun pause() {
        BreathSessionService.pauseSession(getApplication())
    }

    fun resume() {
        val ctx = getApplication<Application>()
        if (BreathStore.screenOffContinue.value) {
            BreathSessionService.resumeSession(ctx)
        } else {
            BreathSessionController.resume(ctx)
        }
    }

    fun stop() {
        BreathSessionService.stopSession(getApplication())
    }

    fun reset() {
        BreathSessionController.reset(getApplication())
    }
}
