package org.neteinstein.bachelorpartybox.feature.virtual.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World

/** A tool's emoji on the Virtual gradient: no third-party artwork is bundled, so it renders offline. */
@Composable
fun ToolIcon(
    emoji: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.clip(MaterialTheme.shapes.medium).background(BachelorPartyBoxTheme.world(World.VIRTUAL).gradient),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, style = MaterialTheme.typography.displaySmall)
    }
}
