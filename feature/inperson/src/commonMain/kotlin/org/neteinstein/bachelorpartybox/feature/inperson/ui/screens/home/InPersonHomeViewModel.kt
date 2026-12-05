package org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.neteinstein.bachelorpartybox.core.model.Category
import org.neteinstein.bachelorpartybox.core.model.FilterOptions
import org.neteinstein.bachelorpartybox.core.model.GameFilter
import org.neteinstein.bachelorpartybox.core.model.GroupSize
import org.neteinstein.bachelorpartybox.core.model.InPersonGame
import org.neteinstein.bachelorpartybox.core.model.Place
import org.neteinstein.bachelorpartybox.core.model.YoungestPlayer
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.FilterGamesUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetCategoriesUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.GetFilterOptionsUseCase
import org.neteinstein.bachelorpartybox.feature.inperson.domain.usecase.PickRandomGameUseCase

data class InPersonHomeUiState(
    val loading: Boolean = true,
    val categories: List<Category> = emptyList(),
    /** The chips the filter bar offers: only the ones that narrow this catalog. */
    val filterOptions: FilterOptions = FilterOptions(),
    val filter: GameFilter = GameFilter(),
    /** The games matching [filter]: the whole catalog while no search or chip is active. */
    val games: List<InPersonGame> = emptyList(),
    /** Set by "Surprise me"; the screen navigates and calls [InPersonHomeViewModel.onNavigated]. */
    val openGameId: String? = null,
    val noMatchForSurprise: Boolean = false,
) {
    val totalGames: Int get() = categories.sumOf { it.gameCount }
}

/** The app's start screen: every game, narrowed by the search field and the filter chips. */
@OptIn(ExperimentalCoroutinesApi::class)
class InPersonHomeViewModel(
    private val getCategories: GetCategoriesUseCase,
    private val getFilterOptions: GetFilterOptionsUseCase,
    private val filterGames: FilterGamesUseCase,
    private val pickRandomGame: PickRandomGameUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(InPersonHomeUiState())
    val state: StateFlow<InPersonHomeUiState> = _state.asStateFlow()

    init {
        loadCatalog()
        _state
            .mapLatest { it.filter }
            .distinctUntilChanged()
            .onEach(::showGames)
            .launchIn(viewModelScope)
    }

    /**
     * The screen is in front, for the first time or again. The content language may have changed in
     * Settings while this ViewModel sat under it on the back stack, so read the catalog again. The
     * repository keeps the current language in memory, so this costs nothing when it didn't change.
     */
    fun onShown() {
        loadCatalog()
        viewModelScope.launch { showGames(_state.value.filter) }
    }

    private fun loadCatalog() =
        viewModelScope.launch {
            val categories = getCategories()
            val options = getFilterOptions()
            _state.update { it.copy(categories = categories, filterOptions = options) }
        }

    private suspend fun showGames(filter: GameFilter) {
        val games = filterGames(filter)
        _state.update { if (it.filter == filter) it.copy(loading = false, games = games) else it }
    }

    fun onQueryChange(query: String) = updateFilter { it.copy(query = query) }

    fun onPlaceSelected(place: Place?) = updateFilter { it.copy(place = place) }

    fun onYoungestPlayerSelected(youngest: YoungestPlayer?) = updateFilter { it.copy(youngestPlayer = youngest) }

    fun onGroupSizeSelected(size: GroupSize?) = updateFilter { it.copy(groupSize = size) }

    fun onNoMaterialsToggled() = updateFilter { it.copy(noMaterialsOnly = !it.noMaterialsOnly) }

    fun onClearFilters() = updateFilter { GameFilter() }

    fun onSurpriseMe() {
        viewModelScope.launch {
            val pick = pickRandomGame(_state.value.filter)
            _state.update { it.copy(openGameId = pick?.id, noMatchForSurprise = pick == null) }
        }
    }

    fun onNavigated() = _state.update { it.copy(openGameId = null, noMatchForSurprise = false) }

    private fun updateFilter(change: (GameFilter) -> GameFilter) = _state.update { it.copy(filter = change(it.filter)) }
}
