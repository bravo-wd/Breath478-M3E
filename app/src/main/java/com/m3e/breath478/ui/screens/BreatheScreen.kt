package com.m3e.breath478.ui.screens

import android.graphics.Matrix
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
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
import com.m3e.breath478.ui.theme.isLight

private val NightCardDark = Color(0xFF0B0B10)
private val NightPrimaryFillOled = Color(0xFF050508)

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
    val isDark = !cs.isLight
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
        if (isDark) {
            NightPageHeader(
                title = strings.appTitle,
                crestShapes = headerShapes,
                crestIndex = crestIndex,
                crestIcon = Icons.Rounded.Air,
                dimmedForSession = isSessionActive,
                trailingAction = {
                    if (isSessionActive) {
                        val curCycle = (session.position.cycleIndex + 1).coerceIn(1, session.plan.cycles)
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.22f))
                        ) {
                            Text(
                                text = strings.cycleProgress(curCycle, session.plan.cycles),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface.copy(alpha = 0.50f),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            )
        } else {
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
        }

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
                    NightBreathButton(
                        text = if (session.status == SessionStatus.RUNNING) strings.btnPause else strings.btnResume,
                        icon = if (session.status == SessionStatus.RUNNING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        isOledActive = isOledActive,
                        secondary = false,
                        onClick = {
                            TouchHaptics.navClick(context)
                            if (session.status == SessionStatus.RUNNING) onPause() else onResume()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    NightBreathButton(
                        text = strings.btnStop,
                        icon = Icons.Rounded.Stop,
                        isOledActive = isOledActive,
                        secondary = true,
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
                val cardBg = when {
                    isDark && isOledActive -> Color.Black
                    isDark -> NightCardDark
                    else -> cs.surfaceContainerHigh
                }
                val cardBorder = when {
                    isDark -> BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.18f))
                    isOledActive -> BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f))
                    else -> null
                }
                Surface(
                    shape = PulseCurveShapes.CardRound,
                    color = cardBg,
                    border = cardBorder,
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
                                tint = if (isDark) cs.primary.copy(alpha = 0.62f) else cs.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = strings.summaryTitle,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = if (isDark) cs.onSurface.copy(alpha = 0.70f) else cs.onSurface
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
                                    color = if (isDark) cs.primary.copy(alpha = 0.64f) else cs.primary
                                )
                                Text(
                                    text = formatDurationMmSs(summary.durationMs),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = if (isDark) cs.onSurfaceVariant.copy(alpha = 0.56f) else cs.onSurfaceVariant
                                )
                            }
                        }

                        NightBreathButton(
                            text = strings.btnAgain,
                            icon = Icons.Rounded.Refresh,
                            isOledActive = isOledActive,
                            secondary = false,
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
private fun NightPageHeader(
    title: String,
    crestShapes: List<RoundedPolygon>,
    crestIndex: Int,
    crestIcon: ImageVector,
    dimmedForSession: Boolean,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val safeIndex = crestIndex.coerceIn(0, (crestShapes.size - 1).coerceAtLeast(0))
    var from by remember { mutableIntStateOf(safeIndex) }
    var to by remember { mutableIntStateOf(safeIndex) }
    val prog = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()

    LaunchedEffect(safeIndex) {
        if (safeIndex != to) {
            from = to
            to = safeIndex
            prog.snapTo(0f)
            prog.animateTo(1f, spec)
        }
    }

    val morph = remember(from, to, crestShapes) {
        Morph(crestShapes[from % crestShapes.size], crestShapes[to % crestShapes.size])
    }
    val strokeAlpha = if (dimmedForSession) 0.26f else 0.42f
    val textAlpha = if (dimmedForSession) 0.38f else 0.62f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 18.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        rotationZ = (to + prog.value - 1f) * 90f
                    }
            ) {
                val p = morph.toPath(prog.value)
                p.transform(Matrix().apply { setScale(size.width, size.height) })
                drawPath(
                    path = p.asComposePath(),
                    color = cs.primary.copy(alpha = strokeAlpha),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            Icon(
                imageVector = crestIcon,
                contentDescription = null,
                tint = cs.primary.copy(alpha = textAlpha),
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = cs.onSurface.copy(alpha = textAlpha),
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )

        trailingAction?.invoke()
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
    val isDark = !cs.isLight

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

    // In Dark mode keep every phase muted and glare-free (no harsh #C0C1FF or neon #D6FF94)
    val targetRingColor = if (isDark) {
        when (session.status) {
            SessionStatus.IDLE, SessionStatus.FINISHED -> cs.primary.copy(alpha = 0.46f)
            SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
                BreathPhase.INHALE -> cs.primary.copy(alpha = 0.46f)
                BreathPhase.HOLD -> cs.secondary.copy(alpha = 0.44f)
                BreathPhase.EXHALE -> cs.secondary.copy(alpha = 0.36f)
                BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.onSurface.copy(alpha = 0.30f)
            }
        }
    } else {
        when (session.status) {
            SessionStatus.IDLE, SessionStatus.FINISHED -> cs.primary
            SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
                BreathPhase.INHALE -> cs.primary
                BreathPhase.HOLD -> cs.tertiary
                BreathPhase.EXHALE -> cs.secondary
                BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.primary
            }
        }
    }

    val colorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val ringColor by animateColorAsState(targetRingColor, animationSpec = colorSpec, label = "orb_ring")
    val targetLightOrbColor = when (session.status) {
        SessionStatus.IDLE, SessionStatus.FINISHED -> cs.primaryContainer
        SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
            BreathPhase.INHALE -> cs.primaryContainer
            BreathPhase.HOLD -> cs.tertiaryContainer
            BreathPhase.EXHALE -> cs.secondaryContainer
            BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.surfaceContainerHigh
        }
    }
    val targetLightTextColor = when (session.status) {
        SessionStatus.IDLE, SessionStatus.FINISHED -> cs.onPrimaryContainer
        SessionStatus.RUNNING, SessionStatus.PAUSED -> when (phase) {
            BreathPhase.INHALE -> cs.onPrimaryContainer
            BreathPhase.HOLD -> cs.onTertiaryContainer
            BreathPhase.EXHALE -> cs.onSecondaryContainer
            BreathPhase.PREPARE, BreathPhase.REST, BreathPhase.DONE -> cs.onSurface
        }
    }
    val lightOrbColor by animateColorAsState(targetLightOrbColor, animationSpec = colorSpec, label = "orb_fill")
    val lightTextColor by animateColorAsState(targetLightTextColor, animationSpec = colorSpec, label = "orb_fg")
    val labelColor = if (isDark) cs.onSurface.copy(alpha = 0.56f) else lightTextColor
    val digitsColor = if (isDark) ringColor.copy(alpha = 0.64f) else lightTextColor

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
            trackColor = cs.onSurface.copy(alpha = if (isDark) 0.05f else 0.12f),
            wavelength = 60.dp,
            waveSpeed = 14.dp
        )

        if (isDark) {
            // Hollow morphing wireframe contour with faint inner echo ring (zero fill)
            Canvas(
                modifier = Modifier
                    .size(216.dp)
                    .graphicsLayer {
                        val s = scaleAnim.value
                        scaleX = s
                        scaleY = s
                    }
            ) {
                val p = morph.toPath(morphProg.value)
                p.transform(Matrix().apply { setScale(size.width, size.height) })
                val composePath = p.asComposePath()

                drawPath(
                    path = composePath,
                    color = ringColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                scale(scaleX = 0.82f, scaleY = 0.82f, pivot = center) {
                    drawPath(
                        path = composePath,
                        color = ringColor.copy(alpha = ringColor.alpha * 0.36f),
                        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(216.dp)
                    .graphicsLayer {
                        val s = scaleAnim.value
                        scaleX = s
                        scaleY = s
                    }
                    .background(lightOrbColor, MorphShape(morph, morphProg.value))
            )
        }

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
                color = labelColor
            )
            if (session.status == SessionStatus.RUNNING || session.status == SessionStatus.PAUSED) {
                Text(
                    text = "${session.position.countdownSeconds}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = if (isDark) FontWeight.Medium else FontWeight.Bold,
                    color = digitsColor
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
    val isDark = !cs.isLight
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
                targetValue = if (isDark) {
                    when {
                        isCurrent -> cs.primary.copy(alpha = 0.50f)
                        isDone -> cs.primary.copy(alpha = 0.26f)
                        else -> cs.onSurface.copy(alpha = 0.08f)
                    }
                } else {
                    when {
                        isCurrent -> cs.primary
                        isDone -> cs.primary.copy(alpha = 0.72f)
                        else -> cs.onSurface.copy(alpha = 0.16f)
                    }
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
private fun NightBreathButton(
    text: String,
    icon: ImageVector,
    isOledActive: Boolean,
    secondary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    if (cs.isLight) {
        CtaButton(
            text = text,
            icon = icon,
            tonal = secondary,
            onClick = onClick,
            modifier = modifier
        )
        return
    }

    val h = ButtonDefaults.MediumContainerHeight
    val containerColor = when {
        secondary -> Color.Transparent
        isOledActive -> NightPrimaryFillOled
        else -> cs.primary.copy(alpha = 0.07f)
    }
    val contentColor = if (secondary) {
        cs.onSurfaceVariant.copy(alpha = 0.60f)
    } else {
        cs.primary.copy(alpha = 0.74f)
    }
    val borderColor = if (secondary) {
        cs.outlineVariant.copy(alpha = 0.24f)
    } else {
        cs.primary.copy(alpha = 0.34f)
    }

    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapesFor(h),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(1.dp, borderColor),
        contentPadding = ButtonDefaults.contentPaddingFor(h),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = h)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.iconSizeFor(h))
        )
        Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(h)))
        Text(
            text = text,
            style = ButtonDefaults.textStyleFor(h),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
    val isDark = !cs.isLight
    val cycleOptions = remember { listOf(4, 6, 8, 10) }

    val cardBg = when {
        isDark && isOledActive -> Color.Black
        isDark -> NightCardDark
        else -> cs.surfaceContainerHigh
    }
    val cardBorder = when {
        isDark -> BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.18f))
        isOledActive -> BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f))
        else -> null
    }
    val labelColor = if (isDark) cs.onSurfaceVariant.copy(alpha = 0.54f) else cs.onSurfaceVariant
    val nightToggleColors = ToggleButtonDefaults.toggleButtonColors(
        containerColor = Color.Transparent,
        contentColor = cs.onSurfaceVariant.copy(alpha = 0.52f),
        checkedContainerColor = cs.primary.copy(alpha = 0.11f),
        checkedContentColor = cs.primary.copy(alpha = 0.76f)
    )

    Surface(
        shape = PulseCurveShapes.CardRound,
        color = cardBg,
        border = cardBorder,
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
                    color = labelColor,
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
                            colors = if (isDark) nightToggleColors else ToggleButtonDefaults.toggleButtonColors(),
                            border = if (isDark) {
                                BorderStroke(
                                    1.dp,
                                    if (checked) cs.primary.copy(alpha = 0.36f) else cs.outlineVariant.copy(alpha = 0.18f)
                                )
                            } else null,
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
                    color = labelColor,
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
                            colors = if (isDark) nightToggleColors else ToggleButtonDefaults.toggleButtonColors(),
                            border = if (isDark) {
                                BorderStroke(
                                    1.dp,
                                    if (checked) cs.primary.copy(alpha = 0.36f) else cs.outlineVariant.copy(alpha = 0.18f)
                                )
                            } else null,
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

            NightBreathButton(
                text = strings.btnStart,
                icon = Icons.Rounded.PlayArrow,
                isOledActive = isOledActive,
                secondary = false,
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
