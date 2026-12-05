package org.neteinstein.bachelorpartybox.feature.virtual.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.neteinstein.bachelorpartybox.core.designsystem.components.PressableCard
import org.neteinstein.bachelorpartybox.core.designsystem.components.StatPill
import org.neteinstein.bachelorpartybox.core.designsystem.motion.sharedElementIfAvailable
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.VirtualTool
import org.neteinstein.bachelorpartybox.feature.virtual.resources.Res
import org.neteinstein.bachelorpartybox.feature.virtual.resources.language_en
import org.neteinstein.bachelorpartybox.feature.virtual.resources.language_pt
import org.neteinstein.bachelorpartybox.feature.virtual.resources.made_by
import org.neteinstein.bachelorpartybox.feature.virtual.resources.open_tool
import org.neteinstein.bachelorpartybox.feature.virtual.resources.page_language

fun toolIconKey(id: String) = "virtual-icon-$id"

@Composable
fun VirtualToolCard(
    tool: VirtualTool,
    language: AppLanguage,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BachelorPartyBoxTheme.world(World.VIRTUAL)
    PressableCard(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ToolIcon(
                    tool.emoji,
                    Modifier
                        .size(76.dp)
                        .shadow(14.dp, MaterialTheme.shapes.medium, ambientColor = colors.glow, spotColor = colors.glow)
                        .sharedElementIfAvailable(toolIconKey(tool.id)),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tool.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        stringResource(Res.string.made_by, tool.author),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(tool.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (tool.isForeignTo(language)) {
                val pageLanguage = tool.pageLanguages.first()
                val name = stringResource(if (pageLanguage == AppLanguage.PT) Res.string.language_pt else Res.string.language_en)
                StatPill("🗣️", stringResource(Res.string.page_language, name), maxLines = 2)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.background(colors.gradient, CircleShape).padding(start = 22.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(Res.string.open_tool), style = MaterialTheme.typography.labelLarge, color = colors.onAccent)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.onAccent)
                    }
                }
            }
        }
    }
}
