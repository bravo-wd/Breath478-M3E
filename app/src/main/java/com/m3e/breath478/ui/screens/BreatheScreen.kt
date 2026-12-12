package com.m3e.breath478.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.haptics.TouchHaptics
import com.m3e.breath478.session.SessionStatus
import com.m3e.breath478.session.SessionUi
import com.m3e.breath478.ui.components.CtaButton
import com.m3e.breath478.ui.components.MorphShape
import com.m3e.breath478.ui.components.PageHeader
import com.m3e.breath478.ui.theme.LocalStrings
import com.m3e.breath478.ui.theme.PulseCurveShapes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BreatheScreen(
    session: SessionUi,
    selectedCycles: Int,
    selectedPace: BreathPace,
    isOledActive: Boolean,
    onSelectCycles: (Int) -> Unit,
    onSelectPace: (BreathPace) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val headerShapes = remember { listOf(MaterialShapes.Cookie9Sided, MaterialShapes.SoftBurst) }

    val isSessionActive = session.status == SessionStatus.RUNNING || session.status == SessionStatus.PAUSED
    val crestIndex = if (isSessionActive) 1 else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(bottom = if (isSessionActive) 24.dp else 76.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PageHeader(
            title = strings.appTitle,
            crestShapes = headerShapes,
            crestIndex = crestIndex,
            crestIcon = Icons.Rounded.Air,
            trailingAction = {
                if (isSessionActive) {
                    val curCycle = (session.position.cycleIndex + 1).coerceIn(1, session.plan.cycles)
                    Surface(
                        shape = CircleShape,
                        color = cs.surfaceContainerHigh
                    ) {
                        Text(
                            text = strings.cycleProgress(curCycle, session.plan.cycles),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        )

        Spacer(Modifier.weight(1f))

        BreathOrb(
            session = session,
            modifier = Modifier.size(264.dp)
        )

        Spacer(Modifier.height(22.dp))

        val totalDots = if (isSessionActive) session.plan.cycles else selectedCycles
        val activeDot = when (session.status) {
            SessionStatus.RUNNING, SessionStatus.PAUSED ->
                if (session.position.phase == BreathPhase.PREPARE) -1 else session.position.cycleIndex
            SessionStatus.FINISHED -> session.plan.cycles
            SessionStatus.IDLE -> -1
        }
        CycleDotsRow(
            total = totalDots,
            activeIndex = activeDot,
            allCompleted = session.status == SessionStatus.FINISHED
        )

        Spacer(Modifier.weight(1f))

        when (session.status) {
            SessionStatus.IDLE -> {
                IdleControlsCard(
                    selectedCycles = selectedCycles,
                    selectedPace = selectedPace,
                    isOledActive = isOledActive,
                    onSelectCycles = {
                        TouchHaptics.lightTick(context)
                        onSelectCycles(it)
                    },
                    onSelectPace = {
                        TouchHaptics.lightTick(context)
                        onSelectPace(it)
                    },
                    onStart = {
                        TouchHaptics.navClick(context)
                        onStart()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            SessionStatus.RUNNING, SessionStatus.PAUSED -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CtaButton(
                        text = if (session.status == SessionStatus.RUNNING) strings.btnPause else strings.btnResume,
                        icon = if (session.status == SessionStatus.RUNNING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        onClick = {
                            TouchHaptics.navClick(context)
                            if (session.status == SessionStatus.RUNNING) onPause() else onResume()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    CtaButton(
                        text = strings.btnStop,
                        icon = Icons.Rounded.Stop,
                        tonal = true,
                        onClick = {
                            TouchHaptics.longPressConfirm(context)
                            onStop()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SessionStatus.FINISHED -> {
                val summary = session.lastSummary
                Surface(
                    shape = PulseCurveShapes.CardRound,
                    color = cs.surfaceContainerHigh,
                    border = if (isOledActive) {
                        BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f))
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = strings.summaryTitle,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = cs.onSurface
                            )
                        }

                        if (summary != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.summaryCycles(summary.cyclesCompleted),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = cs.primary
                                )
                                Text(
                                    text = formatDurationMmSs(summary.durationMs),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }

                        CtaButton(
                            text = strings.btnAgain,
                            icon = Icons.Rounded.Refresh,
                            onClick = {
                                TouchHaptics.navClick(context)
                                onReset()
                                onStart()
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BreathOrb(
    session: SessionUi,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme

    val polygons = remember {
        listOf(
            MaterialShapes.Cookie9Sided,  // 0: IDLE / PREPARE / DONE
            MaterialShapes.SoftBurst,     // 1: INHALE
            MaterialShapes.Cookie12Sided, // 2: HOLD
            MaterialShapes.Circle         // 3: EXHALE
        )
    }

    val targetShapeIndex = when (session.status) {
        SessionStatus.IDLE, SessionStatus.FINISHED -> 0
        SessionStatus.RUNNING, SessionStatus.PAUSED -> when (session.position.phase) {
            BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> 0
            BreathPhase.INHALE -> 1
            BreathPhase.HOLD -> 2
            BreathPhase.EXHALE -> 3
        }
    }

    var fromIndex by remember { mutableIntStateOf(targetShapeIndex) }
    var toIndex by remember { mutableIntStateOf(targetShapeIndex) }
    val morphProg = remember { Animatable(1f) }
    val scaleAnim = remember { Animatable(0.62f) }
    val morphSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()

    LaunchedEffect(targetShapeIndex) {
        if (targetShapeIndex != toIndex) {
            fromIndex = toIndex
            toIndex = targetShapeIndex
            morphProg.snapTo(0f)
            morphProg.animateTo(1f, morphSpec)
        }
    }

    val phase = session.position.phase
    val cycleIndex = session.position.cycleIndex
    val remainingMs = session.position.phaseRemainingMs.toInt().coerceAtLeast(100)

    LaunchedEffect(session.status, phase, cycleIndex) {
        when (session.status) {
            SessionStatus.IDLE, SessionStatus.FINISHED -> {
                scaleAnim.animateTo(0.62f, tween(450, easing = FastOutSlowInEasing))
                scaleAnim.animateTo(
                    targetValue = 0.65f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
            }
            SessionStatus.PAUSED -> {
                scaleAnim.stop()
            }
            SessionStatus.RUNNING -> {
                when (phase) {
                    BreathPhase.PREPARE -> {
                        scaleAnim.animateTo(0.62f, tween(300, easing = FastOutSlowInEasing))
                    }
                    BreathPhase.INHALE -> {
                        scaleAnim.animateTo(
                            targetValue = 1.0f,
                            animationSpec = tween(durationMillis = remainingMs, easing = FastOutSlowInEasing)
                        )
                    }
                    BreathPhase.HOLD -> {
                        scaleAnim.animateTo(1.0f, tween(180, easing = LinearEasing))
                        scaleAnim.animateTo(
                            targetValue = 0.98f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(650, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            )
                        )
                    }
                    BreathPhase.EXHALE -> {
                        scaleAnim.animateTo(
                            targetValue = 0.55f,
                            animationSpec = tween(durationMillis = remainingMs, easing = FastOutSlowInEasing)
                        )
                    }
                    BreathPhase.REST -> {
                        scaleAnim.animateTo(0.56f, tween(350, easing = FastOutSlowInEasing))
                    }
                    BreathPhase.DONE -> {
                        scaleAnim.animateTo(0.62f, tween(450, easing = FastOutSlowInEasing))
                    }
                }
            }
        }
    }

    val targetOrbColor = when (session.status) {
        SessionStatus.IDLE, SessionStatus.FINISHED -> cs.primaryContainer
        SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
            BreathPhase.INHALE -> cs.primaryContainer
            BreathPhase.HOLD -> cs.tertiaryContainer
            BreathPhase.EXHALE -> cs.secondaryContainer
            BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.surfaceContainerHigh
        }
    }
    val targetTextColor = when (session.status) {
        SessionStatus.IDLE, SessionStatus.FINISHED -> cs.onPrimaryContainer
        SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
            BreathPhase.INHALE -> cs.onPrimaryContainer
            BreathPhase.HOLD -> cs.onTertiaryContainer
            BreathPhase.EXHALE -> cs.onSecondaryContainer
            BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.onSurface
        }
    }
    val targetRingColor = when (session.status) {
        SessionStatus.IDLE, SessionStatus.FINISHED -> cs.primary
        SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
            BreathPhase.INHALE -> cs.primary
            BreathPhase.HOLD -> cs.tertiary
            BreathPhase.EXHALE -> cs.secondary
            BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.primary
        }
    }

    val colorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val orbColor by animateColorAsState(targetOrbColor, animationSpec = colorSpec, label = "orb_bg")
    val textColor by animateColorAsState(targetTextColor, animationSpec = colorSpec, label = "orb_fg")
    val ringColor by animateColorAsState(targetRingColor, animationSpec = colorSpec, label = "orb_ring")

    val morph = remember(fromIndex, toIndex, polygons) {
        Morph(polygons[fromIndex % polygons.size], polygons[toIndex % polygons.size])
    }

    val progressProvider: () -> Float = {
        when (session.status) {
            SessionStatus.IDLE -> 0f
            SessionStatus.FINISHED -> 1f
            SessionStatus.RUNNING, SessionStatus.PAUSED -> session.position.phaseProgress
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularWavyProgressIndicator(
            progress = progressProvider,
            modifier = Modifier.fillMaxSize(),
            color = ringColor,
            trackColor = cs.onSurface.copy(alpha = 0.10f),
            wavelength = 60.dp,
            waveSpeed = 14.dp
        )

        Box(
            modifier = Modifier
                .size(216.dp)
                .graphicsLayer {
                    val s = scaleAnim.value
                    scaleX = s
                    scaleY = s
                }
                .background(orbColor, MorphShape(morph, morphProg.value))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val topLabel = when (session.status) {
                SessionStatus.IDLE -> strings.phaseReady
                SessionStatus.FINISHED -> strings.phaseDone
                SessionStatus.RUNNING, SessionStatus.PAUSED -> strings.phaseLabel(phase)
            }
            Text(
                text = topLabel,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = textColor
            )
            if (session.status == SessionStatus.RUNNING || session.status == SessionStatus.PAUSED) {
                Text(
                    text = "${session.position.countdownSeconds}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CycleDotsRow(
    total: Int,
    activeIndex: Int,
    allCompleted: Boolean
) {
    val cs = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total.coerceAtLeast(1)) { idx ->
            val isCurrent = !allCompleted && idx == activeIndex
            val isDone = allCompleted || (activeIndex >= 0 && idx < activeIndex)
            val width by animateDpAsState(
                targetValue = if (isCurrent) 24.dp else 8.dp,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "dot_w"
            )
            val color by animateColorAsState(
                targetValue = when {
                    isCurrent -> cs.primary
                    isDone -> cs.primary.copy(alpha = 0.72f)
                    else -> cs.onSurface.copy(alpha = 0.16f)
                },
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "dot_c"
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IdleControlsCard(
    selectedCycles: Int,
    selectedPace: BreathPace,
    isOledActive: Boolean,
    onSelectCycles: (Int) -> Unit,
    onSelectPace: (BreathPace) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val cycleOptions = remember { listOf(4, 6, 8, 10) }

    Surface(
        shape = PulseCurveShapes.CardRound,
        color = cs.surfaceContainerHigh,
        border = if (isOledActive) {
            BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f))
        } else null,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.labelCycles,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.width(42.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                ) {
                    cycleOptions.forEachIndexed { idx, count ->
                        val checked = selectedCycles == count
                        ToggleButton(
                            checked = checked,
                            onCheckedChange = { if (!checked) onSelectCycles(count) },
                            shapes = when (idx) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                cycleOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "$count",
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.labelPace,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.width(42.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                ) {
                    BreathPace.entries.forEachIndexed { idx, pace ->
                        val checked = selectedPace == pace
                        ToggleButton(
                            checked = checked,
                            onCheckedChange = { if (!checked) onSelectPace(pace) },
                            shapes = when (idx) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                BreathPace.entries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = strings.paceLabel(pace),
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            CtaButton(
                text = strings.btnStart,
                icon = Icons.Rounded.PlayArrow,
                onClick = onStart
            )
        }
    }
}

internal fun formatDurationMmSs(durationMs: Long): String {
    val totalSec = (durationMs.coerceAtLeast(0L) / 1000L).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}
