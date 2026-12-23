package com.widgetz.core.glass

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassTierResolverTest {
    @Test
    fun reduceTransparencyAlwaysSelectsSolidPanel() {
        val tier = GlassTierResolver.resolve(
            sdkInt = 37,
            isPowerSaveMode = false,
            reduceTransparency = true,
            backdropApiAvailable = true,
        )
        assertEquals(GlassRenderTier.SOLID_REDUCED_TRANSPARENCY, tier)
    }

    @Test
    fun powerSaveFallsBackToTranslucent() {
        val tier = GlassTierResolver.resolve(
            sdkInt = 36,
            isPowerSaveMode = true,
            reduceTransparency = false,
            backdropApiAvailable = false,
        )
        assertEquals(GlassRenderTier.TRANSLUCENT_FALLBACK, tier)
    }

    @Test
    fun resolvesApiTiersAccurately() {
        assertEquals(GlassRenderTier.BACKDROP_BLUR_API37_2, GlassTierResolver.resolve(37, backdropApiAvailable = true))
        assertEquals(GlassRenderTier.AGSL_REFRACTION_SHADER, GlassTierResolver.resolve(33))
        assertEquals(GlassRenderTier.SIMPLE_BLUR_API31, GlassTierResolver.resolve(31))
        assertEquals(GlassRenderTier.TRANSLUCENT_FALLBACK, GlassTierResolver.resolve(29))
    }

    @Test
    fun presetLookupDefaultsToBalanced() {
        assertEquals(GlassPreset.BALANCED, GlassPreset.fromKey("unknown"))
        assertEquals(GlassPreset.HIGH, GlassPreset.fromKey("high"))
    }
}
