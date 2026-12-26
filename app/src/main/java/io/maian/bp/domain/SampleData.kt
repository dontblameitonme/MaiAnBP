package io.maian.bp.domain

import io.maian.bp.data.BpRecord
import java.util.Calendar

object SampleData {
    fun build(): List<BpRecord> {
        fun ts(daysAgo: Int, hour: Int, minute: Int): Long {
            return Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        return listOf(
            BpRecord(systolic = 138, diastolic = 86, pulse = 74, measuredAtMillis = ts(40, 7, 25), period = "晨起"),
            BpRecord(systolic = 132, diastolic = 83, pulse = 70, measuredAtMillis = ts(36, 21, 10), period = "晚间"),
            BpRecord(systolic = 141, diastolic = 89, pulse = 76, measuredAtMillis = ts(32, 7, 35), period = "晨起", note = "熬夜"),
            BpRecord(systolic = 129, diastolic = 81, pulse = 68, measuredAtMillis = ts(28, 21, 20), period = "晚间"),
            BpRecord(systolic = 135, diastolic = 85, pulse = 73, measuredAtMillis = ts(24, 7, 40), period = "晨起", arm = "右手"),
            BpRecord(systolic = 126, diastolic = 79, pulse = 67, measuredAtMillis = ts(21, 21, 15), period = "晚间"),
            BpRecord(systolic = 131, diastolic = 82, pulse = 71, measuredAtMillis = ts(17, 7, 28), period = "晨起"),
            BpRecord(systolic = 124, diastolic = 78, pulse = 66, measuredAtMillis = ts(14, 21, 30), period = "晚间"),
            BpRecord(systolic = 129, diastolic = 81, pulse = 70, measuredAtMillis = ts(11, 7, 20), period = "晨起"),
            BpRecord(systolic = 122, diastolic = 77, pulse = 65, measuredAtMillis = ts(9, 21, 10), period = "晚间"),
            BpRecord(systolic = 126, diastolic = 80, pulse = 69, measuredAtMillis = ts(6, 7, 32), period = "晨起"),
            BpRecord(systolic = 120, diastolic = 76, pulse = 65, measuredAtMillis = ts(6, 21, 15), period = "晚间"),
            BpRecord(systolic = 124, diastolic = 79, pulse = 68, measuredAtMillis = ts(5, 7, 25), period = "晨起"),
            BpRecord(systolic = 119, diastolic = 75, pulse = 64, measuredAtMillis = ts(4, 21, 22), period = "晚间"),
            BpRecord(systolic = 125, diastolic = 79, pulse = 69, measuredAtMillis = ts(3, 7, 30), period = "晨起"),
            BpRecord(systolic = 137, diastolic = 87, pulse = 78, measuredAtMillis = ts(3, 15, 10), period = "日间", note = "咖啡"),
            BpRecord(systolic = 122, diastolic = 77, pulse = 67, measuredAtMillis = ts(2, 7, 20), period = "晨起"),
            BpRecord(systolic = 118, diastolic = 74, pulse = 63, measuredAtMillis = ts(2, 21, 18), period = "晚间"),
            BpRecord(systolic = 121, diastolic = 77, pulse = 66, measuredAtMillis = ts(1, 7, 28), period = "晨起"),
            BpRecord(systolic = 117, diastolic = 74, pulse = 64, measuredAtMillis = ts(1, 21, 10), period = "晚间"),
            BpRecord(systolic = 120, diastolic = 76, pulse = 67, measuredAtMillis = ts(0, 7, 18), period = "晨起")
        )
    }
}
