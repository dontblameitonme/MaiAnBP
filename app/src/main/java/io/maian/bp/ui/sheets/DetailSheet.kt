package io.maian.bp.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpGuideline
import io.maian.bp.ui.components.StatusPill
import io.maian.bp.ui.components.formatRelativeDay
import io.maian.bp.ui.components.formatTimeOnly
import io.maian.bp.ui.theme.LocalMaiAnColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSheet(
    record: BpRecord,
    guideline: BpGuideline,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalMaiAnColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cls = guideline.classify(record.systolic, record.diastolic)
    val (bg, fg) = extra.badgeColors(cls.level)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extra.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(cls.label, bg, fg)
                Text(
                    "${formatRelativeDay(record.measuredAtMillis)} ${formatTimeOnly(record.measuredAtMillis)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = extra.textMuted
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(extra.subtle)
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${record.systolic} / ${record.diastolic}",
                    style = MaterialTheme.typography.headlineLarge
                )
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = extra.chartHr, modifier = Modifier.size(14.dp))
                        Text("${record.pulse}", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "脉压 ${record.pulsePressure} · ${record.period} · ${record.arm}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = extra.textMuted
                    )
                }
            }

            if (record.note.isNotBlank()) {
                Text(
                    record.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.subtle)
                        .padding(14.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.errorBg, contentColor = extra.errorFg),
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(9999.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("删除")
                }
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(9999.dp)
                ) { Text("编辑") }
            }
        }
    }
}
