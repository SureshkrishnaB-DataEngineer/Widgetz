package com.widgetz.feature.launcher

import kotlin.math.abs

/** Pure transform values for launcher HorizontalPager page transitions (FR-503). */
data class PageTransitionValues(
    val scale: Float = 1f,
    val alpha: Float = 1f,
    val translationXFactor: Float = 0f,
)

object LauncherPageTransition {
    /**
     * Computes scale, alpha, and relative translation for a page offset.
     * - [pageOffset] is `(pagerState.currentPage - page) + pagerState.currentPageOffsetFraction`, clamped to -1f..1f.
     * - Honours [reducedMotion] by returning neutral identity values.
     */
    fun compute(
        transitionKey: String,
        pageOffset: Float,
        reducedMotion: Boolean = false,
    ): PageTransitionValues {
        if (reducedMotion) return PageTransitionValues()
        val clamped = pageOffset.coerceIn(-1f, 1f)
        val distance = abs(clamped)
        return when (transitionKey.lowercase()) {
            "depth" -> {
                if (clamped >= 0f) {
                    // Incoming/trailing page fades & scales down smoothly
                    PageTransitionValues(
                        scale = 1f - 0.14f * distance,
                        alpha = 1f - 0.35f * distance,
                        translationXFactor = -0.12f * clamped,
                    )
                } else {
                    PageTransitionValues(
                        scale = 1f,
                        alpha = 1f - 0.20f * distance,
                        translationXFactor = 0f,
                    )
                }
            }
            "scale" -> PageTransitionValues(
                scale = 1f - 0.18f * distance,
                alpha = 1f - 0.30f * distance,
                translationXFactor = 0f,
            )
            else -> PageTransitionValues() // "slide" uses default pager slide
        }
    }
}
