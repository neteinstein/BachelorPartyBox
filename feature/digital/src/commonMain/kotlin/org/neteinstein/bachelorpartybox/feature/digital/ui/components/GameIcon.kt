package org.neteinstein.bachelorpartybox.feature.digital.ui.components

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.neteinstein.bachelorpartybox.feature.digital.resources.Res
import org.neteinstein.bachelorpartybox.feature.digital.resources.icon_moral_hazard
import org.neteinstein.bachelorpartybox.feature.digital.resources.icon_quites

// One icon per catalog entry: add each new web app's here.
private val icons: Map<String, DrawableResource> =
    mapOf(
        "moral-hazard" to Res.drawable.icon_moral_hazard,
        "quites" to Res.drawable.icon_quites,
    )

private fun iconFor(key: String): DrawableResource = icons[key] ?: Res.drawable.icon_quites

/** The web app's own icon, bundled so the list renders offline. */
@Composable
fun GameIcon(
    iconKey: String,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(iconFor(iconKey)),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(MaterialTheme.shapes.medium),
    )
}
