package io.maian.bp.domain

enum class BpLevel {
    LOW, NORMAL, ELEVATED, HIGH, CRITICAL
}

data class BpClassification(
    val level: BpLevel,
    val label: String
)

enum class BpGuideline(
    val id: String,
    val label: String,
    val targetSys: Int,
    val targetDia: Int
) {
    CN_HOME("cn_home", "中国2024 · 家庭自测", 135, 85) {
        override fun classify(sys: Int, dia: Int): BpClassification = when {
            sys < 90 || dia < 60 -> BpClassification(BpLevel.LOW, "偏低")
            sys >= 180 || dia >= 110 -> BpClassification(BpLevel.CRITICAL, "3级")
            sys >= 160 || dia >= 100 -> BpClassification(BpLevel.CRITICAL, "2级")
            sys >= 135 || dia >= 85 -> BpClassification(BpLevel.HIGH, "偏高")
            sys >= 120 || dia >= 80 -> BpClassification(BpLevel.ELEVATED, "高值")
            else -> BpClassification(BpLevel.NORMAL, "正常")
        }

        override fun isControlled(sys: Int, dia: Int): Boolean =
            sys in 90 until 135 && dia in 60 until 85
    },
    CN_CLINIC("cn_clinic", "中国2024 · 诊室", 140, 90) {
        override fun classify(sys: Int, dia: Int): BpClassification = when {
            sys < 90 || dia < 60 -> BpClassification(BpLevel.LOW, "偏低")
            sys >= 180 || dia >= 110 -> BpClassification(BpLevel.CRITICAL, "3级")
            sys >= 160 || dia >= 100 -> BpClassification(BpLevel.CRITICAL, "2级")
            sys >= 140 || dia >= 90 -> BpClassification(BpLevel.HIGH, "1级")
            sys >= 120 || dia >= 80 -> BpClassification(BpLevel.ELEVATED, "高值")
            else -> BpClassification(BpLevel.NORMAL, "正常")
        }

        override fun isControlled(sys: Int, dia: Int): Boolean =
            sys in 90 until 140 && dia in 60 until 90
    },
    AHA("aha", "AHA / ACC", 130, 80) {
        override fun classify(sys: Int, dia: Int): BpClassification = when {
            sys < 90 || dia < 60 -> BpClassification(BpLevel.LOW, "偏低")
            sys >= 180 || dia >= 120 -> BpClassification(BpLevel.CRITICAL, "危象")
            sys >= 140 || dia >= 90 -> BpClassification(BpLevel.CRITICAL, "2期")
            sys >= 130 || dia >= 80 -> BpClassification(BpLevel.HIGH, "1期")
            sys >= 120 && dia < 80 -> BpClassification(BpLevel.ELEVATED, "升高")
            else -> BpClassification(BpLevel.NORMAL, "正常")
        }

        override fun isControlled(sys: Int, dia: Int): Boolean =
            sys in 90 until 130 && dia in 60 until 80
    };

    abstract fun classify(sys: Int, dia: Int): BpClassification
    abstract fun isControlled(sys: Int, dia: Int): Boolean

    companion object {
        fun fromId(id: String): BpGuideline = entries.firstOrNull { it.id == id } ?: CN_HOME
    }
}
