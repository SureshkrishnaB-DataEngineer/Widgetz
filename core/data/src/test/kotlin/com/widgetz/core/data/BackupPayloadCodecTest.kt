package com.widgetz.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupPayloadCodecTest {
    @Test
    fun roundTripsVersion2PayloadWithPhase2And3Fields() {
        val original = WidgetzBackupPayload(
            schemaVersion = WidgetzBackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = 1_766_500_000_000L,
            themeModeKey = "amoled",
            reduceTransparency = true,
            useMaterialYou = true,
            weatherUnitKey = "F",
            defaultWeatherCity = "Mumbai",
            activeWallpaperId = "night_pulse",
            glassPresetKey = "high",
            launcherGridCols = 5,
            launcherGridRows = 7,
            launcherTransitionKey = "depth",
            launcherSmartFolders = false,
            savedWidgetPresets = listOf(
                BackupWidgetPreset("p1", "clock", "4x2", "My Clock", "{}"),
            ),
        )
        val encoded = BackupPayloadCodec.encode(original)
        val decoded = BackupPayloadCodec.decode(encoded).getOrThrow()

        assertEquals(2, decoded.schemaVersion)
        assertEquals("amoled", decoded.themeModeKey)
        assertTrue(decoded.reduceTransparency)
        assertEquals("high", decoded.glassPresetKey)
        assertEquals(5, decoded.launcherGridCols)
        assertEquals(7, decoded.launcherGridRows)
        assertEquals("depth", decoded.launcherTransitionKey)
        assertFalse(decoded.launcherSmartFolders)
        assertEquals(1, decoded.savedWidgetPresets.size)
    }

    @Test
    fun decodesVersion1BackupWithSafeDefaultsAndClamping() {
        val legacyJson = """
            {
              "schemaVersion": 1,
              "themeModeKey": "dark",
              "launcherGridCols": 99,
              "launcherGridRows": 1,
              "glassPresetKey": "invalid_preset",
              "launcherTransitionKey": "unknown_fx"
            }
        """.trimIndent()
        val decoded = BackupPayloadCodec.decode(legacyJson).getOrThrow()

        assertEquals(1, decoded.schemaVersion)
        assertEquals(6, decoded.launcherGridCols)
        assertEquals(5, decoded.launcherGridRows)
        assertEquals("balanced", decoded.glassPresetKey)
        assertEquals("slide", decoded.launcherTransitionKey)
        assertTrue(decoded.launcherSmartFolders)
    }

    @Test
    fun rejectsUnsupportedFutureSchemaVersion() {
        val badJson = """{ "schemaVersion": 99 }"""
        val result = BackupPayloadCodec.decode(badJson)
        assertTrue(result.isFailure)
    }
}
