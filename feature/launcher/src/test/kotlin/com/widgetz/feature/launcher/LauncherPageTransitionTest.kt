package com.widgetz.feature.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherPageTransitionTest {
    @Test
    fun reducedMotionAlwaysReturnsIdentity() {
        val depth = LauncherPageTransition.compute("depth", pageOffset = 0.7f, reducedMotion = true)
        val scale = LauncherPageTransition.compute("scale", pageOffset = -0.8f, reducedMotion = true)
        assertEquals(PageTransitionValues(1f, 1f, 0f), depth)
        assertEquals(PageTransitionValues(1f, 1f, 0f), scale)
    }

    @Test
    fun slideUsesNeutralTransform() {
        val t = LauncherPageTransition.compute("slide", pageOffset = 0.5f, reducedMotion = false)
        assertEquals(PageTransitionValues(1f, 1f, 0f), t)
    }

    @Test
    fun scaleShrinksAndFadesSymmetrically() {
        val left = LauncherPageTransition.compute("scale", pageOffset = -0.5f)
        val right = LauncherPageTransition.compute("scale", pageOffset = 0.5f)
        assertEquals(left.scale, right.scale, 0.0001f)
        assertEquals(left.alpha, right.alpha, 0.0001f)
        assertTrue(left.scale < 1f)
        assertTrue(left.alpha < 1f)
    }

    @Test
    fun depthScalesAndShiftsPositiveOffset() {
        val trailing = LauncherPageTransition.compute("depth", pageOffset = 1f)
        val leading = LauncherPageTransition.compute("depth", pageOffset = -1f)
        assertTrue(trailing.scale < 1f)
        assertTrue(trailing.translationXFactor < 0f)
        assertEquals(1f, leading.scale, 0.0001f)
        assertEquals(0f, leading.translationXFactor, 0.0001f)
    }
}
