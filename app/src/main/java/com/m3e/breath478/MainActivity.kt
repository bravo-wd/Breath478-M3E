package com.m3e.breath478

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.BreathStore
import com.m3e.breath478.haptics.BreathHaptics
import com.m3e.breath478.haptics.TouchHaptics
import com.m3e.breath478.session.BreathViewModel
import com.m3e.breath478.session.SessionStatus
import com.m3e.breath478.ui.components.MorphBlob
import com.m3e.breath478.ui.screens.BreatheScreen
import com.m3e.breath478.ui.screens.RecordsScreen
import com.m3e.breath478.ui.screens.SettingsScreen
import com.m3e.breath478.ui.theme.BreathTheme
import com.m3e.breath478.ui.theme.LocalStrings
import com.m3e.breath478.ui.theme.PulseCurveShapes
import com.m3e.breath478.ui.theme.isLight
import com.m3e.breath478.util.WindowPrefs
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class OrionToastState(
    val id: Int,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowPrefs.preferHighRefreshRate(this)
        BreathStore.init(this)

        setContent {
            val colorSeed by BreathStore.colorSeed.collectAsState()
            val themeMode by BreathStore.themeMode.collectAsState()
            val isOled by BreathStore.isOled.collectAsState()
            val appLanguage by BreathStore.appLanguage.collectAsState()

            BreathTheme(
                colorSeed = colorSeed,
                themeMode = themeMode,
                isOled = isOled,
                appLanguage = appLanguage
            ) {
                val view = LocalView.current
                val isLightTheme = MaterialTheme.colorScheme.isLight
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = isLightTheme
                    controller.isAppearanceLightNavigationBars = isLightTheme
                }

                BreathAppShell()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BreathAppShell(
    viewModel: BreathViewModel = viewModel()
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()

    val session by viewModel.ui.collectAsState()
    val defaultCycles by BreathStore.defaultCycles.collectAsState()
    val pace by BreathStore.pace.collectAsState()
    val prepareCountdown by BreathStore.prepareCountdown.collectAsState()
    val dimScreen by BreathStore.dimScreen.collectAsState()
    val screenOffContinue by BreathStore.screenOffContinue.collectAsState()
    val guideHaptics by BreathStore.guideHaptics.collectAsState()
    val hapticStyle by BreathStore.hapticStyle.collectAsState()
    val hapticIntensity by BreathStore.hapticIntensity.collectAsState()
    val holdHeartbeat by BreathStore.holdHeartbeat.collectAsState()
    val bypassSilent by BreathStore.bypassSilent.collectAsState()
    val themeMode by BreathStore.themeMode.collectAsState()
    val isOled by BreathStore.isOled.collectAsState()
    val isDarkTheme = !MaterialTheme.colorScheme.isLight
    val isOledActive = isOled && isDarkTheme
    val colorSeed by BreathStore.colorSeed.collectAsState()
    val appLanguage by BreathStore.appLanguage.collectAsState()
    val uiHaptics by BreathStore.uiHaptics.collectAsState()
    val records by BreathStore.records.collectAsState()

    val motorInfo = remember(context) { BreathHaptics.motorInfo(context) }

    var previewingPhase by remember { mutableStateOf<BreathPhase?>(null) }
    var previewJob by remember { mutableStateOf<Job?>(null) }

    var toastCounter by remember { mutableIntStateOf(0) }
    var activeToast by remember { mutableStateOf<OrionToastState?>(null) }

    fun showToast(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        toastCounter += 1
        activeToast = OrionToastState(
            id = toastCounter,
            message = message,
            actionLabel = actionLabel,
            onAction = onAction
        )
    }

    LaunchedEffect(activeToast?.id) {
        val current = activeToast ?: return@LaunchedEffect
        val duration = if (current.actionLabel != null) 2800L else 1400L
        delay(duration)
        if (activeToast?.id == current.id) {
            activeToast = null
        }
    }

    val isSessionActive = session.status == SessionStatus.RUNNING || session.status == SessionStatus.PAUSED

    val shouldDimScreen = isSessionActive && dimScreen && isDarkTheme

    // Keep screen awake while session is active; dim screen brightness only in Dark mode.
    DisposableEffect(isSessionActive, shouldDimScreen, activity, view) {
        view.keepScreenOn = isSessionActive
        activity?.let { WindowPrefs.setDim(it, shouldDimScreen) }
        onDispose {
            view.keepScreenOn = false
            activity?.let { WindowPrefs.setDim(it, false) }
        }
    }

    // Stop preview haptics on background; pause active session only when screenOffContinue is off.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                val hadPreview = previewJob != null
                previewJob?.cancel()
                previewJob = null
                previewingPhase = null
                if (!BreathStore.screenOffContinue.value) {
                    viewModel.pause()
                    BreathHaptics.cancel(context)
                } else if (hadPreview) {
                    BreathHaptics.cancel(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val activePage by remember { derivedStateOf { pagerState.currentPage } }
    val isNightSanctuary = activePage == 0 && !MaterialTheme.colorScheme.isLight
    val scaffoldContainerColor by animateColorAsState(
        targetValue = if (isNightSanctuary) {
            if (isOledActive) Color.Black else Color(0xFF08080C)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "scaffold_bg"
    )

    val hideProgress by animateFloatAsState(
        targetValue = if (isSessionActive) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dock_hide"
    )
    val toastBottomPadding by animateDpAsState(
        targetValue = if (isSessionActive) 16.dp else 66.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "toast_pad"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = scaffoldContainerColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                userScrollEnabled = !isSessionActive,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> BreatheScreen(
                        session = session,
                        selectedCycles = defaultCycles,
                        selectedPace = pace,
                        isOledActive = isOledActive,
                        onSelectCycles = { BreathStore.setDefaultCycles(it) },
                        onSelectPace = { BreathStore.setPace(it) },
                        onStart = {
                            previewJob?.cancel()
                            previewJob = null
                            previewingPhase = null
                            viewModel.start(defaultCycles, pace)
                        },
                        onPause = { viewModel.pause() },
                        onResume = { viewModel.resume() },
                        onStop = { viewModel.stop() },
                        onReset = { viewModel.reset() }
                    )

                    1 -> RecordsScreen(
                        records = records,
                        isOledActive = isOledActive,
                        onDeleteRecord = { rec ->
                            val removed = BreathStore.removeRecord(rec.id)
                            if (removed != null) {
                                showToast(strings.deleteRecordToast, strings.btnUndo) {
                                    BreathStore.restoreRecord(removed)
                                }
                            }
                        }
                    )

                    2 -> SettingsScreen(
                        defaultCycles = defaultCycles,
                        pace = pace,
                        prepareCountdown = prepareCountdown,
                        dimScreen = dimScreen,
                        screenOffContinue = screenOffContinue,
                        guideHaptics = guideHaptics,
                        hapticStyle = hapticStyle,
                        hapticIntensity = hapticIntensity,
                        holdHeartbeat = holdHeartbeat,
                        bypassSilent = bypassSilent,
                        previewingPhase = previewingPhase,
                        motorInfo = motorInfo,
                        themeMode = themeMode,
                        isOled = isOled,
                        isOledActive = isOledActive,
                        colorSeed = colorSeed,
                        appLanguage = appLanguage,
                        uiHaptics = uiHaptics,
                        recordCount = records.size,
                        onSelectDefaultCycles = { BreathStore.setDefaultCycles(it) },
                        onSelectPace = { BreathStore.setPace(it) },
                        onTogglePrepare = { BreathStore.setPrepareCountdown(it) },
                        onToggleDimScreen = { BreathStore.setDimScreen(it) },
                        onToggleScreenOffContinue = { BreathStore.setScreenOffContinue(it) },
                        onToggleGuideHaptics = { BreathStore.setGuideHaptics(it) },
                        onSelectHapticStyle = { BreathStore.setHapticStyle(it) },
                        onChangeIntensity = { BreathStore.setHapticIntensity(it) },
                        onToggleHoldHeartbeat = { BreathStore.setHoldHeartbeat(it) },
                        onToggleBypassSilent = { BreathStore.setBypassSilent(it) },
                        onPreviewPhase = { phase ->
                            if (previewingPhase == phase) {
                                previewJob?.cancel()
                                previewJob = null
                                previewingPhase = null
                                BreathHaptics.cancel(context)
                            } else {
                                previewJob?.cancel()
                                previewingPhase = phase
                                showToast(strings.previewPlaying(strings.phaseLabel(phase)))
                                previewJob = scope.launch {
                                    try {
                                        BreathHaptics.playPhasePreview(context, phase)
                                    } finally {
                                        if (previewingPhase == phase) {
                                            previewingPhase = null
                                        }
                                    }
                                }
                            }
                        },
                        onSelectThemeMode = { BreathStore.setThemeMode(it) },
                        onToggleOled = { BreathStore.setOledMode(it) },
                        onSelectSeed = { BreathStore.setColorSeed(it) },
                        onSelectLanguage = { BreathStore.setAppLanguage(it) },
                        onToggleUiHaptics = { BreathStore.setUiHaptics(it) },
                        onClearRecords = {
                            BreathStore.clearRecords()
                            showToast(strings.clearRecordsDone)
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = activeToast != null,
                enter = slideInVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it + 64 },
                exit = ExitTransition.None,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = toastBottomPadding)
            ) {
                activeToast?.let { toast ->
                    OrionMessageToast(
                        toast = toast,
                        isOledActive = isOledActive,
                        onDismiss = { activeToast = null }
                    )
                }
            }

            if (hideProgress < 0.99f) {
                OrionPillNavDock(
                    activePage = activePage,
                    pagePosition = {
                        (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 2f)
                    },
                    isOledActive = isOledActive,
                    isNightSanctuary = isNightSanctuary,
                    onSelectPage = { target ->
                        TouchHaptics.navClick(context)
                        scope.launch { pagerState.animateScrollToPage(target) }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 10.dp)
                        .graphicsLayer {
                            translationY = hideProgress * (size.height + 96.dp.toPx())
                            alpha = (1f - hideProgress * 1.35f).coerceIn(0f, 1f)
                        }
                )
            }
        }
    }
}

private data class OrionTabSpec(
    val index: Int,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionPillNavDock(
    activePage: Int,
    pagePosition: () -> Float,
    isOledActive: Boolean,
    isNightSanctuary: Boolean,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val tabs = remember(strings) {
        listOf(
            OrionTabSpec(0, strings.tabBreathe, Icons.Rounded.Air),
            OrionTabSpec(1, strings.tabRecords, Icons.Rounded.Insights),
            OrionTabSpec(2, strings.tabSettings, Icons.Rounded.Settings)
        )
    }
    val fxColor = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val dockColor by animateColorAsState(
        targetValue = when {
            isNightSanctuary && isOledActive -> Color.Black
            isNightSanctuary -> Color(0xFF0D0D12)
            isOledActive -> Color.Black
            else -> cs.surfaceContainerHigh
        },
        animationSpec = fxColor,
        label = "dock_bg"
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (isNightSanctuary) cs.primary.copy(alpha = 0.10f) else cs.secondaryContainer,
        animationSpec = fxColor,
        label = "dock_ind"
    )

    Surface(
        shape = CircleShape,
        color = dockColor,
        shadowElevation = if (isOledActive || isNightSanctuary) 0.dp else 6.dp,
        border = when {
            isNightSanctuary -> BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.20f))
            isOledActive -> BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f))
            else -> null
        },
        modifier = modifier.width(276.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .fillMaxWidth()
                .height(34.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(1f / tabs.size)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = pagePosition() * size.width }
                    .clip(CircleShape)
                    .background(indicatorColor)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = activePage == tab.index
                    val fg by animateColorAsState(
                        targetValue = when {
                            isNightSanctuary && selected -> cs.primary.copy(alpha = 0.72f)
                            isNightSanctuary -> cs.onSurfaceVariant.copy(alpha = 0.44f)
                            selected -> cs.onSecondaryContainer
                            else -> cs.onSurfaceVariant
                        },
                        animationSpec = fxColor,
                        label = "pill_fg"
                    )
                    val interaction = remember { MutableInteractionSource() }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .indication(interaction, ripple(bounded = true))
                            .selectable(
                                selected = selected,
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectPage(tab.index) }
                            )
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                    ) {
                        OrionNavIcon(
                            icon = tab.icon,
                            label = tab.label,
                            selected = selected,
                            tint = fg
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionNavIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tint: Color
) {
    val pop = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.75f)
            pop.animateTo(1f, spec)
        }
    }

    Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier
            .size(18.dp)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionMessageToast(
    toast: OrionToastState,
    isOledActive: Boolean,
    onDismiss: () -> Unit
) {
    val shapes = remember { listOf(MaterialShapes.Sunny, MaterialShapes.Cookie6Sided) }

    Surface(
        shape = PulseCurveShapes.CardRound,
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            1.dp,
            if (isOledActive) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MorphBlob(
                shapes = shapes,
                index = toast.id % shapes.size,
                size = 34.dp,
                color = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }

            Text(
                text = toast.message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            toast.actionLabel?.let { label ->
                val context = LocalContext.current
                FilledTonalButton(
                    onClick = {
                        TouchHaptics.lightTick(context)
                        toast.onAction?.invoke()
                        onDismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
