package com.widgetz.feature.ai

/**
 * FR-602: On-device content safety filter & daily usage quota helpers for AI features.
 * Mirrors server-side enforcement so abusive prompts are rejected early even offline.
 */
object PromptSafetyFilter {
    private val blockedTerms = setOf(
        "nsfw", "nude", "explicit", "gore", "blood", "violent", "hate", "selfharm", "weapon",
    )

    sealed interface CheckResult {
        data object Allowed : CheckResult
        data class Blocked(val reason: String) : CheckResult
    }

    fun evaluate(prompt: String): CheckResult {
        val normalized = prompt.lowercase()
        val hit = blockedTerms.firstOrNull { normalized.contains(it) }
        return if (hit != null) {
            CheckResult.Blocked("Prompt blocked by safety filter. Please try a clean style description.")
        } else {
            CheckResult.Allowed
        }
    }
}

object AiQuotaPolicy {
    fun remainingToday(
        usedToday: Int,
        storedDate: String,
        todayIso: String,
        dailyLimit: Int,
    ): Int {
        val effectiveUsed = if (storedDate == todayIso) usedToday else 0
        return (dailyLimit - effectiveUsed).coerceAtLeast(0)
    }
}
