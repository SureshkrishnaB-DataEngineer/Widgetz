package com.widgetz.feature.launcher

import com.widgetz.core.model.DeviceAppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class SmartFolderCategorizerTest {
    @Test
    fun groupsAppsIntoExpectedSmartFolders() {
        val apps = listOf(
            DeviceAppInfo("com.android.mms", "", "Chat"),
            DeviceAppInfo("com.android.camera", "", "Camera"),
            DeviceAppInfo("com.android.notes", "", "Notes"),
            DeviceAppInfo("com.android.deskclock", "", "Clock"),
            DeviceAppInfo("org.unknown.game", "", "Puzzle"),
        )
        val folders = SmartFolderCategorizer.categorize(apps)
        assertEquals(1, folders["Social"]?.size)
        assertEquals(1, folders["Media"]?.size)
        assertEquals(1, folders["Productivity"]?.size)
        assertEquals(1, folders["Tools"]?.size)
        assertEquals(1, folders["Explore"]?.size)
    }
}
