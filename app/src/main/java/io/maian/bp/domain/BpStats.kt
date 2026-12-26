package io.maian.bp.domain

import io.maian.bp.data.BpRecord
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class BpStats(
    val count: Int,
    val avgSys: Int,
    val avgDia: Int,
    val avgPulse: Int,
    val avgPulsePressure: Int,
    val avgMap: Int,
    val minSys: Int,
    val maxSys: Int,
    val minDia: Int,
    val maxDia: Int,
    val sdSys: Double,
    val controlledCount: Int,
    val controlRate: Int,
    val normalCount: Int,
    val elevatedCount: Int,
    val highCount: Int,
    val lowCount: Int,
    val morningAvgSys: Int?,
    val morningAvgDia: Int?,
    val eveningAvgSys: Int?,
    val eveningAvgDia: Int?
)

object BpStatsCalculator {
    fun compute(records: List<BpRecord>, guideline: BpGuideline): BpStats? {
        if (records.isEmpty()) return null
        val n = records.size
        val meanSys = records.sumOf { it.systolic }.toDouble() / n
        val meanDia = records.sumOf { it.diastolic }.toDouble() / n
        val meanPulse = records.sumOf { it.pulse }.toDouble() / n
        val avgSys = meanSys.roundToInt()
        val avgDia = meanDia.roundToInt()
        val sdSys = sqrt(records.sumOf { (it.systolic - meanSys).pow(2.0) } / n)
        val sdRounded = (sdSys * 10.0).roundToInt() / 10.0

        var normal = 0
        var elevated = 0
        var high = 0
        var low = 0
        var controlled = 0
        records.forEach { r ->
            if (guideline.isControlled(r.systolic, r.diastolic)) controlled++
            when (guideline.classify(r.systolic, r.diastolic).level) {
                BpLevel.NORMAL -> normal++
                BpLevel.ELEVATED -> elevated++
                BpLevel.HIGH, BpLevel.CRITICAL -> high++
                BpLevel.LOW -> low++
            }
        }

        val morning = records.filter { it.period == "晨起" }
        val evening = records.filter { it.period == "晚间" || it.period == "睡前" }

        return BpStats(
            count = n,
            avgSys = avgSys,
            avgDia = avgDia,
            avgPulse = meanPulse.roundToInt(),
            avgPulsePressure = records.sumOf { it.pulsePressure }.toDouble().div(n).roundToInt(),
            avgMap = (avgDia + (avgSys - avgDia) / 3.0).roundToInt(),
            minSys = records.minOf { it.systolic },
            maxSys = records.maxOf { it.systolic },
            minDia = records.minOf { it.diastolic },
            maxDia = records.maxOf { it.diastolic },
            sdSys = sdRounded,
            controlledCount = controlled,
            controlRate = ((controlled.toDouble() / n) * 100.0).roundToInt(),
            normalCount = normal,
            elevatedCount = elevated,
            highCount = high,
            lowCount = low,
            morningAvgSys = morning.takeIf { it.isNotEmpty() }?.map { it.systolic }?.average()?.roundToInt(),
            morningAvgDia = morning.takeIf { it.isNotEmpty() }?.map { it.diastolic }?.average()?.roundToInt(),
            eveningAvgSys = evening.takeIf { it.isNotEmpty() }?.map { it.systolic }?.average()?.roundToInt(),
            eveningAvgDia = evening.takeIf { it.isNotEmpty() }?.map { it.diastolic }?.average()?.roundToInt()
        )
    }
}
