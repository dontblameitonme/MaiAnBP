package io.maian.bp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpGuideline
import io.maian.bp.ui.theme.LocalMaiAnColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * DESIGN.md Level-1 Card: clean pure surface with 1px subtle hairline border.
 */
@Composable
fun DCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val extra = LocalMaiAnColors.current
    val shape = RoundedCornerShape(24.dp)
    if (onClick != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = extra.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, extra.outlineSubtle),
            shadowElevation = 0.dp,
            onClick = onClick
        ) { Column(content = content) }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = extra.card,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, extra.outlineSubtle),
            shadowElevation = 0.dp
        ) { Column(content = content) }
    }
}

@Composable
fun StatusPill(
    label: String,
    bg: Color,
    fg: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun <T> SegmentedPill(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMaiAnColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9999.dp))
            .background(extra.subtle)
            .padding(4.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9999.dp))
                    .background(if (active) extra.card else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (active) MaterialTheme.colorScheme.onSurface else extra.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}

fun formatRelativeDay(millis: Long): String {
    val target = Calendar.getInstance().apply { timeInMillis = millis }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        target.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "今天"
        target.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            target.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "昨天"
        else -> SimpleDateFormat("M月d日", Locale.CHINA).format(Date(millis))
    }
}

fun formatTimeOnly(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(millis))

fun formatShortDate(millis: Long): String =
    SimpleDateFormat("M/d", Locale.CHINA).format(Date(millis))

@Composable
fun BpRecordRow(
    record: BpRecord,
    guideline: BpGuideline,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    val extra = LocalMaiAnColors.current
    val cls = guideline.classify(record.systolic, record.diastolic)
    val (_, fg) = extra.badgeColors(cls.level)

    if (showDivider) {
        HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${record.systolic}/${record.diastolic}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (record.source != BpRecord.SOURCE_MANUAL) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (record.source == BpRecord.SOURCE_OCR_API) "AI" else "OCR",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                val meta = buildString {
                    append(formatRelativeDay(record.measuredAtMillis))
                    append(" ")
                    append(formatTimeOnly(record.measuredAtMillis))
                    if (record.note.isNotBlank()) {
                        append(" · ")
                        append(record.note)
                    }
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = extra.chartHr,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "${record.pulse}",
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = extra.textMuted
            )
        }
    }
}

@Composable
fun BpSparklineCanvas(
    recordsAsc: List<BpRecord>,
    guideline: BpGuideline,
    modifier: Modifier = Modifier
) {
    val extra = LocalMaiAnColors.current
    if (recordsAsc.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(84.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("记录 2 次后显示趋势", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
        }
        return
    }
    val sbpColor = extra.chartSbp
    val dbpColor = extra.chartDbp
    val bandColor = sbpColor.copy(alpha = 0.11f)
    val warnColor = extra.elevatedFg.copy(alpha = 0.55f)
    val textColor = extra.textMuted.toArgb()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val pl = 8.dp.toPx()
        val pr = 8.dp.toPx()
        val pt = 10.dp.toPx()
        val pb = 22.dp.toPx()
        val iw = size.width - pl - pr
        val ih = size.height - pt - pb

        val minV = min(recordsAsc.minOf { it.diastolic }, guideline.targetDia) - 8
        val maxV = max(recordsAsc.maxOf { it.systolic }, guideline.targetSys) + 8
        val span = max(1, maxV - minV)

        fun xOf(i: Int) = pl + (i.toFloat() / (recordsAsc.size - 1)) * iw
        fun yOf(v: Int) = pt + (1f - (v - minV).toFloat() / span) * ih

        drawLine(
            color = warnColor,
            start = Offset(pl, yOf(guideline.targetSys)),
            end = Offset(size.width - pr, yOf(guideline.targetSys)),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
        )

        val sysPath = Path()
        val diaPath = Path()
        val bandPath = Path()
        recordsAsc.forEachIndexed { i, r ->
            val px = xOf(i); val sy = yOf(r.systolic); val dy = yOf(r.diastolic)
            if (i == 0) { sysPath.moveTo(px, sy); diaPath.moveTo(px, dy); bandPath.moveTo(px, sy) }
            else { sysPath.lineTo(px, sy); diaPath.lineTo(px, dy); bandPath.lineTo(px, sy) }
        }
        for (i in recordsAsc.indices.reversed()) {
            bandPath.lineTo(xOf(i), yOf(recordsAsc[i].diastolic))
        }
        bandPath.close()

        drawPath(bandPath, color = bandColor)
        drawPath(sysPath, color = sbpColor, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(diaPath, color = dbpColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        val lastIdx = recordsAsc.lastIndex
        drawCircle(sbpColor, 4.dp.toPx(), Offset(xOf(lastIdx), yOf(recordsAsc[lastIdx].systolic)))
        drawCircle(dbpColor, 3.5.dp.toPx(), Offset(xOf(lastIdx), yOf(recordsAsc[lastIdx].diastolic)))

        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 12.sp.toPx()
        }
        drawContext.canvas.nativeCanvas.drawText(formatShortDate(recordsAsc.first().measuredAtMillis), pl, size.height - 2f, p)
        p.textAlign = android.graphics.Paint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText(formatShortDate(recordsAsc.last().measuredAtMillis), size.width - pr, size.height - 2f, p)
    }
}

@Composable
fun BpTrendCanvas(
    recordsAsc: List<BpRecord>,
    guideline: BpGuideline,
    showTarget: Boolean,
    showPulse: Boolean,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalMaiAnColors.current
    if (recordsAsc.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无数据", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
        }
        return
    }
    val sbpColor = extra.chartSbp
    val dbpColor = extra.chartDbp
    val hrColor = extra.chartHr
    val cardColor = extra.card
    val gridColor = extra.outlineSubtle
    val warnColor = extra.highFg.copy(alpha = 0.72f)
    val bandColor = sbpColor.copy(alpha = 0.11f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = extra.textMuted.toArgb()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .pointerInput(recordsAsc) {
                detectTapGestures { offset ->
                    val pl = 34.dp.toPx()
                    val pr = 10.dp.toPx()
                    val iw = size.width - pl - pr
                    val nearest = recordsAsc.indices.minByOrNull { i ->
                        val cx = if (recordsAsc.size == 1) pl + iw / 2f else pl + (i.toFloat() / (recordsAsc.size - 1)) * iw
                        abs(cx - offset.x)
                    }
                    if (nearest != null) onSelect(recordsAsc[nearest].id)
                }
            }
    ) {
        val pl = 34.dp.toPx()
        val pr = 10.dp.toPx()
        val pt = 14.dp.toPx()
        val pb = 26.dp.toPx()
        val iw = size.width - pl - pr
        val ih = size.height - pt - pb

        val values = buildList {
            recordsAsc.forEach { add(it.systolic); add(it.diastolic); if (showPulse) add(it.pulse) }
            if (showTarget) { add(guideline.targetSys); add(guideline.targetDia) }
        }
        val minV = max(35, ((values.minOrNull() ?: 60) - 8) / 10 * 10)
        val maxV = min(230, ((values.maxOrNull() ?: 140) + 12) / 10 * 10)
        val span = max(10, maxV - minV)

        fun xOf(i: Int) = if (recordsAsc.size == 1) pl + iw / 2f else pl + (i.toFloat() / (recordsAsc.size - 1)) * iw
        fun yOf(v: Int) = pt + (1f - (v - minV).toFloat() / span) * ih

        val axisPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 12.sp.toPx()
            textAlign = android.graphics.Paint.Align.RIGHT
        }
        listOf(0f, 0.5f, 1f).forEach { frac ->
            val v = (minV + span * frac).toInt()
            val py = yOf(v)
            drawLine(gridColor, Offset(pl, py), Offset(size.width - pr, py), strokeWidth = 0.9.dp.toPx())
            drawContext.canvas.nativeCanvas.drawText("$v", pl - 6.dp.toPx(), py + 4.dp.toPx(), axisPaint)
        }

        if (showTarget) {
            drawLine(
                color = warnColor,
                start = Offset(pl, yOf(guideline.targetSys)),
                end = Offset(size.width - pr, yOf(guideline.targetSys)),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
            )
            drawLine(
                color = extra.elevatedFg.copy(alpha = 0.55f),
                start = Offset(pl, yOf(guideline.targetDia)),
                end = Offset(size.width - pr, yOf(guideline.targetDia)),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        }

        val activeIdx = (selectedId?.let { id -> recordsAsc.indexOfFirst { it.id == id } } ?: -1)
            .takeIf { it >= 0 } ?: recordsAsc.lastIndex
        drawLine(
            color = primaryColor.copy(alpha = 0.4f),
            start = Offset(xOf(activeIdx), pt),
            end = Offset(xOf(activeIdx), size.height - pb),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        if (recordsAsc.size >= 2) {
            val sysPath = Path()
            val diaPath = Path()
            val hrPath = Path()
            val bandPath = Path()
            recordsAsc.forEachIndexed { i, r ->
                val px = xOf(i)
                val sy = yOf(r.systolic)
                val dy = yOf(r.diastolic)
                val hy = yOf(r.pulse)
                if (i == 0) {
                    sysPath.moveTo(px, sy); diaPath.moveTo(px, dy); hrPath.moveTo(px, hy); bandPath.moveTo(px, sy)
                } else {
                    sysPath.lineTo(px, sy); diaPath.lineTo(px, dy); hrPath.lineTo(px, hy); bandPath.lineTo(px, sy)
                }
            }
            for (i in recordsAsc.indices.reversed()) {
                bandPath.lineTo(xOf(i), yOf(recordsAsc[i].diastolic))
            }
            bandPath.close()
            drawPath(bandPath, bandColor)
            if (showPulse) {
                drawPath(hrPath, hrColor.copy(alpha = 0.85f), style = Stroke(1.7.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
            }
            drawPath(sysPath, sbpColor, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(diaPath, dbpColor, style = Stroke(2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        recordsAsc.forEachIndexed { i, r ->
            val isAct = i == activeIdx
            val px = xOf(i)
            drawCircle(if (isAct) cardColor else sbpColor, if (isAct) 6.5.dp.toPx() else 2.6.dp.toPx(), Offset(px, yOf(r.systolic)))
            if (isAct) drawCircle(sbpColor, 4.5.dp.toPx(), Offset(px, yOf(r.systolic)))
            drawCircle(if (isAct) cardColor else dbpColor, if (isAct) 6.dp.toPx() else 2.3.dp.toPx(), Offset(px, yOf(r.diastolic)))
            if (isAct) drawCircle(dbpColor, 4.dp.toPx(), Offset(px, yOf(r.diastolic)))
            if (showPulse) drawCircle(hrColor, if (isAct) 3.8.dp.toPx() else 1.8.dp.toPx(), Offset(px, yOf(r.pulse)))
        }

        val xPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 12.sp.toPx()
        }
        drawContext.canvas.nativeCanvas.drawText(formatShortDate(recordsAsc.first().measuredAtMillis), pl, size.height - 4.dp.toPx(), xPaint)
        if (recordsAsc.size > 1) {
            xPaint.textAlign = android.graphics.Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(formatShortDate(recordsAsc.last().measuredAtMillis), size.width - pr, size.height - 4.dp.toPx(), xPaint)
        }
    }
}
