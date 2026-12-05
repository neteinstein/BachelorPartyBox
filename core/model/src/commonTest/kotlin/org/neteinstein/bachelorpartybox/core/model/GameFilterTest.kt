package org.neteinstein.bachelorpartybox.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameFilterTest {
    @Test
    fun defaultFilterMatchesEverythingAndIsInactive() {
        val filter = GameFilter()
        assertTrue(filter.matches(game()))
        assertFalse(filter.isActive)
        assertFalse(filter.hasRefinements)
    }

    @Test
    fun queryIsAccentAndCaseInsensitiveAndNeedsEveryTerm() {
        val g = game(title = "Jogo do Balão", materials = listOf("Copos de plástico"))
        assertTrue(GameFilter(query = "balao").matches(g))
        assertTrue(GameFilter(query = "PLASTICO balão").matches(g))
        assertFalse(GameFilter(query = "balao vela").matches(g))
    }

    @Test
    fun queryAlsoSearchesTheOriginalTitle() {
        val g = game(title = "Blown Away", originalTitle = "jogo do balão (PT)")
        assertTrue(GameFilter(query = "balao").matches(g))
    }

    @Test
    fun categoryRestrictsToThatCategory() {
        assertTrue(GameFilter(categoryId = "family").matches(game(categoryId = "family")))
        assertFalse(GameFilter(categoryId = "camp").matches(game(categoryId = "family")))
    }

    @Test
    fun placeUsesIndoorAndOutdoorFacets() {
        val both = game(facets = facets(indoor = true, outdoor = true))
        val inside = game(facets = facets(indoor = true, outdoor = false))
        assertTrue(GameFilter(place = Place.OUTDOORS).matches(both))
        assertFalse(GameFilter(place = Place.OUTDOORS).matches(inside))
        assertTrue(GameFilter(place = Place.INDOORS).matches(inside))
    }

    @Test
    fun youngestPlayerAllowsGamesWithLowerOrEqualMinimumAge() {
        val eightPlus = game(facets = facets(minAge = 8))
        assertFalse(GameFilter(youngestPlayer = YoungestPlayer.AGE_5).matches(eightPlus))
        assertTrue(GameFilter(youngestPlayer = YoungestPlayer.AGE_8).matches(eightPlus))
        assertFalse(GameFilter(youngestPlayer = YoungestPlayer.AGE_12).matches(game(facets = facets(minAge = 16))))
        assertTrue(GameFilter(youngestPlayer = YoungestPlayer.AGE_16).matches(game(facets = facets(minAge = 16))))
        assertTrue(GameFilter(youngestPlayer = YoungestPlayer.ADULTS).matches(game(facets = facets(minAge = 18))))
    }

    @Test
    fun groupSizeBuckets() {
        assertTrue(facets(pairs = true, maxPlayers = 0).fits(GroupSize.PAIRS))
        assertTrue(facets(maxPlayers = 2).fits(GroupSize.PAIRS))
        assertTrue(facets(maxPlayers = 6).fits(GroupSize.SMALL))
        assertFalse(facets(maxPlayers = 6, pairs = true).fits(GroupSize.SMALL))
        assertFalse(facets(maxPlayers = 20).fits(GroupSize.SMALL))
        assertTrue(facets(maxPlayers = 20).fits(GroupSize.LARGE))
        assertTrue(facets(maxPlayers = 0, pairs = false).fits(GroupSize.LARGE))
        assertFalse(facets(maxPlayers = 0, pairs = true).fits(GroupSize.LARGE))
    }

    @Test
    fun noMaterialsOnlyDropsGamesThatNeedMaterials() {
        val filter = GameFilter(noMaterialsOnly = true)
        assertFalse(filter.matches(game(facets = facets(needsMaterials = true))))
        assertTrue(filter.matches(game(facets = facets(needsMaterials = false))))
        assertTrue(filter.hasRefinements)
    }

    @Test
    fun filterOptionsOfferOnlyChoicesThatNarrowTheCatalog() {
        val games =
            listOf(
                game(id = "a", facets = facets(indoor = true, outdoor = false, minAge = 12, maxPlayers = 20)),
                game(id = "b", facets = facets(indoor = true, outdoor = true, minAge = 16, maxPlayers = 0)),
                game(id = "c", facets = facets(indoor = true, outdoor = false, minAge = 18, maxPlayers = 6)),
            )
        val options = FilterOptions.of(games)
        // Indoors matches all three, so it would not narrow anything.
        assertEquals(listOf(Place.OUTDOORS), options.places)
        // Nothing suits a 5 or 8 year old, and "adults" matches everything.
        assertEquals(listOf(YoungestPlayer.AGE_12, YoungestPlayer.AGE_16), options.youngestPlayers)
        assertEquals(listOf(GroupSize.SMALL, GroupSize.LARGE), options.groupSizes)
        // Every game needs materials.
        assertFalse(options.noMaterials)
        assertFalse(options.isEmpty)
    }

    @Test
    fun filterOptionsOfferNoMaterialsWhenSomeGamesNeedNone() {
        val games = listOf(game(id = "a", facets = facets(needsMaterials = true)), game(id = "b", facets = facets(needsMaterials = false)))
        assertTrue(FilterOptions.of(games).noMaterials)
    }

    @Test
    fun filterOptionsAreEmptyForAnEmptyOrUniformCatalog() {
        assertTrue(FilterOptions.of(emptyList()).isEmpty)
        assertTrue(FilterOptions.of(listOf(game(id = "a"), game(id = "b"))).isEmpty)
        assertTrue(FilterOptions().isEmpty)
    }
}
