package io.maian.bp

import io.maian.bp.data.BpRecord
import io.maian.bp.domain.BpExportBuilder
import io.maian.bp.domain.BpGuideline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BpExportBuilderTest {
    private val sample = listOf(
        BpRecord(1, 120, 76, 66, 1_700_000_000_000L, "晨起", "左手", "静息"),
        BpRecord(2, 138, 86, 72, 1_700_100_000_000L, "晚间", "右手", "熬夜")
    )

    @Test
    fun filtersAndBuildsCsvAndMarkdown() {
        val filtered = BpExportBuilder.filterByRange(sample, 1_700_050_000_000L, 1_700_200_000_000L)
        assertEquals(1, filtered.size)
        assertEquals(138, filtered.first().systolic)

        val csv = BpExportBuilder.buildCsv(sample, BpGuideline.CN_HOME)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("138,86"))

        val md = BpExportBuilder.buildAiMarkdown(sample, BpGuideline.CN_HOME, 1_700_000_000_000L, 1_700_200_000_000L)
        assertTrue(md.contains("统计摘要"))
        assertTrue(md.contains("120/76"))
        assertTrue(md.contains("请帮我重点分析"))
    }
}
