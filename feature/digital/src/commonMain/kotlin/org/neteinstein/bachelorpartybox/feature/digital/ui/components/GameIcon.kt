package org.neteinstein.bachelorpartybox.feature.digital.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.feature.digital.resources.Res
import org.neteinstein.bachelorpartybox.feature.digital.resources.icon_moral_hazard
import org.neteinstein.bachelorpartybox.feature.digital.resources.icon_quites

// The apps the app ships with, by id. An app added on the site later loads its icon from the feed.
private val icons: Map<String, DrawableResource> =
    mapOf(
        "moral-hazard" to Res.drawable.icon_moral_hazard,
        "quites" to Res.drawable.icon_quites,
    )

/**
 * The web app's own icon. The site's copy ([iconUrl]) is drawn over the bundled one, so the apps
 * the app shipped with still show theirs offline. An app added on the site later has no bundled
 * icon: until its icon loads it shows a play mark on the digital world's night surface.
 */
@Composable
fun GameIcon(
    iconKey: String,
    iconUrl: String?,
    modifier: Modifier = Modifier,
) {
    val bundled = icons[iconKey]
    Box(modifier.clip(MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
        if (bundled != null) {
            Image(
                painter = painterResource(bundled),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val colors = BachelorPartyBoxTheme.world(World.DIGITAL)
            Box(Modifier.fillMaxSize().background(colors.night), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = colors.highlight,
                    modifier = Modifier.fillMaxWidth(0.5f),
                )
            }
        }
        if (iconUrl != null) {
            AsyncImage(
                model = iconUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
