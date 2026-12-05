package org.neteinstein.bachelorpartybox.feature.inperson

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.GroupSize
import org.neteinstein.bachelorpartybox.core.model.Place
import org.neteinstein.bachelorpartybox.core.model.YoungestPlayer
import org.neteinstein.bachelorpartybox.feature.inperson.data.InPersonGameRepositoryImpl
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.FilterGamesUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetCategoriesUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetCategoryUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetFilterOptionsUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetGameUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.PickRandomGameUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.detail.GameDetailViewModel
import org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home.InPersonHomeViewModel
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    private val repo =
        FakeRepository(
            listOf(
                game("balloon", categoryId = "family", title = "Jogo do Balão", facets = facets(minAge = 5)),
                game("relay", categoryId = "family", title = "Relay", facets = facets(outdoor = true, minAge = 8, maxPlayers = 20)),
                game("tag", categoryId = "camp", title = "Giant Tag", facets = facets(outdoor = true, needsMaterials = false)),
            ),
        )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun homeVm(random: Random = Random(1)) =
        InPersonHomeViewModel(
            GetCategoriesUseCase(repo),
            GetFilterOptionsUseCase(repo),
            FilterGamesUseCase(repo),
            PickRandomGameUseCase(repo, random),
        )

    private fun InPersonHomeViewModel.gameIds() = state.value.games.map { it.id }

    @Test
    fun homeLoadsTheWholeCatalogAndItsFilterOptions() =
        runTest {
            val vm = homeVm()
            val s = vm.state.value
            assertFalse(s.loading)
            assertEquals(listOf("family", "camp"), s.categories.map { it.id })
            assertEquals(3, s.totalGames)
            assertEquals(listOf("balloon", "relay", "tag"), vm.gameIds())
            assertFalse(s.filter.isActive)
            // Every game is indoors, so only "outdoors" narrows; "relay" is the one big-crowd game.
            assertEquals(listOf(Place.OUTDOORS), s.filterOptions.places)
            assertEquals(listOf(YoungestPlayer.AGE_5), s.filterOptions.youngestPlayers)
            assertEquals(listOf(GroupSize.SMALL, GroupSize.LARGE), s.filterOptions.groupSizes)
            assertTrue(s.filterOptions.noMaterials)
        }

    @Test
    fun homeSearchIsAccentInsensitive() =
        runTest {
            val vm = homeVm()
            vm.onQueryChange("balao")
            assertEquals(listOf("balloon"), vm.gameIds())
            assertTrue(vm.state.value.filter.isActive)
            vm.onQueryChange("")
            assertEquals(3, vm.gameIds().size)
        }

    @Test
    fun homeChipsCombineAndClear() =
        runTest {
            val vm = homeVm()
            vm.onPlaceSelected(Place.OUTDOORS)
            assertEquals(listOf("relay", "tag"), vm.gameIds())
            vm.onGroupSizeSelected(GroupSize.LARGE)
            assertEquals(listOf("relay"), vm.gameIds())
            vm.onYoungestPlayerSelected(YoungestPlayer.AGE_5)
            assertEquals(emptyList(), vm.gameIds())
            vm.onClearFilters()
            assertEquals(3, vm.gameIds().size)
            vm.onNoMaterialsToggled()
            assertEquals(listOf("tag"), vm.gameIds())
        }

    @Test
    fun homeClearFiltersAlsoClearsTheSearch() =
        runTest {
            val vm = homeVm()
            vm.onQueryChange("relay")
            vm.onPlaceSelected(Place.OUTDOORS)
            assertEquals(listOf("relay"), vm.gameIds())
            vm.onClearFilters()
            assertEquals("", vm.state.value.filter.query)
            assertEquals(3, vm.gameIds().size)
        }

    @Test
    fun homeShowsTheNewLanguageWhenItComesBackFromSettings() =
        runTest {
            var language = AppLanguage.EN
            val catalog = InPersonGameRepositoryImpl(FakeCatalogDataSource(), { language }, UnconfinedTestDispatcher(testScheduler))
            val vm =
                InPersonHomeViewModel(
                    GetCategoriesUseCase(catalog),
                    GetFilterOptionsUseCase(catalog),
                    FilterGamesUseCase(catalog),
                    PickRandomGameUseCase(catalog),
                )
            vm.onPlaceSelected(Place.OUTDOORS)
            assertEquals(
                "Family",
                vm.state.value.categories
                    .first()
                    .shortTitle,
            )
            assertEquals(
                listOf("Falling Stick", "Giant Tag"),
                vm.state.value.games
                    .map { it.title },
            )

            // The user switches to Portuguese in Settings, then comes back to this screen.
            language = AppLanguage.PT
            vm.onShown()
            assertEquals(
                "Família",
                vm.state.value.categories
                    .first()
                    .shortTitle,
            )
            assertEquals(
                listOf("Falling Stick", "Apanhada Gigante"),
                vm.state.value.games
                    .map { it.title },
            )
            assertEquals(Place.OUTDOORS, vm.state.value.filter.place)
        }

    @Test
    fun homeSurpriseOpensAMatchingGameOrReportsNone() =
        runTest {
            val vm = homeVm()
            vm.onNoMaterialsToggled()
            vm.onSurpriseMe()
            assertEquals("tag", vm.state.value.openGameId)
            vm.onNavigated()
            assertNull(vm.state.value.openGameId)

            vm.onQueryChange("no such game")
            vm.onSurpriseMe()
            assertNull(vm.state.value.openGameId)
            assertTrue(vm.state.value.noMatchForSurprise)
            vm.onNavigated()
            assertFalse(vm.state.value.noMatchForSurprise)
        }

    @Test
    fun detailLoadsTheGameAndItsCategoryAndTicksMaterials() =
        runTest {
            val vm = GameDetailViewModel("relay", GetGameUseCase(repo), GetCategoryUseCase(repo), PickRandomGameUseCase(repo))
            val s = vm.state.value
            assertEquals("relay", s.game?.id)
            assertEquals("family", s.category?.id)
            vm.onMaterialToggled(1)
            vm.onMaterialToggled(2)
            vm.onMaterialToggled(1)
            assertEquals(setOf(2), vm.state.value.gatheredMaterials)
        }

    @Test
    fun detailAnotherGameNeverReturnsTheSameOne() =
        runTest {
            val vm = GameDetailViewModel("relay", GetGameUseCase(repo), GetCategoryUseCase(repo), PickRandomGameUseCase(repo, Random(3)))
            repeat(10) {
                vm.onAnotherGame()
                val next = assertNotNull(vm.state.value.openGameId)
                assertTrue(next != "relay")
                vm.onNavigated()
            }
        }

    @Test
    fun detailReportsAnUnknownGame() =
        runTest {
            val vm = GameDetailViewModel("nope", GetGameUseCase(repo), GetCategoryUseCase(repo), PickRandomGameUseCase(repo))
            assertTrue(vm.state.value.notFound)
            assertFalse(vm.state.value.loading)
        }
}
