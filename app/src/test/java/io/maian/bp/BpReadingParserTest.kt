package io.maian.bp

import io.maian.bp.ocr.BpReadingParser
import io.maian.bp.ocr.OcrLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BpReadingParserTest {
    @Test
    fun parsesVerticalLcdMonitor() {
        val lines = listOf(
            OcrLine("2026-12-26 07:30", 0.96f, 10f, 10f, 200f, 30f),
            OcrLine("SYS 128", 0.98f, 20f, 50f, 180f, 100f),
            OcrLine("DIA 82", 0.97f, 20f, 120f, 180f, 165f),
            OcrLine("PUL 71", 0.95f, 20f, 185f, 180f, 225f)
        )
        val res = BpReadingParser.parse(lines, "test", usedApi = false)
        assertEquals(128, res.systolic)
        assertEquals(82, res.diastolic)
        assertEquals(71, res.pulse)
        assertTrue(res.isComplete)
    }

    @Test
    fun parsesInlineSlashAndPulse() {
        val lines = listOf(
            OcrLine("134/86 mmHg 74 bpm", 0.94f, 0f, 0f, 200f, 40f)
        )
        val res = BpReadingParser.parse(lines, "test", usedApi = false)
        assertEquals(134, res.systolic)
        assertEquals(86, res.diastolic)
        assertEquals(74, res.pulse)
    }

    @Test
    fun parsesUnlabeledThreeNumbersTopToBottom() {
        val lines = listOf(
            OcrLine("146", 0.91f, 80f, 40f, 200f, 95f),
            OcrLine("92", 0.90f, 80f, 115f, 190f, 165f),
            OcrLine("78", 0.89f, 95f, 185f, 180f, 225f)
        )
        val res = BpReadingParser.parse(lines, "test", usedApi = false)
        assertEquals(146, res.systolic)
        assertEquals(92, res.diastolic)
        assertEquals(78, res.pulse)
    }
}
