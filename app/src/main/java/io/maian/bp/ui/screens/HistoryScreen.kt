package io.maian.bp.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpGuideline
import io.maian.bp.domain.BpLevel
import io.maian.bp.ui.components.BpRecordRow
import io.maian.bp.ui.components.DCard
import io.maian.bp.ui.components.SegmentedPill
import io.maian.bp.ui.theme.LocalMaiAnColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter { ALL, NORMAL, ABNORMAL }

@Composable
fun HistoryScreen(
    records: List<BpRecord>,
    guideline: BpGuideline,
    onRecordClick: (BpRecord) -> Unit
) {
    val extra = LocalMaiAnColors.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    val filtered = remember(records, query, filter, guideline) {
        val q = query.trim().lowercase()
        records.filter { r ->
            val level = guideline.classify(r.systolic, r.diastolic).level
            when (filter) {
                HistoryFilter.NORMAL -> level == BpLevel.NORMAL
                HistoryFilter.ABNORMAL -> level != BpLevel.NORMAL
                HistoryFilter.ALL -> true
            } && (q.isEmpty() || "${r.systolic}/${r.diastolic} ${r.note} ${r.period} ${r.arm}".lowercase().contains(q))
        }
    }

    val monthFmt = remember { SimpleDateFormat("yyyy年M月", Locale.CHINA) }
    val grouped = remember(filtered) {
        filtered.groupBy { monthFmt.format(Date(it.measuredAtMillis)) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .background(extra.subtle)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = extra.textMuted,
                    modifier = Modifier.size(18.dp)
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("搜索", style = MaterialTheme.typography.bodyMedium, color = extra.textMuted)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            SegmentedPill(
                options = listOf(
                    HistoryFilter.ALL to "全部",
                    HistoryFilter.NORMAL to "正常",
                    HistoryFilter.ABNORMAL to "非正常"
                ),
                selected = filter,
                onSelect = { filter = it }
            )
        }

        if (grouped.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("无匹配记录", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                }
            }
        } else {
            grouped.forEach { (month, items) ->
                item(key = month) {
                    Column {
                        Text(
                            text = month,
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textMuted,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                        DCard {
                            items.forEachIndexed { idx, r ->
                                BpRecordRow(
                                    record = r,
                                    guideline = guideline,
                                    showDivider = idx > 0,
                                    onClick = { onRecordClick(r) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
