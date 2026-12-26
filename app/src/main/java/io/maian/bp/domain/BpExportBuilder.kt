package io.maian.bp.domain

import io.maian.bp.data.BpRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat(val label: String, val ext: String, val mime: String) {
    AI_MARKDOWN("AI 分析包", "md", "text/markdown"),
    CSV("CSV 表格", "csv", "text/csv"),
    JSON("JSON 数据", "json", "application/json"),
    PDF("PDF 复诊单", "pdf", "application/pdf")
}

object BpExportBuilder {
    private val fullFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

    fun filterByRange(records: List<BpRecord>, startMillis: Long, endMillis: Long): List<BpRecord> {
        return records
            .filter { it.measuredAtMillis in startMillis..endMillis }
            .sortedByDescending { it.measuredAtMillis }
    }

    fun buildCsv(records: List<BpRecord>, guideline: BpGuideline): String {
        val sb = StringBuilder()
        // UTF-8 BOM for Microsoft Excel compatibility
        sb.append('\uFEFF')
        sb.append("时间,收缩压(mmHg),舒张压(mmHg),脉压差(mmHg),心率(bpm),时段,手臂,分级,来源,备注\n")
        for (r in records.sortedByDescending { it.measuredAtMillis }) {
            val safeNote = r.note.replace("\"", "\"\"")
            val cls = guideline.classify(r.systolic, r.diastolic).label
            sb.append(
                "${fullFmt.format(Date(r.measuredAtMillis))},${r.systolic},${r.diastolic},${r.pulsePressure},${r.pulse},${r.period},${r.arm},$cls,${r.source},\"$safeNote\"\n"
            )
        }
        return sb.toString()
    }

    fun buildJson(
        records: List<BpRecord>,
        guideline: BpGuideline,
        startMillis: Long,
        endMillis: Long
    ): String {
        val sorted = records.sortedByDescending { it.measuredAtMillis }
        val stats = BpStatsCalculator.compute(sorted, guideline)
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"guideline\": \"${escapeJson(guideline.label)}\",\n")
        sb.append("  \"target\": \"<${guideline.targetSys}/${guideline.targetDia} mmHg\",\n")
        sb.append("  \"range\": \"${dateFmt.format(Date(startMillis))} ~ ${dateFmt.format(Date(endMillis))}\",\n")
        if (stats != null) {
            sb.append("  \"summary\": {\n")
            sb.append("    \"count\": ${stats.count}, \"avgSys\": ${stats.avgSys}, \"avgDia\": ${stats.avgDia},\n")
            sb.append("    \"avgPulse\": ${stats.avgPulse}, \"avgPulsePressure\": ${stats.avgPulsePressure},\n")
            sb.append("    \"controlRate\": ${stats.controlRate}, \"sdSys\": ${stats.sdSys},\n")
            sb.append("    \"morningAvg\": ${if (stats.morningAvgSys != null) "\"${stats.morningAvgSys}/${stats.morningAvgDia}\"" else "null"},\n")
            sb.append("    \"eveningAvg\": ${if (stats.eveningAvgSys != null) "\"${stats.eveningAvgSys}/${stats.eveningAvgDia}\"" else "null"}\n")
            sb.append("  },\n")
        }
        sb.append("  \"records\": [\n")
        sorted.forEachIndexed { i, r ->
            val comma = if (i < sorted.lastIndex) "," else ""
            sb.append(
                "    {\"time\":\"${fullFmt.format(Date(r.measuredAtMillis))}\",\"sys\":${r.systolic},\"dia\":${r.diastolic},\"pulse\":${r.pulse},\"period\":\"${escapeJson(r.period)}\",\"arm\":\"${escapeJson(r.arm)}\",\"level\":\"${guideline.classify(r.systolic, r.diastolic).label}\",\"note\":\"${escapeJson(r.note)}\"}$comma\n"
            )
        }
        sb.append("  ]\n}\n")
        return sb.toString()
    }

    fun buildAiMarkdown(
        records: List<BpRecord>,
        guideline: BpGuideline,
        startMillis: Long,
        endMillis: Long
    ): String {
        val sorted = records.sortedByDescending { it.measuredAtMillis }
        val stats = BpStatsCalculator.compute(sorted, guideline)
        val rangeStr = "${dateFmt.format(Date(startMillis))} 至 ${dateFmt.format(Date(endMillis))}"
        val sb = StringBuilder()
        sb.append("以下是我在 $rangeStr 的家庭血压自测数据，请结合《${guideline.label}》（目标 < ${guideline.targetSys}/${guideline.targetDia} mmHg）帮我做专业、通俗的趋势分析。\n\n")
        if (stats != null) {
            sb.append("## 统计摘要\n")
            sb.append("- 记录次数：${stats.count} 次\n")
            sb.append("- 总体均值：${stats.avgSys}/${stats.avgDia} mmHg（平均心率 ${stats.avgPulse} bpm）\n")
            sb.append("- 达标率：${stats.controlRate}%（${stats.controlledCount}/${stats.count}）\n")
            sb.append("- 收缩压范围：${stats.minSys}~${stats.maxSys} mmHg（波动标准差 ±${stats.sdSys}）\n")
            sb.append("- 舒张压范围：${stats.minDia}~${stats.maxDia} mmHg\n")
            sb.append("- 平均脉压差：${stats.avgPulsePressure} mmHg / 平均动脉压：${stats.avgMap} mmHg\n")
            val am = if (stats.morningAvgSys != null) "${stats.morningAvgSys}/${stats.morningAvgDia} mmHg" else "无"
            val pm = if (stats.eveningAvgSys != null) "${stats.eveningAvgSys}/${stats.eveningAvgDia} mmHg" else "无"
            sb.append("- 晨间均值：$am ｜ 晚间均值：$pm\n\n")
        }
        sb.append("## 明细记录\n")
        sb.append("| 时间 | 高压/低压 | 脉压 | 心率 | 时段 | 手臂 | 分级 | 备注 |\n")
        sb.append("| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |\n")
        for (r in sorted) {
            val note = r.note.ifBlank { "-" }.replace("|", "/")
            sb.append("| ${fullFmt.format(Date(r.measuredAtMillis))} | ${r.systolic}/${r.diastolic} | ${r.pulsePressure} | ${r.pulse} | ${r.period} | ${r.arm} | ${guideline.classify(r.systolic, r.diastolic).label} | $note |\n")
        }
        sb.append("\n## 请帮我重点分析\n")
        sb.append("1. 整体控制情况和趋势走向（平稳 / 改善 / 波动 / 偏高）\n")
        sb.append("2. 是否存在清晨血压偏高或脉压差偏大的现象\n")
        sb.append("3. 结合备注标签，有哪些生活方式或复诊时需要向医生提问的要点\n")
        sb.append("\n*（请附免责声明，仅作健康管理参考，不替代面诊。）*\n")
        return sb.toString()
    }

    private fun escapeJson(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")
}
