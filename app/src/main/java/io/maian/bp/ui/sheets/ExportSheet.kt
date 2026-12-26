package io.maian.bp.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpExportBuilder
import io.maian.bp.domain.BpGuideline
import io.maian.bp.domain.ExportFormat
import io.maian.bp.domain.PdfReportGenerator
import io.maian.bp.ui.components.SegmentedPill
import io.maian.bp.ui.theme.LocalMaiAnColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class RangePreset(val label: String, val days: Int?) {
    D7("7天", 7),
    D30("30天", 30),
    D90("90天", 90),
    ALL("全部", null),
    CUSTOM("自定义", -1)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    records: List<BpRecord>,
    guideline: BpGuideline,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val extra = LocalMaiAnColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA) }

    var preset by remember { mutableStateOf(RangePreset.D30) }
    var format by remember { mutableStateOf(ExportFormat.AI_MARKDOWN) }
    var showDatePicker by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    var customStart by remember { mutableStateOf(now - 30L * 86_400_000L) }
    var customEnd by remember { mutableStateOf(now) }

    val (startMillis, endMillis) = remember(preset, customStart, customEnd, records) {
        when (preset) {
            RangePreset.D7 -> (now - 7L * 86_400_000L) to now
            RangePreset.D30 -> (now - 30L * 86_400_000L) to now
            RangePreset.D90 -> (now - 90L * 86_400_000L) to now
            RangePreset.ALL -> (records.minOfOrNull { it.measuredAtMillis } ?: (now - 86_400_000L)) to now
            RangePreset.CUSTOM -> {
                val endDay = Calendar.getInstance().apply {
                    timeInMillis = customEnd
                    set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
                }.timeInMillis
                customStart to endDay
            }
        }
    }

    val filtered = remember(records, startMillis, endMillis) {
        BpExportBuilder.filterByRange(records, startMillis, endMillis)
    }

    fun buildTextContent(): String = when (format) {
        ExportFormat.AI_MARKDOWN -> BpExportBuilder.buildAiMarkdown(filtered, guideline, startMillis, endMillis)
        ExportFormat.CSV -> BpExportBuilder.buildCsv(filtered, guideline)
        ExportFormat.JSON -> BpExportBuilder.buildJson(filtered, guideline, startMillis, endMillis)
        ExportFormat.PDF -> ""
    }

    val saveDocLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(format.mime)
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    if (format == ExportFormat.PDF) {
                        val pdfFile = PdfReportGenerator.generate(context, filtered, guideline, startMillis, endMillis)
                        pdfFile.inputStream().use { it.copyTo(out) }
                    } else {
                        out.write(buildTextContent().toByteArray(Charsets.UTF_8))
                    }
                }
            }.onSuccess {
                onToast("已保存 ${format.label}")
                onDismiss()
            }.onFailure {
                onToast("保存失败：${it.message}")
            }
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("导出数据", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${filtered.size} 条记录",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = extra.textMuted
                )
            }

            // Range Preset Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RangePreset.entries.forEach { p ->
                    val act = preset == p
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(if (act) MaterialTheme.colorScheme.secondaryContainer else extra.subtle)
                            .clickable {
                                preset = p
                                if (p == RangePreset.CUSTOM) showDatePicker = true
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            p.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (act) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (act) MaterialTheme.colorScheme.onSecondaryContainer else extra.textMuted
                        )
                    }
                }
            }

            // Selected range readout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.subtle)
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "${dateFmt.format(Date(startMillis))}  至  ${dateFmt.format(Date(endMillis))}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Export Format
            SegmentedPill(
                options = listOf(
                    ExportFormat.AI_MARKDOWN to "AI包",
                    ExportFormat.CSV to "CSV",
                    ExportFormat.JSON to "JSON",
                    ExportFormat.PDF to "PDF"
                ),
                selected = format,
                onSelect = { format = it }
            )

            Text(
                text = when (format) {
                    ExportFormat.AI_MARKDOWN -> "含统计摘要、明细表与提问模板，适合直接粘贴给 Gemini / ChatGPT / Claude"
                    ExportFormat.CSV -> "UTF-8 (带 BOM) 表格，Excel 直接打开不乱码"
                    ExportFormat.JSON -> "结构化 JSON 数据，便于脚本或 AI 二次分析"
                    ExportFormat.PDF -> "生成带趋势折线图的 A4 就诊复诊报告"
                },
                style = MaterialTheme.typography.labelMedium,
                color = extra.textMuted
            )

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (format != ExportFormat.PDF) {
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("MaiAnBP", buildTextContent()))
                            onToast("已复制到剪贴板，可直接粘贴给 AI")
                            onDismiss()
                        },
                        enabled = filtered.isNotEmpty(),
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(9999.dp)
                    ) { Text("复制") }
                }

                OutlinedButton(
                    onClick = {
                        saveDocLauncher.launch("MaiAnBP_${dateFmt.format(Date(startMillis))}_${dateFmt.format(Date(endMillis))}.${format.ext}")
                    },
                    enabled = filtered.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(9999.dp)
                ) { Text("保存") }

                Button(
                    onClick = {
                        runCatching {
                            val file = if (format == ExportFormat.PDF) {
                                PdfReportGenerator.generate(context, filtered, guideline, startMillis, endMillis)
                            } else {
                                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                File(dir, "MaiAnBP_${dateFmt.format(Date())}.${format.ext}").also {
                                    it.writeText(buildTextContent(), Charsets.UTF_8)
                                }
                            }
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = format.mime
                                putExtra(Intent.EXTRA_STREAM, uri)
                                if (format == ExportFormat.AI_MARKDOWN) {
                                    putExtra(Intent.EXTRA_TEXT, buildTextContent())
                                }
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(send, "分享血压数据"))
                        }.onFailure { onToast("分享失败：${it.message}") }
                    },
                    enabled = filtered.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(9999.dp)
                ) { Text("分享") }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = customStart,
            initialSelectedEndDateMillis = customEnd
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val s = pickerState.selectedStartDateMillis
                    val e = pickerState.selectedEndDateMillis
                    if (s != null && e != null) {
                        customStart = s
                        customEnd = e
                        preset = RangePreset.CUSTOM
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DateRangePicker(state = pickerState, modifier = Modifier.height(420.dp))
        }
    }
}
