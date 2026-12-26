package io.maian.bp.domain

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import io.maian.bp.data.BpRecord
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

object PdfReportGenerator {
    fun generate(
        context: Context,
        records: List<BpRecord>,
        guideline: BpGuideline,
        startMillis: Long,
        endMillis: Long
    ): File {
        val sortedDesc = records.sortedByDescending { it.measuredAtMillis }
        val sortedAsc = sortedDesc.reversed()
        val stats = BpStatsCalculator.compute(sortedDesc, guideline)
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val fullFmt = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)

        val doc = PdfDocument()
        val pageW = 595 // A4 pt
        val pageH = 842
        val margin = 40f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141A18"); textSize = 18f; isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4F5A56"); textSize = 11f
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141A18"); textSize = 10.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141A18"); textSize = 11f; isFakeBoldText = true
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DDE2DF"); strokeWidth = 1f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
        var c = page.canvas
        var y = 54f

        // Header
        c.drawText("脉安 BP · 家庭血压复诊报告", margin, y, titlePaint)
        y += 18f
        c.drawText(
            "${guideline.label}（目标 < ${guideline.targetSys}/${guideline.targetDia} mmHg）  ｜  ${dateFmt.format(Date(startMillis))} 至 ${dateFmt.format(Date(endMillis))}",
            margin, y, subPaint
        )
        y += 18f
        c.drawLine(margin, y, pageW - margin, y, linePaint)
        y += 22f

        // Summary box
        if (stats != null) {
            val boxPaint = Paint().apply { color = Color.parseColor("#F6F7F6") }
            c.drawRoundRect(margin, y - 14f, pageW - margin, y + 48f, 10f, 10f, boxPaint)
            c.drawText("记录数：${stats.count} 次", margin + 14f, y + 6f, boldPaint)
            c.drawText("均值：${stats.avgSys}/${stats.avgDia} mmHg", margin + 140f, y + 6f, boldPaint)
            c.drawText("达标率：${stats.controlRate}%", margin + 310f, y + 6f, boldPaint)
            c.drawText("心率：${stats.avgPulse} bpm", margin + 430f, y + 6f, boldPaint)
            val am = if (stats.morningAvgSys != null) "${stats.morningAvgSys}/${stats.morningAvgDia}" else "--"
            val pm = if (stats.eveningAvgSys != null) "${stats.eveningAvgSys}/${stats.eveningAvgDia}" else "--"
            c.drawText("晨间均值：$am   晚间均值：$pm   脉压差：${stats.avgPulsePressure}   收缩压波动：±${stats.sdSys}", margin + 14f, y + 32f, subPaint)
            y += 68f
        }

        // Vector Trend Chart
        if (sortedAsc.size >= 2) {
            val chartTop = y
            val chartH = 130f
            val chartLeft = margin + 28f
            val chartRight = pageW - margin - 10f
            val cw = chartRight - chartLeft
            val minV = max(40, sortedAsc.minOf { it.diastolic } - 10)
            val maxV = min(220, max(guideline.targetSys, sortedAsc.maxOf { it.systolic }) + 10)
            fun xOf(i: Int) = chartLeft + (i.toFloat() / (sortedAsc.size - 1)) * cw
            fun yOf(v: Int) = chartTop + (1f - (v - minV).toFloat() / max(1, maxV - minV)) * chartH

            val gridPaint = Paint().apply { color = Color.parseColor("#E3E8E6"); strokeWidth = 0.8f }
            c.drawLine(chartLeft, chartTop, chartRight, chartTop, gridPaint)
            c.drawLine(chartLeft, chartTop + chartH, chartRight, chartTop + chartH, gridPaint)
            c.drawText("$maxV", margin, chartTop + 8f, subPaint)
            c.drawText("$minV", margin, chartTop + chartH, subPaint)

            val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#DC5F14"); strokeWidth = 1f; style = Paint.Style.STROKE
            }
            c.drawLine(chartLeft, yOf(guideline.targetSys), chartRight, yOf(guideline.targetSys), targetPaint)

            val sysPath = Path()
            val diaPath = Path()
            sortedAsc.forEachIndexed { i, r ->
                val px = xOf(i); val sy = yOf(r.systolic); val dy = yOf(r.diastolic)
                if (i == 0) { sysPath.moveTo(px, sy); diaPath.moveTo(px, dy) }
                else { sysPath.lineTo(px, sy); diaPath.lineTo(px, dy) }
            }
            c.drawPath(sysPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00665C"); strokeWidth = 2f; style = Paint.Style.STROKE
            })
            c.drawPath(diaPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2E5E96"); strokeWidth = 1.8f; style = Paint.Style.STROKE
            })
            y += chartH + 28f
        }

        // Table Header
        fun drawHeader() {
            c.drawText("时间", margin, y, boldPaint)
            c.drawText("高压/低压", margin + 100f, y, boldPaint)
            c.drawText("心率", margin + 185f, y, boldPaint)
            c.drawText("时段", margin + 235f, y, boldPaint)
            c.drawText("分级", margin + 295f, y, boldPaint)
            c.drawText("备注", margin + 355f, y, boldPaint)
            y += 8f
            c.drawLine(margin, y, pageW - margin, y, linePaint)
            y += 16f
        }
        drawHeader()

        for (r in sortedDesc) {
            if (y > pageH - 54f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                c = page.canvas
                y = 48f
                drawHeader()
            }
            c.drawText(fullFmt.format(Date(r.measuredAtMillis)), margin, y, bodyPaint)
            c.drawText("${r.systolic}/${r.diastolic}", margin + 100f, y, bodyPaint)
            c.drawText("${r.pulse}", margin + 185f, y, bodyPaint)
            c.drawText(r.period, margin + 235f, y, bodyPaint)
            c.drawText(guideline.classify(r.systolic, r.diastolic).label, margin + 295f, y, bodyPaint)
            c.drawText(r.note.take(18), margin + 355f, y, subPaint)
            y += 19f
        }

        doc.finishPage(page)
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(outDir, "MaiAnBP_Report_${dateFmt.format(Date())}.pdf")
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
        return file
    }
}
