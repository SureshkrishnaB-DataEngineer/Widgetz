package com.widgetz.feature.community

import org.junit.Assert.assertEquals
import org.junit.Test

class CommunityCatalogTest {
    @Test
    fun filtersCommunitySetupsByTag() {
        val all = CommunityCatalog.bundledShowcase()
        assertEquals(4, CommunityCatalog.filterByTag(all, "All").size)
        assertEquals(1, CommunityCatalog.filterByTag(all, "Neon").size)
        assertEquals(1, CommunityCatalog.filterByTag(all, "Glass").size)
    }
}
