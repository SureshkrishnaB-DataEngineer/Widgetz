package com.widgetz.feature.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiSafetyAndQuotaTest {
    @Test
    fun blocksUnsafePromptsAndAllowsSafeOnes() {
        assertTrue(PromptSafetyFilter.evaluate("calm aurora ocean glass") is PromptSafetyFilter.CheckResult.Allowed)
        assertTrue(PromptSafetyFilter.evaluate("explicit gore theme") is PromptSafetyFilter.CheckResult.Blocked)
    }

    @Test
    fun resetsQuotaOnNewDay() {
        assertEquals(2, AiQuotaPolicy.remainingToday(usedToday = 3, storedDate = "2026-12-23", todayIso = "2026-12-23", dailyLimit = 5))
        assertEquals(5, AiQuotaPolicy.remainingToday(usedToday = 5, storedDate = "2026-12-22", todayIso = "2026-12-23", dailyLimit = 5))
        assertEquals(0, AiQuotaPolicy.remainingToday(usedToday = 7, storedDate = "2026-12-23", todayIso = "2026-12-23", dailyLimit = 5))
    }
}
