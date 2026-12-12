package com.m3e.breath478.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3e.breath478.BuildConfig
import com.m3e.breath478.data.AppLanguage
import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathPhase
import com.m3e.breath478.data.HapticStyle
import com.m3e.breath478.data.PulseColorSeed
import com.m3e.breath478.data.ThemeMode
import com.m3e.breath478.haptics.MotorInfo
import com.m3e.breath478.haptics.TouchHaptics
import com.m3e.breath478.ui.components.PageHeader
import com.m3e.breath478.ui.components.SectionTitle
import com.m3e.breath478.ui.components.TonalIcon
import com.m3e.breath478.ui.components.pulseSegmentedShapes
import com.m3e.breath478.ui.theme.LocalStrings
import com.m3e.breath478.ui.theme.PulseCurveShapes
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    defaultCycles: Int,
    pace: BreathPace,
    prepareCountdown: Boolean,
    dimScreen: Boolean,
    screenOffContinue: Boolean,
    guideHaptics: Boolean,
    hapticStyle: HapticStyle,
    hapticIntensity: Float,
    holdHeartbeat: Boolean,
    bypassSilent: Boolean,
    previewingPhase: BreathPhase?,
    motorInfo: MotorInfo,
    themeMode: ThemeMode,
    isOled: Boolean,
    isOledActive: Boolean,
    colorSeed: PulseColorSeed,
    appLanguage: AppLanguage,
    uiHaptics: Boolean,
    recordCount: Int,
    onSelectDefaultCycles: (Int) -> Unit,
    onSelectPace: (BreathPace) -> Unit,
    onTogglePrepare: (Boolean) -> Unit,
    onToggleDimScreen: (Boolean) -> Unit,
    onToggleScreenOffContinue: (Boolean) -> Unit,
    onToggleGuideHaptics: (Boolean) -> Unit,
    onSelectHapticStyle: (HapticStyle) -> Unit,
    onChangeIntensity: (Float) -> Unit,
    onToggleHoldHeartbeat: (Boolean) -> Unit,
    onToggleBypassSilent: (Boolean) -> Unit,
    onPreviewPhase: (BreathPhase) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleOled: (Boolean) -> Unit,
    onSelectSeed: (PulseColorSeed) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleUiHaptics: (Boolean) -> Unit,
    onClearRecords: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val containerColor = cs.surfaceContainerHigh

    var showClearDialog by remember { mutableStateOf(false) }

    val headerShapes = remember { listOf(MaterialShapes.Puffy, MaterialShapes.Cookie7Sided) }
    val cycleOptions = remember { listOf(4, 6, 8, 10) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item(key = "header") {
            PageHeader(
                title = strings.tabSettings,
                crestShapes = headerShapes,
                crestIndex = if (guideHaptics) 0 else 1,
                crestIcon = Icons.Rounded.Settings
            )
        }

        // 1. 呼吸
        item(key = "breath_title") {
            SectionTitle(title = strings.sectionBreathing)
        }

        item(key = "breath_group") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = PulseCurveShapes.CardRound,
                    color = containerColor,
                    border = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.settingDefaultCycles,
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = cs.onSurface,
                                modifier = Modifier.width(68.dp)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                            ) {
                                cycleOptions.forEachIndexed { idx, c ->
                                    val selected = defaultCycles == c
                                    ToggleButton(
                                        checked = selected,
                                        onCheckedChange = {
                                            if (!selected) {
                                                TouchHaptics.lightTick(context)
                                                onSelectDefaultCycles(c)
                                            }
                                        },
                                        shapes = when (idx) {
                                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                            cycleOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("$c", maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.settingPace,
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = cs.onSurface,
                                modifier = Modifier.width(68.dp)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                            ) {
                                BreathPace.entries.forEachIndexed { idx, p ->
                                    val selected = pace == p
                                    ToggleButton(
                                        checked = selected,
                                        onCheckedChange = {
                                            if (!selected) {
                                                TouchHaptics.lightTick(context)
                                                onSelectPace(p)
                                            }
                                        },
                                        shapes = when (idx) {
                                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                            BreathPace.entries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(strings.paceLabel(p), maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    SegmentedListItem(
                        onClick = {
                            val next = !prepareCountdown
                            TouchHaptics.toggleSwitch(context, next)
                            onTogglePrepare(next)
                        },
                        shapes = pulseSegmentedShapes(0, 3),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.Timer, cs.primary)
                        },
                        trailingContent = {
                            Switch(
                                checked = prepareCountdown,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onTogglePrepare(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingPrepare, style = MaterialTheme.typography.titleSmallEmphasized)
                    }

                    SegmentedListItem(
                        onClick = {
                            val next = !dimScreen
                            TouchHaptics.toggleSwitch(context, next)
                            onToggleDimScreen(next)
                        },
                        shapes = pulseSegmentedShapes(1, 3),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.BrightnessLow, cs.secondary)
                        },
                        trailingContent = {
                            Switch(
                                checked = dimScreen,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onToggleDimScreen(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingDimScreen, style = MaterialTheme.typography.titleSmallEmphasized)
                    }

                    SegmentedListItem(
                        onClick = {
                            val next = !screenOffContinue
                            TouchHaptics.toggleSwitch(context, next)
                            onToggleScreenOffContinue(next)
                        },
                        shapes = pulseSegmentedShapes(2, 3),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.Bedtime, cs.tertiary)
                        },
                        supportingContent = {
                            Text(strings.settingScreenOffSub)
                        },
                        trailingContent = {
                            Switch(
                                checked = screenOffContinue,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onToggleScreenOffContinue(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingScreenOff, style = MaterialTheme.typography.titleSmallEmphasized)
                    }
                }
            }
        }

        // 2. 震动引导
        item(key = "haptics_title") {
            SectionTitle(title = strings.sectionHaptics)
        }

        item(key = "haptics_group") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    SegmentedListItem(
                        onClick = {
                            val next = !guideHaptics
                            TouchHaptics.toggleSwitch(context, next)
                            onToggleGuideHaptics(next)
                        },
                        shapes = pulseSegmentedShapes(0, 3),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.Vibration, cs.primary)
                        },
                        trailingContent = {
                            Switch(
                                checked = guideHaptics,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onToggleGuideHaptics(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingGuideHaptics, style = MaterialTheme.typography.titleSmallEmphasized)
                    }

                    SegmentedListItem(
                        onClick = {
                            val next = !holdHeartbeat
                            TouchHaptics.toggleSwitch(context, next)
                            onToggleHoldHeartbeat(next)
                        },
                        shapes = pulseSegmentedShapes(1, 3),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.FavoriteBorder, cs.tertiary)
                        },
                        supportingContent = {
                            Text(strings.settingHoldHeartbeatSub)
                        },
                        trailingContent = {
                            Switch(
                                checked = holdHeartbeat,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onToggleHoldHeartbeat(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingHoldHeartbeat, style = MaterialTheme.typography.titleSmallEmphasized)
                    }

                    SegmentedListItem(
                        onClick = {
                            val next = !bypassSilent
                            TouchHaptics.toggleSwitch(context, next)
                            onToggleBypassSilent(next)
                        },
                        shapes = pulseSegmentedShapes(2, 3),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.AutoMirrored.Rounded.VolumeOff, cs.secondary)
                        },
                        trailingContent = {
                            Switch(
                                checked = bypassSilent,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onToggleBypassSilent(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingBypassSilent, style = MaterialTheme.typography.titleSmallEmphasized)
                    }
                }

                // Style selector + Intensity slider + preview buttons card
                Surface(
                    shape = PulseCurveShapes.CardRound,
                    color = containerColor,
                    border = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.settingHapticStyle,
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = cs.onSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                        ) {
                            HapticStyle.entries.forEachIndexed { idx, st ->
                                val selected = hapticStyle == st
                                ToggleButton(
                                    checked = selected,
                                    onCheckedChange = {
                                        if (!selected) {
                                            TouchHaptics.navClick(context)
                                            onSelectHapticStyle(st)
                                        }
                                    },
                                    shapes = if (idx == 0) {
                                        ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    } else {
                                        ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = strings.hapticStyleLabel(st),
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.settingIntensity,
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = cs.onSurface
                                )
                            }
                            Text(
                                text = "${(hapticIntensity * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.primary
                            )
                        }

                        Slider(
                            value = hapticIntensity,
                            onValueChange = { onChangeIntensity(it) },
                            onValueChangeFinished = { TouchHaptics.lightTick(context) },
                            valueRange = 0.2f..1.0f,
                            steps = 7
                        )

                        Text(
                            text = strings.settingPreview,
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(BreathPhase.INHALE, BreathPhase.HOLD, BreathPhase.EXHALE).forEach { ph ->
                                val active = previewingPhase == ph
                                FilledTonalButton(
                                    onClick = { onPreviewPhase(ph) },
                                    shapes = ButtonDefaults.shapes(),
                                    colors = if (active) {
                                        ButtonDefaults.filledTonalButtonColors(
                                            containerColor = cs.primary,
                                            contentColor = cs.onPrimary
                                        )
                                    } else {
                                        ButtonDefaults.filledTonalButtonColors()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = strings.phaseLabel(ph),
                                        maxLines = 1,
                                        softWrap = false,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Motor info card
                MotorInfoCard(
                    motorInfo = motorInfo,
                    isOledActive = isOledActive
                )
            }
        }

        // 3. 外观
        item(key = "appearance_title") {
            SectionTitle(title = strings.sectionAppearance)
        }

        item(key = "theme_mode_selector") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                ThemeMode.entries.forEachIndexed { idx, mode ->
                    val selected = themeMode == mode
                    val modeIcon = when (mode) {
                        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                    }
                    ToggleButton(
                        checked = selected,
                        onCheckedChange = {
                            if (themeMode != mode) {
                                TouchHaptics.navClick(context)
                                onSelectThemeMode(mode)
                            }
                        },
                        shapes = if (idx == 0) {
                            ButtonGroupDefaults.connectedLeadingButtonShapes()
                        } else {
                            ButtonGroupDefaults.connectedTrailingButtonShapes()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(modeIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.themeModeLabel(mode),
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        item(key = "palette_swatches") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PulseColorSeed.entries.forEach { seed ->
                    val selected = colorSeed == seed
                    Surface(
                        shape = PulseCurveShapes.CardRound,
                        color = if (selected) cs.primaryContainer else containerColor,
                        border = when {
                            selected -> BorderStroke(1.5.dp, cs.primary)
                            isOledActive -> BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f))
                            else -> null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(PulseCurveShapes.CardRound)
                            .clickable {
                                TouchHaptics.lightTick(context)
                                onSelectSeed(seed)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (seed == PulseColorSeed.DYNAMIC) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(cs.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = cs.onSecondaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.size(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(seed.accentArgb))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(Color(seed.tertiaryArgb))
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = strings.colorSeedLabel(seed),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) cs.onPrimaryContainer else cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item(key = "appearance_toggles") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = PulseCurveShapes.CardRound,
                    color = containerColor,
                    border = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.settingLanguage,
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = cs.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                        ) {
                            val langs = listOf(
                                AppLanguage.SYSTEM to strings.langSystem,
                                AppLanguage.ZH to strings.langZh,
                                AppLanguage.EN to strings.langEn
                            )
                            langs.forEachIndexed { idx, (lang, label) ->
                                val selected = appLanguage == lang
                                ToggleButton(
                                    checked = selected,
                                    onCheckedChange = {
                                        if (!selected) {
                                            TouchHaptics.lightTick(context)
                                            onSelectLanguage(lang)
                                        }
                                    },
                                    shapes = when (idx) {
                                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                        langs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    SegmentedListItem(
                        onClick = {
                            val next = !isOled
                            TouchHaptics.toggleSwitch(context, next)
                            onToggleOled(next)
                        },
                        shapes = pulseSegmentedShapes(0, 2),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.Contrast, cs.primary)
                        },
                        trailingContent = {
                            Switch(
                                checked = isOled,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it)
                                    onToggleOled(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.amoledTitle, style = MaterialTheme.typography.titleSmallEmphasized)
                    }

                    SegmentedListItem(
                        onClick = {
                            val next = !uiHaptics
                            TouchHaptics.toggleSwitch(context, next, force = true)
                            onToggleUiHaptics(next)
                        },
                        shapes = pulseSegmentedShapes(1, 2),
                        colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                        leadingContent = {
                            TonalIcon(Icons.Rounded.TouchApp, cs.secondary)
                        },
                        trailingContent = {
                            Switch(
                                checked = uiHaptics,
                                onCheckedChange = {
                                    TouchHaptics.toggleSwitch(context, it, force = true)
                                    onToggleUiHaptics(it)
                                }
                            )
                        }
                    ) {
                        Text(strings.settingUiHaptics, style = MaterialTheme.typography.titleSmallEmphasized)
                    }
                }
            }
        }

        // 5. 数据
        item(key = "data_title") {
            SectionTitle(title = strings.sectionData)
        }

        item(key = "data_group") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                SegmentedListItem(
                    onClick = {
                        TouchHaptics.lightTick(context)
                        if (recordCount > 0) showClearDialog = true
                    },
                    shapes = pulseSegmentedShapes(0, 2),
                    colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                    leadingContent = {
                        TonalIcon(Icons.Rounded.DeleteSweep, cs.error)
                    },
                    trailingContent = {
                        Text(
                            text = "$recordCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onSurfaceVariant
                        )
                    }
                ) {
                    Text(strings.clearRecords, style = MaterialTheme.typography.titleSmallEmphasized)
                }

                SegmentedListItem(
                    onClick = {},
                    shapes = pulseSegmentedShapes(1, 2),
                    colors = ListItemDefaults.segmentedColors(containerColor = containerColor),
                    leadingContent = {
                        TonalIcon(Icons.Rounded.Info, cs.primary)
                    },
                    trailingContent = {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onSurfaceVariant
                        )
                    }
                ) {
                    Text(strings.appVersion, style = MaterialTheme.typography.titleSmallEmphasized)
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(strings.clearRecordsTitle) },
            text = { Text(strings.clearRecordsBody(recordCount)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        TouchHaptics.longPressConfirm(context)
                        onClearRecords()
                        showClearDialog = false
                    }
                ) {
                    Text(strings.btnConfirm, color = cs.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(strings.btnCancel)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun MotorInfoCard(
    motorInfo: MotorInfo,
    isOledActive: Boolean
) {
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme

    val capChips = buildList {
        if (motorInfo.amplitudeControl) add(strings.motorCapAmplitude)
        if (motorInfo.supportedEffectsCount > 0) add(strings.motorCapEffects(motorInfo.supportedEffectsCount))
        if (motorInfo.envelopeSupported) add(strings.motorCapEnvelope)
        if (motorInfo.vibratorCount > 0) add(strings.motorCapChannels(motorInfo.vibratorCount))
    }

    val metricPairs = buildList {
        motorInfo.resonantFrequencyHz?.let { add(strings.motorFreqLabel to "%.0f Hz".format(it)) }
        motorInfo.qFactor?.let { add(strings.motorQLabel to "%.2f".format(it)) }
        motorInfo.freqRangeHz?.let { (lo, hi) ->
            add(strings.motorRangeLabel to "%.0f–%.0f Hz".format(lo, hi))
        }
        motorInfo.maxAccelerationGs?.let { add(strings.motorAccelLabel to "%.2f G".format(it)) }
    }

    Surface(
        shape = PulseCurveShapes.CardRound,
        color = cs.surfaceContainerHigh,
        border = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.motorInfoTitle,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = cs.onSurface
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = CircleShape,
                    color = cs.primaryContainer
                ) {
                    Text(
                        text = strings.tierLabel(motorInfo.tier),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (capChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    capChips.forEach { label ->
                        Surface(
                            shape = CircleShape,
                            color = cs.surfaceContainerHighest
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            if (metricPairs.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    metricPairs.take(3).forEach { (label, valText) ->
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = valText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = strings.motorHalHiddenHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }

            if (motorInfo.supportedPrimitives.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.motorPrimitivesLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    Text(
                        text = motorInfo.supportedPrimitives.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }
}
