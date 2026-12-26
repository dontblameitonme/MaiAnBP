package io.maian.bp

import io.maian.bp.domain.BpGuideline
import io.maian.bp.domain.BpLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BpGuidelineTest {
    @Test
    fun cnHomeClassifiesCorrectly() {
        assertEquals(BpLevel.NORMAL, BpGuideline.CN_HOME.classify(118, 76).level)
        assertEquals(BpLevel.ELEVATED, BpGuideline.CN_HOME.classify(128, 78).level)
        assertEquals(BpLevel.HIGH, BpGuideline.CN_HOME.classify(135, 80).level)
        assertEquals(BpLevel.CRITICAL, BpGuideline.CN_HOME.classify(162, 95).level)
        assertEquals(BpLevel.LOW, BpGuideline.CN_HOME.classify(86, 58).level)
        assertTrue(BpGuideline.CN_HOME.isControlled(134, 84))
        assertFalse(BpGuideline.CN_HOME.isControlled(135, 80))
    }

    @Test
    fun cnClinicAndAhaCutoffsMatchGuidelines() {
        assertEquals(BpLevel.ELEVATED, BpGuideline.CN_CLINIC.classify(136, 86).level)
        assertEquals(BpLevel.HIGH, BpGuideline.CN_CLINIC.classify(140, 86).level)
        assertEquals(BpLevel.HIGH, BpGuideline.AHA.classify(132, 78).level)
        assertEquals(BpLevel.CRITICAL, BpGuideline.AHA.classify(142, 90).level)
    }
}
