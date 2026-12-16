package org.neteinstein.bachelorpartybox.feature.digital

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.DigitalSection
import org.neteinstein.bachelorpartybox.feature.digital.data.DigitalGameRepositoryImpl
import org.neteinstein.bachelorpartybox.feature.digital.domain.GetDigitalGameUseCase
import org.neteinstein.bachelorpartybox.feature.digital.domain.GetDigitalGamesUseCase
import org.neteinstein.bachelorpartybox.feature.digital.domain.RefreshDigitalGamesUseCase
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.list.DigitalGamesViewModel
import org.neteinstein.bachelorpartybox.feature.digital.ui.screens.player.GamePlayerViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DigitalTest {
    private var language = AppLanguage.EN
    private val repo = DigitalGameRepositoryImpl({ language }, { error("offline") }, MemoryCache())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun catalogListsMoralHazardFirstThenQuites() =
        runTest {
            val games = repo.games()
            assertEquals(listOf("moral-hazard", "quites"), games.map { it.id })
            val moralHazard = games.first()
            assertEquals(DigitalSection.GAMES, moralHazard.section)
            assertEquals("https://moral-hazard.pedrovicente.pt/", moralHazard.playUrl)
            assertNull(moralHazard.author)
            val quites = games.last()
            assertEquals(DigitalSection.HELPERS, quites.section)
            assertEquals("https://tnbahia.github.io/quites/", quites.playUrl)
            assertEquals("Tiago Bahia", quites.author)
            assertNull(quites.minPlayers)
            assertNull(quites.maxPlayers)
            assertTrue(games.all { it.playUrl.startsWith("https://") && it.playUrl.endsWith("/") })
        }

    @Test
    fun descriptionsFollowTheAppLanguage() =
        runTest {
            val en = repo.game("quites")!!.description
            language = AppLanguage.PT
            val pt = repo.game("quites")!!.description
            // Verbatim from pedrovicente.pt/friend-apps and /pt/friend-apps.
            assertEquals("Be wise when splitting bills.", en)
            assertEquals("Divide as contas com cabeça.", pt)
            // Verbatim from the app's own "Fine print" text.
            assertEquals("O Moral Hazard é uma coleção de jogos de humor negro.", repo.game("moral-hazard")!!.description)
            language = AppLanguage.EN
            assertEquals("Moral Hazard is a collection of dark-humour games.", repo.game("moral-hazard")!!.description)
        }

    @Test
    fun unknownGameIsNull() = runTest { assertNull(GetDigitalGameUseCase(repo)("nope")) }

    @Test
    fun listViewModelGroupsBySectionInOrder() =
        runTest {
            val vm = DigitalGamesViewModel(GetDigitalGamesUseCase(repo), RefreshDigitalGamesUseCase(repo))
            val s = vm.state.value
            assertFalse(s.loading)
            assertEquals(listOf(DigitalSection.GAMES, DigitalSection.HELPERS), s.sections.map { it.first })
            assertEquals(
                listOf(listOf("moral-hazard"), listOf("quites")),
                s.sections.map { (_, games) -> games.map { it.id } },
            )
        }

    @Test
    fun playerTracksLoadingErrorAndRetry() =
        runTest {
            val vm = GamePlayerViewModel("quites", GetDigitalGameUseCase(repo))
            assertEquals(
                "Quites",
                vm.state.value.game
                    ?.title,
            )
            assertTrue(vm.state.value.pageLoading)
            vm.onLoadingChange(false)
            assertFalse(vm.state.value.pageLoading)
            vm.onError()
            assertTrue(vm.state.value.error)
            vm.onLoadingChange(false)
            assertTrue(vm.state.value.error, "a late page-finished must not clear the error")
            vm.onRetry()
            assertFalse(vm.state.value.error)
            assertTrue(vm.state.value.pageLoading)
            assertEquals(1, vm.state.value.reloadKey)
        }

    @Test
    fun playerReportsAnUnknownGame() =
        runTest {
            assertTrue(GamePlayerViewModel("nope", GetDigitalGameUseCase(repo)).state.value.notFound)
        }
}
