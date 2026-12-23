package com.widgetz.core.data

import com.widgetz.core.model.WidgetConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class WidgetzDataHelpersTest {
    @Test
    fun formatTemperatureConvertsAccurately() {
        assertEquals("26°C", WidgetzMath.formatTemperature(26.2, useCelsius = true))
        assertEquals("79°F", WidgetzMath.formatTemperature(26.0, useCelsius = false))
    }

    @Test
    fun daysUntilComputesCeiledDifference() {
        val now = 1_700_000_000_000L
        val target = now + TimeUnit.DAYS.toMillis(5) + TimeUnit.HOURS.toMillis(2)
        assertEquals(6, WidgetzMath.daysUntil(target, now))
        assertEquals(0, WidgetzMath.daysUntil(now, now))
    }

    @Test
    fun undoRedoStackRestoresAndClearsRedoOnBranch() {
        val stack = UndoRedoStack(WidgetConfig(cornerRadiusDp = 16))
        assertFalse(stack.canUndo)
        assertFalse(stack.canRedo)

        stack.push(WidgetConfig(cornerRadiusDp = 24))
        stack.push(WidgetConfig(cornerRadiusDp = 28))
        assertTrue(stack.canUndo)
        assertEquals(24, stack.undo().cornerRadiusDp)
        assertTrue(stack.canRedo)
        assertEquals(28, stack.redo().cornerRadiusDp)

        stack.undo()
        stack.push(WidgetConfig(cornerRadiusDp = 20))
        assertFalse(stack.canRedo)
        assertEquals(20, stack.current.cornerRadiusDp)
    }
}
