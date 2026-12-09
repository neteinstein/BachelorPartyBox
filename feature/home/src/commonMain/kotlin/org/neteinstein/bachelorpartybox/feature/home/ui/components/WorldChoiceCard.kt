package org.neteinstein.bachelorpartybox.feature.home.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import org.neteinstein.bachelorpartybox.core.designsystem.components.PressableCard
import org.neteinstein.bachelorpartybox.core.designsystem.components.WorldDecoration
import org.neteinstein.bachelorpartybox.core.designsystem.components.WorldEyebrow
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World

/** One of the two big choices on the landing screen: a night surface lit by the world's accent. */
@Composable
fun WorldChoiceCard(
    world: World,
    icon: Painter,
    eyebrow: String,
    title: String,
    body: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BachelorPartyBoxTheme.world(world)
    val dark = BachelorPartyBoxTheme.isDark
    PressableCard(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.nightBottom,
        // On the dark background a shadow doesn't show: a hairline edge separates the card instead.
        shadowElevation = if (dark) 0.dp else 6.dp,
        border = if (dark) BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)) else null,
    ) {
        Box(Modifier.fillMaxSize().background(colors.night)) {
            WorldDecoration(world)
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = colors.highlight, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.weight(1f))
                WorldEyebrow(eyebrow, world)
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, style = MaterialTheme.typography.headlineLarge, color = colors.onAccent)
                        if (body != null) {
                            Text(body, style = MaterialTheme.typography.bodyLarge, color = colors.onAccent.copy(alpha = 0.78f))
                        }
                    }
                    Box(
                        Modifier.padding(start = 12.dp).size(52.dp).background(colors.gradient, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.onAccent)
                    }
                }
            }
        }
    }
}
