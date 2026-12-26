package io.maian.bp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpGuideline
import io.maian.bp.domain.BpStatsCalculator
import io.maian.bp.ui.components.BpTrendCanvas
import io.maian.bp.ui.components.DCard
import io.maian.bp.ui.components.SegmentedPill
import io.maian.bp.ui.components.formatShortDate
import io.maian.bp.ui.components.formatTimeOnly
import io.maian.bp.ui.theme.LocalMaiAnColors

@Composable
fun TrendsScreen(
    records: List<BpRecord>,
    guideline: BpGuideline,
    showTarget: Boolean,
    showPulse: Boolean,
    onToggleTarget: () -> Unit,
    onTogglePulse: () -> Unit,
    onRecordClick: (BpRecord) -> Unit
) {
    val extra = LocalMaiAnColors.current
    var rangeDays by remember { mutableIntStateOf(30) }
    var selectedId by remember { mutableStateOf<Long?>(null) }

    val now = System.currentTimeMillis()
    val filteredAsc = remember(records, rangeDays) {
        records
            .filter { rangeDays == 0 || (now - it.measuredAtMillis) <= ((rangeDays + 0.5) * 86_400_000L).toLong() }
            .sortedBy { it.measuredAtMillis }
    }
    val stats = remember(filteredAsc, guideline) { BpStatsCalculator.compute(filteredAsc, guideline) }
    val active = filteredAsc.firstOrNull { it.id == selectedId } ?: filteredAsc.lastOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SegmentedPill(
                options = listOf(7 to "7天", 30 to "30天", 90 to "90天", 0 to "全部"),
                selected = rangeDays,
                onSelect = { rangeDays = it; selectedId = null }
            )
        }

        item {
            DCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (stats != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text("平均", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                                Text(
                                    text = "${stats.avgSys}/${stats.avgDia}",
                                    style = MaterialTheme.typography.headlineLarge
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ToggleChip(label = "参考线", active = showTarget, onClick = onToggleTarget)
                                ToggleChip(label = "心率", active = showPulse, onClick = onTogglePulse)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    BpTrendCanvas(
                        recordsAsc = filteredAsc,
                        guideline = guideline,
                        showTarget = showTarget,
                        showPulse = showPulse,
                        selectedId = active?.id,
                        onSelect = { selectedId = it }
                    )
                    if (active != null) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onRecordClick(active) }
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatShortDate(active.measuredAtMillis)} ${formatTimeOnly(active.measuredAtMillis)} · ${active.systolic}/${active.diastolic} · ♥ ${active.pulse}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = "详情",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (stats != null) {
            item {
                DCard {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("分布", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "达标 ${stats.controlRate}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = extra.textMuted
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(extra.subtle),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (stats.normalCount > 0) {
                                Box(Modifier.weight(stats.normalCount.toFloat()).height(12.dp).background(extra.normalFg))
                            }
                            if (stats.elevatedCount > 0) {
                                Box(Modifier.weight(stats.elevatedCount.toFloat()).height(12.dp).background(extra.elevatedFg))
                            }
                            if (stats.highCount > 0) {
                                Box(Modifier.weight(stats.highCount.toFloat()).height(12.dp).background(extra.highFg))
                            }
                            if (stats.lowCount > 0) {
                                Box(Modifier.weight(stats.lowCount.toFloat()).height(12.dp).background(extra.lowFg))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LegendDot("正常 ${stats.normalCount}", extra.normalFg)
                            LegendDot("高值 ${stats.elevatedCount}", extra.elevatedFg)
                            LegendDot("偏高 ${stats.highCount}", extra.highFg)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("晨间均值", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (stats.morningAvgSys != null) "${stats.morningAvgSys}/${stats.morningAvgDia}" else "--",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                    DCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("晚间均值", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (stats.eveningAvgSys != null) "${stats.eveningAvgSys}/${stats.eveningAvgDia}" else "--",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleChip(label: String, active: Boolean, onClick: () -> Unit) {
    val extra = LocalMaiAnColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(if (active) MaterialTheme.colorScheme.secondaryContainer else extra.subtle)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else extra.textMuted
        )
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    val extra = LocalMaiAnColors.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = extra.textMuted
        )
    }
}
