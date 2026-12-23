package com.widgetz.feature.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconPackFilterParserTest {
    @Test
    fun parsesComponentInfoMappings() {
        val xml = """
            <resources>
                <item component="ComponentInfo{com.android.dialer/com.android.dialer.Main}" drawable="ic_phone" />
                <item component="ComponentInfo{org.example.app/org.example.app.Home}" drawable="custom_home" />
            </resources>
        """.trimIndent()
        val parsed = IconPackFilterParser.parseAppFilterXml(xml)
        assertEquals(2, parsed.size)
        assertEquals("ic_phone", parsed["com.android.dialer"])
        assertEquals("custom_home", parsed["org.example.app"])
    }

    @Test
    fun handlesMalformedXmlGracefully() {
        assertTrue(IconPackFilterParser.parseAppFilterXml("not xml at all").isEmpty())
    }
}
