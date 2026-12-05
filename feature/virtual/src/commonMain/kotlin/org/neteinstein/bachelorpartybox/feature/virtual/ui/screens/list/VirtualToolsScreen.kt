package org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.neteinstein.bachelorpartybox.core.designsystem.components.WorldHeader
import org.neteinstein.bachelorpartybox.core.designsystem.components.fullBleed
import org.neteinstein.bachelorpartybox.core.designsystem.components.staggeredEntrance
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.VirtualTool
import org.neteinstein.bachelorpartybox.feature.virtual.resources.Res
import org.neteinstein.bachelorpartybox.feature.virtual.resources.back
import org.neteinstein.bachelorpartybox.feature.virtual.resources.credit
import org.neteinstein.bachelorpartybox.feature.virtual.resources.virtual_eyebrow
import org.neteinstein.bachelorpartybox.feature.virtual.resources.virtual_subtitle
import org.neteinstein.bachelorpartybox.feature.virtual.resources.virtual_title
import org.neteinstein.bachelorpartybox.feature.virtual.ui.components.VirtualToolCard

private val GridPadding = 16.dp

/** The Virtual section: web apps (tools, not games) that open in the app's web view. */
@Composable
fun VirtualToolsScreen(
    onBack: () -> Unit,
    onOpenTool: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VirtualToolsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    VirtualToolsContent(state, onBack, onOpenTool, modifier = modifier)
}

@Composable
fun VirtualToolsContent(
    state: VirtualToolsUiState,
    onBack: () -> Unit,
    onOpenTool: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, contentWindowInsets = WindowInsets(0)) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(340.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = GridPadding, end = GridPadding, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                WorldHeader(
                    world = World.VIRTUAL,
                    eyebrow = stringResource(Res.string.virtual_eyebrow),
                    title = stringResource(Res.string.virtual_title),
                    subtitle = stringResource(Res.string.virtual_subtitle),
                    onBack = onBack,
                    backLabel = stringResource(Res.string.back),
                    modifier = Modifier.fullBleed(GridPadding),
                )
            }
            itemsIndexed(state.tools, key = { _, t -> t.id }) { i, tool ->
                VirtualToolCard(
                    tool = tool,
                    language = state.language,
                    onOpen = { onOpenTool(tool.id) },
                    modifier = Modifier.staggeredEntrance(i),
                )
            }
            if (!state.loading) {
                item(key = "credit", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        stringResource(Res.string.credit),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 16.dp).navigationBarsPadding(),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun VirtualToolsPreview() {
    BachelorPartyBoxTheme {
        VirtualToolsContent(
            state =
                VirtualToolsUiState(
                    loading = false,
                    tools =
                        listOf(
                            VirtualTool(
                                id = "quites",
                                title = "Quites",
                                description = "Split expenses with friends and find out who pays whom.",
                                url = "https://tnbahia.github.io/quites/",
                                emoji = "🧾",
                                author = "Tiago Bahia",
                                pageLanguages = setOf(AppLanguage.PT),
                            ),
                        ),
                    language = AppLanguage.EN,
                ),
            onBack = {},
            onOpenTool = {},
        )
    }
}
