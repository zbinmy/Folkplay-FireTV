package com.zbinmy.tvcad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcadeCatalogTest {
    @Test
    fun catalogueContainsPublishedTitlesWithoutDuplicates() {
        val titles = ArcadeCatalog.games.map { it.title }
        assertEquals(63, titles.size)
        assertEquals(titles.size, titles.toSet().size)
        assertTrue(titles.all { it.isNotBlank() })
    }

    @Test
    fun everyHomeScreenCategoryHasGames() {
        val supported = setOf("PUZZLE", "RACING", "ACTION", "ARCADE")
        val actual = ArcadeCatalog.games.map { it.category }.toSet()
        assertEquals(supported, actual)
    }

    @Test
    fun everyGameHasAnImplementedMode() {
        assertTrue(ArcadeCatalog.games.all { it.mode in GameMode.values() })
    }
}
