package com.zbinmy.tvcad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcadeCatalogTest {
    @Test
    fun catalogueContains65UniqueGames() {
        val titles = ArcadeCatalog.games.map { it.title }
        assertEquals(65, titles.size)
        assertEquals(titles.size, titles.toSet().size)
        assertTrue(titles.all { it.isNotBlank() })
    }

    @Test
    fun everyHomeScreenCategoryHasGames() {
        val supported = setOf("ADVENTURE", "RACING", "ACTION", "ARCADE")
        val actual = ArcadeCatalog.games.map { it.category }.toSet()
        assertEquals(supported, actual)
    }

    @Test
    fun requiredArcadeModesAreRepresented() {
        val actual = ArcadeCatalog.games.map { it.mode }.toSet()
        assertTrue(actual.containsAll(setOf(GameMode.SNAKE, GameMode.DINO, GameMode.TANK, GameMode.RACE, GameMode.DUCK, GameMode.PLATFORM, GameMode.SHOOTER, GameMode.BREAKOUT)))
    }
}
