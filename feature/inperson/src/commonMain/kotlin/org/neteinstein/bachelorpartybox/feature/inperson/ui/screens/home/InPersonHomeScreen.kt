package org.neteinstein.bachelorpartybox.feature.inperson.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.neteinstein.bachelorpartybox.core.designsystem.components.EmptyState
import org.neteinstein.bachelorpartybox.core.designsystem.components.WorldBanner
import org.neteinstein.bachelorpartybox.core.designsystem.components.WorldHeader
import org.neteinstein.bachelorpartybox.core.designsystem.components.fullBleed
import org.neteinstein.bachelorpartybox.core.designsystem.components.staggeredEntrance
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.model.Category
import org.neteinstein.bachelorpartybox.core.model.FilterOptions
import org.neteinstein.bachelorpartybox.core.model.GroupSize
import org.neteinstein.bachelorpartybox.core.model.Place
import org.neteinstein.bachelorpartybox.core.model.YoungestPlayer
import org.neteinstein.bachelorpartybox.feature.inperson.resources.Res
import org.neteinstein.bachelorpartybox.feature.inperson.resources.app_name
import org.neteinstein.bachelorpartybox.feature.inperson.resources.empty_body
import org.neteinstein.bachelorpartybox.feature.inperson.resources.empty_title
import org.neteinstein.bachelorpartybox.feature.inperson.resources.filters_clear
import org.neteinstein.bachelorpartybox.feature.inperson.resources.home_subtitle
import org.neteinstein.bachelorpartybox.feature.inperson.resources.home_title
import org.neteinstein.bachelorpartybox.feature.inperson.resources.results_count
import org.neteinstein.bachelorpartybox.feature.inperson.resources.search_clear
import org.neteinstein.bachelorpartybox.feature.inperson.resources.search_hint
import org.neteinstein.bachelorpartybox.feature.inperson.resources.settings
import org.neteinstein.bachelorpartybox.feature.inperson.resources.surprise_me
import org.neteinstein.bachelorpartybox.feature.inperson.resources.surprise_none
import org.neteinstein.bachelorpartybox.feature.inperson.resources.virtual_banner_body
import org.neteinstein.bachelorpartybox.feature.inperson.resources.virtual_banner_eyebrow
import org.neteinstein.bachelorpartybox.feature.inperson.resources.virtual_banner_title
import org.neteinstein.bachelorpartybox.feature.inperson.ui.components.FilterActions
import org.neteinstein.bachelorpartybox.feature.inperson.ui.components.FilterBar
import org.neteinstein.bachelorpartybox.feature.inperson.ui.components.GameCard
import org.neteinstein.bachelorpartybox.feature.inperson.ui.components.SearchField
import org.neteinstein.bachelorpartybox.feature.inperson.ui.components.SurpriseButton

private val GridPadding = 16.dp

/** The app's start screen: every game in the box, with search, filter chips and "Surprise me". */
@Composable
fun InPersonHomeScreen(
    onOpenSettings: () -> Unit,
    onOpenGame: (String) -> Unit,
    onOpenVirtual: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InPersonHomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Also on the way back from Settings, where the content language may have changed.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onShown() }
    val openGame by rememberUpdatedState(onOpenGame)
    LaunchedEffect(state.openGameId) {
        state.openGameId?.let {
            openGame(it)
            viewModel.onNavigated()
        }
    }
    InPersonHomeContent(
        state = state,
        onOpenSettings = onOpenSettings,
        onOpenGame = onOpenGame,
        onOpenVirtual = onOpenVirtual,
        onQueryChange = viewModel::onQueryChange,
        filterActions =
            FilterActions(
                onPlace = viewModel::onPlaceSelected,
                onYoungest = viewModel::onYoungestPlayerSelected,
                onGroupSize = viewModel::onGroupSizeSelected,
                onNoMaterials = viewModel::onNoMaterialsToggled,
                onClear = viewModel::onClearFilters,
            ),
        onSurpriseMe = viewModel::onSurpriseMe,
        onDismissSurpriseMessage = viewModel::onNavigated,
        modifier = modifier,
    )
}

@Composable
fun InPersonHomeContent(
    state: InPersonHomeUiState,
    onOpenSettings: () -> Unit,
    onOpenGame: (String) -> Unit,
    onOpenVirtual: () -> Unit,
    onQueryChange: (String) -> Unit,
    filterActions: FilterActions,
    onSurpriseMe: () -> Unit,
    onDismissSurpriseMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val dismissSurpriseMessage by rememberUpdatedState(onDismissSurpriseMessage)
    LaunchedEffect(state.noMatchForSurprise) {
        if (state.noMatchForSurprise) {
            dismissSurpriseMessage()
            snackbar.showSnackbar(getString(Res.string.surprise_none))
        }
    }
    val emojiByCategory = remember(state.categories) { state.categories.associate { it.id to it.emoji } }
    val onAccent = BachelorPartyBoxTheme.world(World.IN_PERSON).onAccent
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = { SurpriseButton(stringResource(Res.string.surprise_me), onSurpriseMe) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = GridPadding, end = GridPadding, bottom = 120.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            fullWidth("header") {
                WorldHeader(
                    world = World.IN_PERSON,
                    title = stringResource(Res.string.home_title),
                    subtitle = if (state.totalGames == 0) null else stringResource(Res.string.home_subtitle, state.totalGames),
                    modifier = Modifier.fullBleed(GridPadding),
                    leading = {
                        Text("💍", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            stringResource(Res.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = onAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = onOpenSettings,
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier.padding(start = 8.dp).size(44.dp),
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = stringResource(Res.string.settings), tint = onAccent)
                        }
                    },
                ) {
                    SearchField(
                        query = state.filter.query,
                        hint = stringResource(Res.string.search_hint),
                        clearLabel = stringResource(Res.string.search_clear),
                        onQueryChange = onQueryChange,
                        modifier = Modifier.padding(top = 12.dp, end = 8.dp),
                    )
                }
            }
            if (!state.filterOptions.isEmpty) {
                fullWidth("filters") {
                    FilterBar(
                        filter = state.filter,
                        options = state.filterOptions,
                        actions = filterActions,
                        modifier = Modifier.fullBleed(GridPadding),
                        contentPadding = PaddingValues(horizontal = GridPadding),
                    )
                }
            }
            // The way into the Virtual section (Quites, to split the bill). Hidden while searching or
            // filtering, so it never pushes the results down.
            if (!state.filter.isActive) {
                fullWidth("virtual") {
                    WorldBanner(
                        world = World.VIRTUAL,
                        emoji = "🧾",
                        eyebrow = stringResource(Res.string.virtual_banner_eyebrow),
                        title = stringResource(Res.string.virtual_banner_title),
                        body = stringResource(Res.string.virtual_banner_body),
                        onClick = onOpenVirtual,
                    )
                }
            }
            if (state.filter.isActive) {
                fullWidth("count") {
                    AnimatedContent(state.games.size, label = "count") { n ->
                        Text(
                            stringResource(Res.string.results_count, n),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (!state.loading && state.games.isEmpty()) {
                fullWidth("empty") {
                    EmptyState(
                        emoji = "🔍",
                        title = stringResource(Res.string.empty_title),
                        body = stringResource(Res.string.empty_body),
                        actionLabel = stringResource(Res.string.filters_clear),
                        onAction = {
                            onQueryChange("")
                            filterActions.onClear()
                        },
                    )
                }
            }
            itemsIndexed(state.games, key = { _, g -> g.id }) { i, game ->
                GameCard(
                    game = game,
                    emoji = emojiByCategory[game.categoryId].orEmpty(),
                    onClick = { onOpenGame(game.id) },
                    modifier = Modifier.animateItem().staggeredEntrance(i),
                )
            }
        }
    }
}

private fun LazyGridScope.fullWidth(
    key: String,
    content: @Composable () -> Unit,
) = item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }

@Preview
@Composable
private fun InPersonHomePreview() {
    BachelorPartyBoxTheme {
        InPersonHomeContent(
            state =
                InPersonHomeUiState(
                    loading = false,
                    categories = listOf(Category("bachelor-olympics", "💍", "Bachelor Parties", "Bachelor parties", "", 39)),
                    filterOptions =
                        FilterOptions(
                            places = Place.entries,
                            youngestPlayers = listOf(YoungestPlayer.AGE_12, YoungestPlayer.AGE_16),
                            groupSizes = GroupSize.entries,
                        ),
                ),
            onOpenSettings = {},
            onOpenGame = {},
            onOpenVirtual = {},
            onQueryChange = {},
            filterActions = FilterActions({}, {}, {}, {}, {}),
            onSurpriseMe = {},
            onDismissSurpriseMessage = {},
        )
    }
}
