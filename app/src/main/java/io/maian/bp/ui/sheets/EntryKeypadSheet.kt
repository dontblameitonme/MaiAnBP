package io.maian.bp.ui.sheets

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpGuideline
import io.maian.bp.ui.components.StatusPill
import io.maian.bp.ui.theme.LocalMaiAnColors
import java.util.Calendar

private enum class ActiveField { SYS, DIA, PULSE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryKeypadSheet(
    guideline: BpGuideline,
    defaultArm: String,
    editingRecord: BpRecord? = null,
    prefillSys: Int? = null,
    prefillDia: Int? = null,
    prefillPulse: Int? = null,
    prefillSource: String = BpRecord.SOURCE_MANUAL,
    onDismiss: () -> Unit,
    onSwitchToScan: () -> Unit,
    onSave: (BpRecord) -> Unit
) {
    val extra = LocalMaiAnColors.current
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun hapticTap() {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }
    fun hapticTick() {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }
    fun hapticConfirm() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
        view.performHapticFeedback(code)
    }
    fun hapticReject() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
        view.performHapticFeedback(code)
    }

    val autoPeriod = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 0..10 -> "晨起"
            in 11..17 -> "日间"
            in 18..21 -> "晚间"
            else -> "睡前"
        }
    }

    var sys by remember { mutableStateOf((editingRecord?.systolic ?: prefillSys ?: 120).toString()) }
    var dia by remember { mutableStateOf((editingRecord?.diastolic ?: prefillDia ?: 78).toString()) }
    var pulse by remember { mutableStateOf((editingRecord?.pulse ?: prefillPulse ?: 68).toString()) }
    var period by remember { mutableStateOf(editingRecord?.period ?: autoPeriod) }
    var arm by remember { mutableStateOf(editingRecord?.arm ?: defaultArm) }
    var note by remember { mutableStateOf(editingRecord?.note ?: "") }
    var active by remember { mutableStateOf(ActiveField.SYS) }
    var replaceNext by remember { mutableStateOf(editingRecord == null && prefillSys == null) }
    var showMore by remember { mutableStateOf(false) }

    fun currentValue(): String = when (active) {
        ActiveField.SYS -> sys
        ActiveField.DIA -> dia
        ActiveField.PULSE -> pulse
    }

    fun setCurrentValue(v: String) {
        when (active) {
            ActiveField.SYS -> sys = v
            ActiveField.DIA -> dia = v
            ActiveField.PULSE -> pulse = v
        }
    }

    fun onDigit(d: String) {
        hapticTap()
        var cur = if (replaceNext) {
            replaceNext = false
            ""
        } else currentValue()
        if (cur.length >= 3) return
        cur = if (cur == "0") d else cur + d
        setCurrentValue(cur)

        // Smart auto-advance
        when (active) {
            ActiveField.SYS -> if (cur.length == 3) { active = ActiveField.DIA; replaceNext = true; hapticTick() }
            ActiveField.DIA -> if (cur.length == 3 || (cur.length == 2 && !cur.startsWith("1"))) {
                active = ActiveField.PULSE; replaceNext = true; hapticTick()
            }
            ActiveField.PULSE -> Unit
        }
    }

    fun onBackspace() {
        hapticTick()
        replaceNext = false
        val cur = currentValue()
        if (cur.isNotEmpty()) {
            setCurrentValue(cur.dropLast(1))
        } else {
            active = when (active) {
                ActiveField.PULSE -> ActiveField.DIA
                ActiveField.DIA -> ActiveField.SYS
                ActiveField.SYS -> ActiveField.SYS
            }
        }
    }

    val sInt = sys.toIntOrNull()
    val dInt = dia.toIntOrNull()
    val pInt = pulse.toIntOrNull()
    val isValid = sInt != null && dInt != null && pInt != null &&
        sInt in 60..250 && dInt in 30..160 && pInt in 30..220 && sInt > dInt

    fun save() {
        if (!isValid) {
            hapticReject()
            return
        }
        hapticConfirm()
        val record = (editingRecord ?: BpRecord(
            systolic = sInt!!,
            diastolic = dInt!!,
            pulse = pInt!!,
            measuredAtMillis = System.currentTimeMillis(),
            period = period,
            arm = arm,
            note = note.trim(),
            source = prefillSource
        )).copy(
            systolic = sInt!!,
            diastolic = dInt!!,
            pulse = pInt!!,
            period = period,
            arm = arm,
            note = note.trim()
        )
        onSave(record)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "取消",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted,
                    modifier = Modifier.clickable(onClick = onDismiss).padding(vertical = 4.dp)
                )
                Text(
                    text = when {
                        editingRecord != null -> "编辑"
                        prefillSource != BpRecord.SOURCE_MANUAL -> "核对识别结果"
                        else -> "记录血压"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable(onClick = onSwitchToScan),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.PhotoCamera,
                        contentDescription = "拍照识数",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 3 Giant Value Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple(ActiveField.SYS, "高压", sys),
                    Triple(ActiveField.DIA, "低压", dia),
                    Triple(ActiveField.PULSE, "心率", pulse)
                ).forEach { (field, label, value) ->
                    val isAct = active == field
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isAct) MaterialTheme.colorScheme.primaryContainer else extra.subtle)
                            .border(
                                width = 2.dp,
                                color = if (isAct) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { active = field; replaceNext = true; hapticTick() }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = extra.textMuted)
                        Text(
                            text = value.ifEmpty { "—" },
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (isAct) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Single Live Status Line + Quick Period + More
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    sInt != null && dInt != null && dInt >= sInt ->
                        StatusPill("低压须小于高压", extra.errorBg, extra.errorFg)
                    sInt != null && dInt != null && sInt >= 60 && dInt >= 30 -> {
                        val c = guideline.classify(sInt, dInt)
                        val (bg, fg) = extra.badgeColors(c.level)
                        StatusPill("${c.label} · 脉压 ${sInt - dInt}", bg, fg)
                    }
                    else -> StatusPill("请输入读数", extra.subtle, extra.textMuted)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniChip("晨起", period == "晨起") { period = "晨起" }
                    MiniChip("晚间", period == "晚间" || period == "睡前") { period = "晚间" }
                    MiniChip("更多", showMore) { showMore = !showMore }
                }
            }

            AnimatedVisibility(visible = showMore) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(extra.subtle)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("左手", "右手").forEach { a ->
                            MiniChip(a, arm == a) { arm = a }
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = { Text("备注") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Tactile Numeric Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { d ->
                            KeypadButton(
                                modifier = Modifier.weight(1f),
                                bg = extra.subtle,
                                onClick = { onDigit(d) }
                            ) {
                                Text(d, fontSize = 21.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeypadButton(
                        modifier = Modifier.weight(1f),
                        bg = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = { onBackspace() }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "退格",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    KeypadButton(
                        modifier = Modifier.weight(1f),
                        bg = extra.subtle,
                        onClick = { onDigit("0") }
                    ) {
                        Text("0", fontSize = 21.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    KeypadButton(
                        modifier = Modifier.weight(1f),
                        bg = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = {
                            when (active) {
                                ActiveField.SYS -> { active = ActiveField.DIA; replaceNext = true; hapticTick() }
                                ActiveField.DIA -> { active = ActiveField.PULSE; replaceNext = true; hapticTick() }
                                ActiveField.PULSE -> save()
                            }
                        }
                    ) {
                        Text(
                            if (active == ActiveField.PULSE) "完成" else "下一项",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Button(
                onClick = { save() },
                enabled = isValid,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(9999.dp)
            ) {
                Text("保存", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun KeypadButton(
    modifier: Modifier,
    bg: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun MiniChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val extra = LocalMaiAnColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9999.dp))
            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else extra.subtle)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else extra.textMuted
        )
    }
}
