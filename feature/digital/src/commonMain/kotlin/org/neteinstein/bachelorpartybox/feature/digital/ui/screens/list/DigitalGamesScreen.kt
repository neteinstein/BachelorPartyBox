package org.neteinstein.bachelorpartybox.feature.digital.ui.screens.list

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import org.neteinstein.bachelorpartybox.core.designsystem.motion.sharedBoundsIfAvailable
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.model.DigitalGame
import org.neteinstein.bachelorpartybox.core.model.DigitalSection
import org.neteinstein.bachelorpartybox.feature.digital.resources.Res
import org.neteinstein.bachelorpartybox.feature.digital.resources.back
import org.neteinstein.bachelorpartybox.feature.digital.resources.credit
import org.neteinstein.bachelorpartybox.feature.digital.resources.digital_eyebrow
import org.neteinstein.bachelorpartybox.feature.digital.resources.digital_subtitle
import org.neteinstein.bachelorpartybox.feature.digital.resources.digital_title
import org.neteinstein.bachelorpartybox.feature.digital.resources.section_games
import org.neteinstein.bachelorpartybox.feature.digital.resources.section_helpers
import org.neteinstein.bachelorpartybox.feature.digital.ui.components.DigitalGameCard
import org.neteinstein.bachelorpartybox.feature.digital.ui.components.UniformCardGrid
import org.neteinstein.bachelorpartybox.feature.digital.ui.components.fullSpan

/** Same key as the Digital card on the start screen (feature:home): the card grows into this header. */
const val DIGITAL_WORLD_KEY = "world-DIGITAL"

private val GridPadding = 16.dp

/** The Digital tab: web games and helpers for the party, each opened in the in-app web view. */
@Composable
fun DigitalGamesScreen(
    onPlay: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    viewModel: DigitalGamesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DigitalGamesContent(state, onPlay, modifier = modifier, onBack = onBack)
}

@Composable
fun DigitalGamesContent(
    state: DigitalGamesUiState,
    onPlay: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Scaffold(modifier = modifier, contentWindowInsets = WindowInsets(0)) { padding ->
        UniformCardGrid(
            minCellWidth = 340.dp,
            spacing = 16.dp,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(start = GridPadding, end = GridPadding, bottom = 32.dp),
        ) {
            WorldHeader(
                world = World.DIGITAL,
                eyebrow = stringResource(Res.string.digital_eyebrow),
                title = stringResource(Res.string.digital_title),
                subtitle = stringResource(Res.string.digital_subtitle),
                onBack = onBack,
                backLabel = stringResource(Res.string.back),
                modifier = Modifier.fullSpan().fullBleed(GridPadding).sharedBoundsIfAvailable(DIGITAL_WORLD_KEY),
            )
            var index = 0
            state.sections.forEach { (section, games) ->
                key("section-$section") {
                    Text(
                        stringResource(
                            when (section) {
                                DigitalSection.GAMES -> Res.string.section_games
                                DigitalSection.HELPERS -> Res.string.section_helpers
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fullSpan().padding(top = 8.dp),
                    )
                }
                games.forEach { game ->
                    val order = index++
                    key(game.id) {
                        DigitalGameCard(
                            game = game,
                            onPlay = { onPlay(game.id) },
                            modifier = Modifier.staggeredEntrance(order),
                        )
                    }
                }
            }
            Text(
                stringResource(Res.string.credit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fullSpan().padding(vertical = 16.dp).navigationBarsPadding(),
            )
        }
    }
}

@Preview
@Composable
private fun DigitalGamesPreview() {
    BachelorPartyBoxTheme {
        DigitalGamesContent(
            state =
                DigitalGamesUiState(
                    loading = false,
                    sections =
                        listOf(
                            DigitalSection.HELPERS to
                                listOf(
                                    DigitalGame(
                                        "quites",
                                        "Quites",
                                        "Be wise when splitting bills.",
                                        "https://tnbahia.github.io/quites/",
                                        DigitalSection.HELPERS,
                                        null,
                                        null,
                                        "quites",
                                        author = "Tiago Bahia",
                                    ),
                                ),
                        ),
                ),
            onPlay = {},
        )
    }
}
