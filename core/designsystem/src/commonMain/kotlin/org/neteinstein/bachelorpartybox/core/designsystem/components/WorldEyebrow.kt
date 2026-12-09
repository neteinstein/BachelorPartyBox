package org.neteinstein.bachelorpartybox.core.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World

/** The small spaced-out capitals over a title on a world's night surface ("IN PERSON", "DIGITAL"). */
@Composable
fun WorldEyebrow(
    text: String,
    world: World,
    modifier: Modifier = Modifier,
) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
        color = BachelorPartyBoxTheme.world(world).highlight,
        modifier = modifier,
    )
}
