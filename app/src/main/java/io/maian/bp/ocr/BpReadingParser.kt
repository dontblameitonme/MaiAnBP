package io.maian.bp.ocr

object BpReadingParser {
    private val slashBpRegex = Regex("""\b(\d{2,3})\s*[/／]\s*(\d{2,3})\b""")
    private val timeRegex = Regex("""\b\d{1,2}\s*[:：]\s*\d{2}\b""")
    private val dateRegex = Regex("""\b20\d{2}[-/.年]\d{1,2}[-/.月]\d{1,2}日?\b""")
    private val intRegex = Regex("""\d{2,3}""")

    fun parse(lines: List<OcrLine>, engineLabel: String, usedApi: Boolean): BpOcrResult {
        val rawText = lines.joinToString("\n") { it.text }.trim()
        val avgConf = if (lines.isEmpty()) 0f else lines.map { it.confidence }.average().toFloat()

        var sys: Int? = null
        var dia: Int? = null
        var pulse: Int? = null

        // 1. Check for inline slash pattern e.g. "128/82"
        for (line in lines) {
            val cleaned = stripNoise(line.text)
            val m = slashBpRegex.find(cleaned)
            if (m != null) {
                val a = m.groupValues[1].toIntOrNull()
                val b = m.groupValues[2].toIntOrNull()
                if (a != null && b != null && isValidSys(a) && isValidDia(b) && a > b) {
                    sys = a
                    dia = b
                    val rest = cleaned.removeRange(m.range)
                    intRegex.findAll(rest).mapNotNull { it.value.toIntOrNull() }
                        .firstOrNull { isValidPulse(it) }?.let { pulse = it }
                    break
                }
            }
        }

        // 2. Check labeled keywords (SYS / DIA / PUL / 高压 / 低压 / 心率 / 脉搏)
        if (sys == null || dia == null || pulse == null) {
            lines.forEachIndexed { idx, line ->
                val upper = stripNoise(line.text).uppercase()
                val numsHere = intRegex.findAll(upper).mapNotNull { it.value.toIntOrNull() }.toList()
                val numsNext = lines.getOrNull(idx + 1)?.let {
                    intRegex.findAll(stripNoise(it.text)).mapNotNull { m -> m.value.toIntOrNull() }.toList()
                }.orEmpty()
                val candidate = numsHere.firstOrNull() ?: numsNext.firstOrNull()

                if (sys == null && (upper.contains("SYS") || upper.contains("高压") || upper.contains("收缩")) && candidate != null && isValidSys(candidate)) {
                    sys = candidate
                }
                if (dia == null && (upper.contains("DIA") || upper.contains("低压") || upper.contains("舒张")) && candidate != null && isValidDia(candidate)) {
                    dia = candidate
                }
                if (pulse == null && (upper.contains("PUL") || upper.contains("BPM") || upper.contains("HR") || upper.contains("心率") || upper.contains("脉搏") || upper.contains("/MIN")) && candidate != null && isValidPulse(candidate)) {
                    pulse = candidate
                }
            }
        }

        // 3. Fallback: ordered numeric candidates from top to bottom (classic 3-row LCD screen)
        if (sys == null || dia == null || pulse == null) {
            data class NumCand(val value: Int, val y: Float, val conf: Float)
            val cands = lines.flatMap { line ->
                val cleaned = stripNoise(line.text)
                // Ignore pure years or clock fragments already stripped
                intRegex.findAll(cleaned).mapNotNull { m ->
                    val v = m.value.toIntOrNull() ?: return@mapNotNull null
                    if (v in 2015..2040) return@mapNotNull null
                    if (v in 30..250) NumCand(v, (line.top + line.bottom) / 2f, line.confidence) else null
                }.toList()
            }.sortedBy { it.y }

            if (sys == null || dia == null) {
                // Prefer first pair where a > b, a in [80,230], b in [40,140]
                for (i in cands.indices) {
                    val a = cands[i].value
                    if (!isValidSys(a)) continue
                    val pairIdx = (i + 1 until cands.size).firstOrNull { j ->
                        val b = cands[j].value
                        isValidDia(b) && a > b + 12 && a - b <= 130
                    }
                    if (pairIdx != null) {
                        if (sys == null) sys = a
                        if (dia == null) dia = cands[pairIdx].value
                        if (pulse == null) {
                            pulse = cands.drop(pairIdx + 1).map { it.value }.firstOrNull { isValidPulse(it) }
                        }
                        break
                    }
                }
            } else if (pulse == null) {
                pulse = cands.map { it.value }.firstOrNull { isValidPulse(it) && it != sys && it != dia }
            }
        }

        // Sanity guard
        if (sys != null && dia != null && dia!! >= sys!!) {
            val swap = sys
            sys = dia
            dia = swap
        }
        val finalSys = sys?.takeIf { isValidSys(it) }
        val finalDia = dia?.takeIf { isValidDia(it) && (finalSys == null || it < finalSys) }
        val finalPulse = pulse?.takeIf { isValidPulse(it) }

        val completeness = listOf(finalSys, finalDia, finalPulse).count { it != null } / 3f
        val effectiveConf = (avgConf * 0.7f + completeness * 0.3f).coerceIn(0f, 1f)

        return BpOcrResult(
            systolic = finalSys,
            diastolic = finalDia,
            pulse = finalPulse,
            confidence = effectiveConf,
            engineLabel = engineLabel,
            usedApi = usedApi,
            rawText = rawText,
            lines = lines,
            warning = when {
                finalSys == null || finalDia == null -> "未完整识别高压/低压，建议重试或切换 AI 精识"
                finalPulse == null -> "未识别到心率，请核对补充"
                effectiveConf < 0.70f -> "识别置信度偏低，请仔细核对"
                else -> null
            }
        )
    }

    private fun stripNoise(text: String): String {
        return text
            .replace(dateRegex, " ")
            .replace(timeRegex, " ")
            .replace("O", "0")
            .replace("o", "0")
            .replace("l", "1")
            .replace("I", "1")
    }

    private fun isValidSys(v: Int): Boolean = v in 60..250
    private fun isValidDia(v: Int): Boolean = v in 30..160
    private fun isValidPulse(v: Int): Boolean = v in 30..220
}
