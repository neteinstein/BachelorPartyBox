package org.neteinstein.bachelorpartybox.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.painterResource
import org.neteinstein.bachelorpartybox.core.designsystem.resources.Res
import org.neteinstein.bachelorpartybox.core.designsystem.resources.app_mark

/**
 * The app icon (a beer mug with an engagement ring bobbing in the foam), for branding inside the app.
 * Same drawing as the launcher icon, with rounded corners: both come from `scripts/app_icon/pint_and_ring.py`.
 */
@Composable
fun AppMark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Image(painterResource(Res.drawable.app_mark), contentDescription, modifier)
}
