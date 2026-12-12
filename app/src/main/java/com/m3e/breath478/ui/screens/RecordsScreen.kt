package com.m3e.breath478.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.m3e.breath478.data.BreathStats
import com.m3e.breath478.data.SessionRecord
import com.m3e.breath478.haptics.TouchHaptics
import com.m3e.breath478.ui.components.EmptyState
import com.m3e.breath478.ui.components.PageHeader
import com.m3e.breath478.ui.components.SectionTitle
import com.m3e.breath478.ui.components.TonalIcon
import com.m3e.breath478.ui.components.pulseSegmentedShapes
import com.m3e.breath478.ui.theme.LocalStrings
import com.m3e.breath478.ui.theme.PulseCurveShapes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecordsScreen(
    records: List<SessionRecord>,
    isOledActive: Boolean,
    onDeleteRecord: (SessionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val nowMillis = remember(records.size) { System.currentTimeMillis() }

    val totalSessions = remember(records) { BreathStats.totalSessions(records) }
    val totalMinutes = remember(records) { BreathStats.totalMinutes(records) }
    val streak = remember(records, nowMillis) { BreathStats.currentStreak(records, nowMillis) }
    val last7 = remember(records, nowMillis) { BreathStats.last7Days(records, nowMillis) }

    val dayLabels = remember(nowMillis) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -6)
        }
        val fmt = SimpleDateFormat("M/d", Locale.getDefault())
        List(7) {
            val label = fmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            label
        }
    }

    val grouped = remember(records) {
        records.groupBy { BreathStats.dateKey(it.startedAt) }
            .entries
            .sortedByDescending { it.key }
    }

    val todayKey = remember(nowMillis) { BreathStats.dateKey(nowMillis) }
    val yesterdayKey = remember(nowMillis) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        BreathStats.dateKey(cal.timeInMillis)
    }

    val headerShapes = remember { listOf(MaterialShapes.Cookie7Sided, MaterialShapes.Sunny) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            PageHeader(
                title = strings.tabRecords,
                crestShapes = headerShapes,
                crestIndex = if (records.isEmpty()) 0 else 1,
                crestIcon = Icons.Rounded.Insights
            )
        }

        item(key = "stats_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    value = "$totalSessions",
                    label = strings.statSessions,
                    isOledActive = isOledActive,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "$totalMinutes",
                    label = strings.statMinutes,
                    isOledActive = isOledActive,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "$streak",
                    label = strings.statStreak,
                    isOledActive = isOledActive,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "chart_7d") {
            Last7DaysChartCard(
                title = strings.chartLast7Days,
                counts = last7,
                labels = dayLabels,
                isOledActive = isOledActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        if (grouped.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    icon = Icons.Rounded.NightsStay,
                    title = strings.emptyRecordsTitle,
                    body = strings.emptyRecordsBody
                )
            }
        } else {
            grouped.forEach { (dayKey, dayRecords) ->
                item(key = "day_header_$dayKey") {
                    val label = when (dayKey) {
                        todayKey -> strings.todayLabel
                        yesterdayKey -> strings.yesterdayLabel
                        else -> dayKey
                    }
                    SectionTitle(title = label)
                }

                item(key = "day_group_$dayKey") {
                    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        dayRecords.forEachIndexed { idx, rec ->
                            key(rec.id) {
                                val rowShape = com.m3e.breath478.ui.components.pulseSegmentedShape(idx, dayRecords.size)
                                val dismissState = rememberSwipeToDismissBoxState()
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    enableDismissFromEndToStart = true,
                                    onDismiss = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            TouchHaptics.lightTick(context)
                                            onDeleteRecord(rec)
                                        }
                                    },
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(rowShape)
                                                .background(cs.errorContainer)
                                                .padding(end = 20.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = cs.onErrorContainer,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                ) {
                                    SegmentedListItem(
                                        onClick = {},
                                        shapes = pulseSegmentedShapes(idx, dayRecords.size),
                                        colors = ListItemDefaults.segmentedColors(
                                            containerColor = cs.surfaceContainerHigh
                                        ),
                                        leadingContent = {
                                            TonalIcon(
                                                icon = Icons.Rounded.Air,
                                                accentColor = if (rec.completed) cs.primary else cs.secondary
                                            )
                                        },
                                        supportingContent = {
                                            Text(
                                                text = "${timeFmt.format(Date(rec.startedAt))} · ${formatDurationMmSs(rec.durationMs)} · ${strings.paceLabel(rec.pace)}"
                                            )
                                        },
                                        trailingContent = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (rec.completed) cs.primaryContainer else cs.surfaceContainerHighest
                                                ) {
                                                    Text(
                                                        text = if (rec.completed) strings.recordCompleted else strings.recordPartial,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (rec.completed) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        TouchHaptics.lightTick(context)
                                                        onDeleteRecord(rec)
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = null,
                                                        tint = cs.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = strings.cycleUnit(rec.cyclesCompleted),
                                            style = MaterialTheme.typography.titleSmallEmphasized
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatTile(
    value: String,
    label: String,
    isOledActive: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = PulseCurveShapes.CardRound,
        color = cs.surfaceContainerHigh,
        border = if (isOledActive) {
            BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.4f))
        } else null,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                fontWeight = FontWeight.Bold,
                color = cs.primary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = cs.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Last7DaysChartCard(
    title: String,
    counts: List<Int>,
    labels: List<String>,
    isOledActive: Boolean,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val maxVal = (counts.maxOrNull() ?: 0).coerceAtLeast(4)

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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = cs.onSurface
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                val n = counts.size.coerceAtLeast(1)
                val slotW = size.width / n
                val barW = (slotW * 0.46f).coerceAtMost(28.dp.toPx())
                val radius = CornerRadius(barW / 2f, barW / 2f)
                val minBarH = 6.dp.toPx()

                for (i in 0 until n) {
                    val v = counts[i]
                    val cx = slotW * i + (slotW - barW) / 2f
                    // Track pill
                    drawRoundRect(
                        color = cs.onSurface.copy(alpha = 0.08f),
                        topLeft = Offset(cx, 0f),
                        size = Size(barW, size.height),
                        cornerRadius = radius
                    )
                    if (v > 0) {
                        val h = ((v.toFloat() / maxVal.toFloat()) * size.height)
                            .coerceIn(minBarH, size.height)
                        drawRoundRect(
                            color = cs.primary,
                            topLeft = Offset(cx, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = radius
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                labels.forEachIndexed { idx, lbl ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (counts[idx] > 0) "${counts[idx]}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
