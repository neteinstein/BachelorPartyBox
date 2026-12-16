package org.neteinstein.bachelorpartybox.feature.digital

import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.DigitalSection
import org.neteinstein.bachelorpartybox.feature.digital.data.DigitalGameRepositoryImpl
import org.neteinstein.bachelorpartybox.feature.digital.data.SettingsDigitalCatalogCache
import org.neteinstein.bachelorpartybox.feature.digital.domain.GetDigitalGamesUseCase
import org.neteinstein.bachelorpartybox.feature.digital.domain.RefreshDigitalGamesUseCase
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.list.DigitalGamesViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun game(
    id: String,
    title: String = id.replaceFirstChar { it.uppercase() },
    playUrl: String = "https://$id.example.com/",
    pt: String? = "Jogo $title",
    extra: String = "\"minPlayers\": 2, \"maxPlayers\": 8, \"minAge\": 0, \"maxAge\": null",
) = """
    {
      "id": "$id",
      "title": { "en": "$title"${pt?.let { ", \"pt\": \"$it\"" } ?: ""} },
      "description": { "en": "About $title"${pt?.let { ", \"pt\": \"Sobre $it\"" } ?: ""} },
      "playUrl": "$playUrl",
      "iconUrl": "https://www.pedrovicente.pt/_astro/$id.webp",
      $extra
    }
    """.trimIndent()

private fun feed(
    vararg sections: Pair<String, List<String>>,
    version: Int = 1,
) = """
    {
      "version": $version,
      "sections": [${sections.joinToString { (id, games) ->
    """{"id": "$id", "games": [${games.joinToString()}]}"""
}}],
      "somethingNew": true
    }
    """.trimIndent()

@OptIn(ExperimentalCoroutinesApi::class)
class RemoteCatalogTest {
    private var language = AppLanguage.EN
    private val cache = MemoryCache()
    private var fetches = 0
    private var body: String? = null
    private val repo =
        DigitalGameRepositoryImpl({ language }, {
            fetches++
            body ?: error("offline")
        }, cache)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun offlineWithNoCacheServesTheBundledList() =
        runTest {
            assertFalse(repo.refresh())
            assertEquals(listOf("moral-hazard", "quites"), repo.games().map { it.id })
            assertNull(repo.games().first().iconUrl)
        }

    @Test
    fun theLiveEmptyFeedKeepsTheBundledList() =
        runTest {
            // What pedrovicente.pt serves until a listing opts in to Bachelor Party Box.
            body = """{"version":1,"sections":[]}"""
            assertFalse(repo.refresh())
            assertEquals(listOf("moral-hazard", "quites"), repo.games().map { it.id })
            assertNull(cache.raw)
        }

    @Test
    fun aFetchedFeedReplacesTheListAndIsCached() =
        runTest {
            body =
                feed(
                    "helpers" to listOf(game("quites", extra = "\"minAge\": 0")),
                    "games" to listOf(game("zeta"), game("alpha")),
                )
            assertTrue(repo.refresh())
            val games = repo.games()
            assertEquals(listOf("quites", "zeta", "alpha"), games.map { it.id }, "feed order")
            assertEquals(DigitalSection.HELPERS, games[0].section)
            assertEquals(DigitalSection.GAMES, games[1].section)
            assertEquals("Tiago Bahia", games[0].author, "the bundled author when the feed has none")
            assertNull(games[1].author)
            assertEquals("quites", games[0].iconKey)
            assertEquals("https://www.pedrovicente.pt/_astro/alpha.webp", games[2].iconUrl)
            assertEquals(2, games[1].minPlayers)
            assertEquals(8, games[1].maxPlayers)
            assertNull(games[0].minPlayers)
            assertEquals(body, cache.raw)
            assertFalse(repo.refresh(), "the same feed again changes nothing")
            assertEquals(1, cache.writes)
        }

    @Test
    fun anAuthorFromTheFeedWins() =
        runTest {
            body = feed("helpers" to listOf(game("quites", extra = "\"author\": \"Someone\"")))
            repo.refresh()
            assertEquals("Someone", repo.game("quites")!!.author)
        }

    @Test
    fun theCachedFeedIsServedOffline() =
        runTest {
            cache.raw = feed("games" to listOf(game("new-game")))
            assertEquals("new-game", repo.game("new-game")!!.iconKey)
            assertFalse(repo.refresh())
            assertEquals(listOf("new-game"), repo.games().map { it.id })
        }

    @Test
    fun textFollowsTheLanguageAndFallsBackToEnglish() =
        runTest {
            body = feed("games" to listOf(game("alpha"), game("beta", pt = null)))
            repo.refresh()
            language = AppLanguage.PT
            val games = repo.games().associateBy { it.id }
            assertEquals("Jogo Alpha", games.getValue("alpha").title)
            assertEquals("Sobre Jogo Alpha", games.getValue("alpha").description)
            assertEquals("Beta", games.getValue("beta").title)
            assertEquals("About Beta", games.getValue("beta").description)
        }

    @Test
    fun unusableFeedsNeverReplaceTheList() =
        runTest {
            for (bad in listOf(
                "not json",
                feed("games" to listOf(game("alpha")), version = 2),
                feed(),
                feed("education" to listOf(game("math-clash"))),
                feed("games" to listOf(game("insecure", playUrl = "http://insecure.example.com/"))),
                feed("games" to listOf(game("blank", title = ""))),
            )) {
                body = bad
                assertFalse(repo.refresh(), bad)
                assertEquals(2, repo.games().size, bad)
            }
            assertNull(cache.raw)
        }

    @Test
    fun invalidGamesAndUnknownSectionsAreDroppedOneByOne() =
        runTest {
            body =
                feed(
                    "games" to listOf(game("good"), game("bad", playUrl = "ftp://x/"), game("good")),
                    "brand-new-section" to listOf(game("later")),
                )
            assertTrue(repo.refresh())
            assertEquals(listOf("good"), repo.games().map { it.id })
        }

    @Test
    fun aNonHttpsIconIsIgnored() =
        runTest {
            body =
                feed(
                    "games" to
                        listOf(
                            """{"id": "a", "title": {"en": "A"}, "description": {"en": "B"}, "playUrl": "https://a/", "iconUrl": "http://a/i.png"}""",
                        ),
                )
            assertTrue(repo.refresh())
            assertNull(repo.game("a")!!.iconUrl)
        }

    @Test
    fun aBadFeedAfterAGoodOneKeepsTheGoodOne() =
        runTest {
            body = feed("games" to listOf(game("alpha")))
            repo.refresh()
            body = "{}"
            assertFalse(repo.refresh())
            assertEquals(listOf("alpha"), repo.games().map { it.id })
        }

    @Test
    fun listViewModelShowsTheNewListAfterRefreshing() =
        runTest {
            body = feed("helpers" to listOf(game("splitter")), "games" to listOf(game("dares")))
            val vm = DigitalGamesViewModel(GetDigitalGamesUseCase(repo), RefreshDigitalGamesUseCase(repo))
            assertEquals(1, fetches)
            val sections = vm.state.value.sections
            assertEquals(listOf(DigitalSection.GAMES, DigitalSection.HELPERS), sections.map { it.first }, "games first")
            assertEquals(listOf(listOf("dares"), listOf("splitter")), sections.map { (_, g) -> g.map { it.id } })
        }

    @Test
    fun settingsCacheRoundTrips() {
        val settingsCache = SettingsDigitalCatalogCache(MapSettings())
        assertNull(settingsCache.read())
        settingsCache.write("{}")
        assertEquals("{}", settingsCache.read())
    }
}
