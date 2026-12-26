package io.maian.bp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.maian.bp.data.AppSettings
import io.maian.bp.data.AppThemePalette
import io.maian.bp.data.DarkModePref
import io.maian.bp.domain.BpGuideline
import io.maian.bp.ocr.OcrMode
import io.maian.bp.ui.components.DCard
import io.maian.bp.ui.components.SegmentedPill
import io.maian.bp.ui.theme.LocalMaiAnColors

@Composable
fun SettingsScreen(
    settings: AppSettings,
    recordCount: Int,
    onGuidelineChange: (BpGuideline) -> Unit,
    onPaletteChange: (AppThemePalette) -> Unit,
    onDarkModeChange: (DarkModePref) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onOcrModeChange: (OcrMode) -> Unit,
    onSaveApiConfig: (String, String, String) -> Unit,
    onToggleMorning: (Boolean) -> Unit,
    onToggleEvening: (Boolean) -> Unit,
    onOpenExport: () -> Unit,
    onLoadSample: () -> Unit,
    onClearAll: () -> Unit
) {
    val extra = LocalMaiAnColors.current
    var apiBase by remember(settings.apiBaseUrl) { mutableStateOf(settings.apiBaseUrl) }
    var apiModel by remember(settings.apiModel) { mutableStateOf(settings.apiModel) }
    var apiKey by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Guideline
        item {
            DCard {
                Text(
                    "分级标准",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textMuted,
                    modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 4.dp)
                )
                BpGuideline.entries.forEachIndexed { idx, g ->
                    if (idx > 0) HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                    val selected = settings.guideline == g
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onGuidelineChange(g) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(g.label, style = MaterialTheme.typography.bodyMedium)
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(
                                    width = 2.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hybrid OCR Engine
        item {
            DCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("拍照识别引擎", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                    SegmentedPill(
                        options = OcrMode.entries.map { it to it.label },
                        selected = settings.ocrMode,
                        onSelect = onOcrModeChange
                    )
                    Text(
                        text = when (settings.ocrMode) {
                            OcrMode.HYBRID -> "默认离线 PaddleOCR（PP-OCRv4 Mobile），低置信度时自动切换 API 兜底"
                            OcrMode.LOCAL -> "完全离线运行内置 PP-OCRv4 Mobile，照片不上传网络"
                            OcrMode.API -> "直接使用多模态大模型 API 识别照片"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.textMuted
                    )

                    if (settings.ocrMode != OcrMode.LOCAL) {
                        HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PresetChip("Gemini") {
                                apiBase = "https://generativelanguage.googleapis.com/v1beta/openai"
                                apiModel = "gemini-2.5-flash"
                            }
                            PresetChip("通义千问") {
                                apiBase = "https://dashscope.aliyuncs.com/compatible-mode/v1"
                                apiModel = "qwen-vl-plus"
                            }
                            PresetChip("OpenAI") {
                                apiBase = "https://api.openai.com/v1"
                                apiModel = "gpt-4o-mini"
                            }
                        }
                        OutlinedTextField(
                            value = apiBase,
                            onValueChange = { apiBase = it },
                            label = { Text("Base URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = apiModel,
                                onValueChange = { apiModel = it },
                                label = { Text("模型") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = apiKey,
                                onValueChange = { apiKey = it },
                                label = { Text("API Key") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = { onSaveApiConfig(apiBase, apiModel, apiKey) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(9999.dp)
                        ) { Text("保存 API 配置（Keystore 加密）") }
                    }
                }
            }
        }

        // Export & Data
        item {
            DCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenExport)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("按时间段导出数据", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "AI 分析包 (MD) / CSV / JSON / PDF · 共 $recordCount 条",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textMuted
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = extra.textMuted)
                }
                HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onLoadSample,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(9999.dp)
                    ) { Text("加载示例") }
                    OutlinedButton(
                        onClick = { confirmClear = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(9999.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.errorFg)
                    ) { Text("清空记录") }
                }
            }
        }

        // Appearance (8 Material 3 Monet Tonal Schemes)
        item {
            DCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("莫奈预设主题", style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                    val palettes = AppThemePalette.entries
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        palettes.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { pal ->
                                    val selected = settings.palette == pal && !settings.dynamicColor
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onPaletteChange(pal) }
                                            .padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else extra.outlineSubtle,
                                                    shape = CircleShape
                                                )
                                                .padding(3.dp)
                                                .clip(CircleShape)
                                                .background(Color(pal.containerPreviewHex)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(pal.seedColorHex)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = pal.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else extra.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("外观", style = MaterialTheme.typography.bodyMedium)
                    SegmentedPill(
                        options = DarkModePref.entries.map { it to it.label },
                        selected = settings.darkMode,
                        onSelect = onDarkModeChange
                    )
                }
                HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                SwitchRow("动态取色 (Android 12+)", settings.dynamicColor, onDynamicColorChange)
            }
        }

        // Reminders
        item {
            DCard {
                SwitchRow(
                    "晨起提醒 (${"%02d:%02d".format(settings.morningHour, settings.morningMinute)})",
                    settings.morningReminderEnabled,
                    onToggleMorning
                )
                HorizontalDivider(color = extra.outlineSubtle, thickness = 1.dp)
                SwitchRow(
                    "晚间提醒 (${"%02d:%02d".format(settings.eveningHour, settings.eveningMinute)})",
                    settings.eveningReminderEnabled,
                    onToggleEvening
                )
            }
        }

        item {
            Text(
                text = "脉安 BP v1.0.0 · 数据仅保存在本机 Room 数据库。分级结果仅供参考，不能替代医生诊断。",
                style = MaterialTheme.typography.labelMedium,
                color = extra.textMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("清空全部记录？") },
            text = { Text("此操作会删除本机所有血压记录，无法撤销。") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; onClearAll() }) {
                    Text("清空", color = extra.errorFg)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit) {
    val extra = LocalMaiAnColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(extra.subtle)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
