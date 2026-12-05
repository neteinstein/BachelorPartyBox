package org.neteinstein.bachelorpartybox.feature.inperson.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.neteinstein.bachelorpartybox.core.designsystem.components.PressableCard
import org.neteinstein.bachelorpartybox.core.designsystem.components.RemoteImage
import org.neteinstein.bachelorpartybox.core.designsystem.components.StatPill
import org.neteinstein.bachelorpartybox.core.designsystem.motion.sharedElementIfAvailable
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.model.InPersonGame

/** Placeholder behind a game illustration: the world gradient, softened. */
@Composable
internal fun gamePlaceholderBrush(): Brush {
    val w = BachelorPartyBoxTheme.world(World.IN_PERSON)
    return Brush.linearGradient(listOf(w.start.copy(alpha = 0.28f), w.end.copy(alpha = 0.4f)))
}

internal fun gameImageKey(id: String) = "game-image-$id"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameCard(
    game: InPersonGame,
    emoji: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PressableCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column {
            RemoteImage(
                url = game.imageUrl,
                placeholderEmoji = emoji,
                contentDescription = null,
                placeholder = gamePlaceholderBrush(),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1024f / 740f)
                        .sharedElementIfAvailable(gameImageKey(game.id))
                        .clip(MaterialTheme.shapes.large),
            )
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(game.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatPill("👥", game.group)
                    StatPill("🎂", game.age)
                    StatPill("⏱", game.duration)
                }
            }
        }
    }
}
