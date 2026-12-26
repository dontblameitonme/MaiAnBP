package io.maian.bp.ocr

enum class OcrMode(val id: String, val label: String) {
    HYBRID("hybrid", "混合双轨"),
    LOCAL("local", "仅离线"),
    API("api", "仅 API");

    companion object {
        fun fromId(id: String): OcrMode = entries.firstOrNull { it.id == id } ?: HYBRID
    }
}

data class OcrLine(
    val text: String,
    val confidence: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

data class BpOcrResult(
    val systolic: Int?,
    val diastolic: Int?,
    val pulse: Int?,
    val confidence: Float,
    val engineLabel: String,
    val usedApi: Boolean,
    val rawText: String,
    val lines: List<OcrLine> = emptyList(),
    val warning: String? = null
) {
    val isComplete: Boolean get() = systolic != null && diastolic != null && pulse != null
    val hasBpPair: Boolean get() = systolic != null && diastolic != null
}
