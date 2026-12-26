package io.maian.bp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpGuideline
import io.maian.bp.domain.BpStatsCalculator
import io.maian.bp.ui.components.BpRecordRow
import io.maian.bp.ui.components.BpSparklineCanvas
import io.maian.bp.ui.components.DCard
import io.maian.bp.ui.components.StatusPill
import io.maian.bp.ui.components.formatRelativeDay
import io.maian.bp.ui.components.formatTimeOnly
import io.maian.bp.ui.theme.LocalMaiAnColors

@Composable
fun HomeScreen(
    records: List<BpRecord>,
    guideline: BpGuideline,
    onRecordClick: (BpRecord) -> Unit,
    onOpenEntry: () -> Unit,
    onOpenScan: () -> Unit,
    onLoadSample: () -> Unit,
    onGoTrends: () -> Unit,
    onGoHistory: () -> Unit
) {
    val extra = LocalMaiAnColors.current
    if (records.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("开始记录血压", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "手动键入或拍照识别电子血压计",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textMuted
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onOpenScan) { Text("拍照识别") }
                Button(onClick = onOpenEntry) { Text("记一次") }
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onLoadSample) {
                Text("先加载示例数据看看", color = extra.textMuted)
            }
        }
        return
    }

    val latest = records.first()
    val cls = guideline.classify(latest.systolic, latest.diastolic)
    val (badgeBg, badgeFg) = extra.badgeColors(cls.level)

    val cutoff7 = System.currentTimeMillis() - (7.5 * 86_400_000L).toLong()
    val recent7 = records.filter { it.measuredAtMillis >= cutoff7 }.ifEmpty { records.take(7) }
    val stats7 = BpStatsCalculator.compute(recent7, guideline)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Latest Reading Card (DESIGN.md Level 1)
        item {
            DCard(onClick = { onRecordClick(latest) }) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = cls.label, bg = badgeBg, fg = badgeFg)
                        Text(
                            text = "${formatRelativeDay(latest.measuredAtMillis)} ${formatTimeOnly(latest.measuredAtMillis)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = extra.textMuted
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${latest.systolic}",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = " / ",
                            style = MaterialTheme.typography.headlineLarge,
                            color = extra.textMuted.copy(alpha = 0.4f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "${latest.diastolic}",
                            style = MaterialTheme.typography.displayMedium,
                            color = extra.textMuted,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = extra.chartHr,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${latest.pulse}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = extra.textMuted
                            )
                        }
                        Text(
                            text = "脉压 ${latest.pulsePressure}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = extra.textMuted
                        )
                        Text(
                            text = latest.period,
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textMuted
                        )
                    }
                }
            }
        }

        // 2-Metric Row
        if (stats7 != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("7日均值", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${stats7.avgSys}/${stats7.avgDia}",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                    DCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("达标率", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${stats7.controlRate}%",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }

        // Sparkline Card
        item {
            DCard(onClick = onGoTrends) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("近 7 天", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = extra.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    BpSparklineCanvas(recordsAsc = records.take(7).reversed(), guideline = guideline)
                }
            }
        }

        // Grouped Recent 3
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("最近", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    TextButton(
                        onClick = onGoHistory,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text("全部", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(4.dp))
                DCard {
                    records.take(3).forEachIndexed { i, r ->
                        BpRecordRow(
                            record = r,
                            guideline = guideline,
                            showDivider = i > 0,
                            onClick = { onRecordClick(r) }
                        )
                    }
                }
            }
        }
    }
}
