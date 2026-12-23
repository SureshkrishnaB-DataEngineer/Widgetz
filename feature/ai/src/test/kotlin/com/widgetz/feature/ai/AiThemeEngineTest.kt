package com.widgetz.feature.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class AiThemeEngineTest {
    @Test
    fun localGeneratorMatchesOceanAndNeonKeywords() {
        val ocean = AiThemeEngine.generateFromDescriptionLocal("calm ocean blue")
        assertEquals("Tidal Calm", ocean.title)

        val neon = AiThemeEngine.generateFromDescriptionLocal("cyber neon night")
        assertEquals("Cyber Glow", neon.title)
    }

    @Test
    fun localGeneratorReturnsDefaultForUnknownPrompt() {
        val fallback = AiThemeEngine.generateFromDescriptionLocal("random words")
        assertEquals("Aurora Remix", fallback.title)
    }
}
