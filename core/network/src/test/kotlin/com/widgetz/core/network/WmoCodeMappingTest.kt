package com.widgetz.core.network

import org.junit.Assert.assertEquals
import org.junit.Test

class WmoCodeMappingTest {
    @Test
    fun mapsCommonWeatherCodesAccurately() {
        assertEquals("Clear sky", OpenMeteoWeatherDataSource.wmoCodeToLabel(0))
        assertEquals("Partly cloudy", OpenMeteoWeatherDataSource.wmoCodeToLabel(2))
        assertEquals("Rain", OpenMeteoWeatherDataSource.wmoCodeToLabel(63))
        assertEquals("Thunderstorm", OpenMeteoWeatherDataSource.wmoCodeToLabel(95))
        assertEquals("Cloudy", OpenMeteoWeatherDataSource.wmoCodeToLabel(999))
    }
}
