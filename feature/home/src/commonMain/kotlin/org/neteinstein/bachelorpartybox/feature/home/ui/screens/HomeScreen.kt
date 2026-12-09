package org.neteinstein.bachelorpartybox.feature.home.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.neteinstein.bachelorpartybox.core.designsystem.components.AppMark
import org.neteinstein.bachelorpartybox.core.designsystem.components.staggeredEntrance
import org.neteinstein.bachelorpartybox.core.designsystem.motion.sharedBoundsIfAvailable
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.feature.home.domain.PlayCounts
import org.neteinstein.bachelorpartybox.feature.home.resources.Res
import org.neteinstein.bachelorpartybox.feature.home.resources.app_name
import org.neteinstein.bachelorpartybox.feature.home.resources.digital_body
import org.neteinstein.bachelorpartybox.feature.home.resources.digital_eyebrow
import org.neteinstein.bachelorpartybox.feature.home.resources.digital_title
import org.neteinstein.bachelorpartybox.feature.home.resources.greeting
import org.neteinstein.bachelorpartybox.feature.home.resources.ic_dice
import org.neteinstein.bachelorpartybox.feature.home.resources.ic_phone
import org.neteinstein.bachelorpartybox.feature.home.resources.inperson_body
import org.neteinstein.bachelorpartybox.feature.home.resources.inperson_eyebrow
import org.neteinstein.bachelorpartybox.feature.home.resources.inperson_title
import org.neteinstein.bachelorpartybox.feature.home.resources.settings
import org.neteinstein.bachelorpartybox.feature.home.resources.tagline
import org.neteinstein.bachelorpartybox.feature.home.ui.components.WorldChoiceCard

/** Same keys as the section headers (feature:inperson / feature:digital) — the card grows into them. */
const val IN_PERSON_WORLD_KEY = "world-IN_PERSON"
const val DIGITAL_WORLD_KEY = "world-DIGITAL"

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onOpenInPerson: () -> Unit,
    onOpenDigital: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(state, onOpenSettings, onOpenInPerson, onOpenDigital, modifier)
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    onOpenInPerson: () -> Unit,
    onOpenDigital: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            val sideBySide = maxWidth > maxHeight || maxWidth >= 720.dp
            Column(
                Modifier.widthIn(max = 1100.dp).fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    AppMark(Modifier.padding(end = 10.dp).size(36.dp))
                    Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = onOpenSettings,
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(Res.string.settings))
                    }
                }
                Column(Modifier.staggeredEntrance(0)) {
                    Text(stringResource(Res.string.greeting), style = MaterialTheme.typography.displaySmall)
                    Text(
                        stringResource(Res.string.tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val inPerson: @Composable (Modifier) -> Unit = { m ->
                    WorldChoiceCard(
                        world = World.IN_PERSON,
                        icon = painterResource(Res.drawable.ic_dice),
                        eyebrow = stringResource(Res.string.inperson_eyebrow),
                        title = stringResource(Res.string.inperson_title),
                        body = state.counts?.let { stringResource(Res.string.inperson_body, it.inPerson) },
                        onClick = onOpenInPerson,
                        modifier = m.sharedBoundsIfAvailable(IN_PERSON_WORLD_KEY).staggeredEntrance(1),
                    )
                }
                val digital: @Composable (Modifier) -> Unit = { m ->
                    WorldChoiceCard(
                        world = World.DIGITAL,
                        icon = painterResource(Res.drawable.ic_phone),
                        eyebrow = stringResource(Res.string.digital_eyebrow),
                        title = stringResource(Res.string.digital_title),
                        body = state.counts?.let { pluralStringResource(Res.plurals.digital_body, it.digital, it.digital) },
                        onClick = onOpenDigital,
                        modifier = m.sharedBoundsIfAvailable(DIGITAL_WORLD_KEY).staggeredEntrance(2),
                    )
                }
                if (sideBySide) {
                    Row(Modifier.weight(1f).fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        inPerson(Modifier.weight(1f).fillMaxSize())
                        digital(Modifier.weight(1f).fillMaxSize())
                    }
                } else {
                    Column(Modifier.weight(1f).fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        inPerson(Modifier.weight(1f).fillMaxWidth())
                        digital(Modifier.weight(1f).fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomePreview() {
    BachelorPartyBoxTheme {
        HomeContent(HomeUiState(PlayCounts(39, 1)), {}, {}, {})
    }
}
