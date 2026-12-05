package org.neteinstein.bachelorpartybox.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World

/**
 * A compact, tappable card in another [World]'s colours that leads to that section, e.g. the
 * Virtual tools from the in-person start screen.
 */
@Composable
fun WorldBanner(
    world: World,
    emoji: String,
    eyebrow: String,
    title: String,
    body: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BachelorPartyBoxTheme.world(world)
    PressableCard(onClick = onClick, modifier = modifier.fillMaxWidth(), color = Color.Transparent, shadowElevation = 0.dp) {
        Box(Modifier.matchParentSize().background(colors.gradient)) {
            WorldDecoration(world, intensity = 0.7f)
        }
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(48.dp).background(Color.White.copy(alpha = 0.22f), CircleShape), contentAlignment = Alignment.Center) {
                Text(emoji, style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelMedium, color = colors.onAccent.copy(alpha = 0.85f))
                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onAccent)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onAccent.copy(alpha = 0.9f))
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.onAccent)
        }
    }
}
