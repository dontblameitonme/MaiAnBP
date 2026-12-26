package io.maian.bp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bp_records")
data class BpRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val measuredAtMillis: Long,
    val period: String,
    val arm: String = "左手",
    val note: String = "",
    val source: String = SOURCE_MANUAL
) {
    val pulsePressure: Int get() = systolic - diastolic
    val meanArterialPressure: Int get() = (diastolic + (systolic - diastolic) / 3.0).toInt()

    companion object {
        const val SOURCE_MANUAL = "manual"
        const val SOURCE_OCR_LOCAL = "ocr_local"
        const val SOURCE_OCR_API = "ocr_api"
    }
}
