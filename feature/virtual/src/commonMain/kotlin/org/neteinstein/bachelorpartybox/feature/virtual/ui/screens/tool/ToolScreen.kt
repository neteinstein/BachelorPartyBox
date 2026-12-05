package org.neteinstein.bachelorpartybox.feature.virtual.ui.screens.tool

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.neteinstein.bachelorpartybox.core.designsystem.components.EmptyState
import org.neteinstein.bachelorpartybox.core.designsystem.components.WorldDecoration
import org.neteinstein.bachelorpartybox.core.designsystem.motion.sharedElementIfAvailable
import org.neteinstein.bachelorpartybox.core.designsystem.theme.BachelorPartyBoxTheme
import org.neteinstein.bachelorpartybox.core.designsystem.theme.World
import org.neteinstein.bachelorpartybox.core.model.AppLanguage
import org.neteinstein.bachelorpartybox.core.model.VirtualTool
import org.neteinstein.bachelorpartybox.core.webview.WebPage
import org.neteinstein.bachelorpartybox.core.webview.WebPageLabels
import org.neteinstein.bachelorpartybox.core.webview.drawsOwnChrome
import org.neteinstein.bachelorpartybox.feature.virtual.resources.Res
import org.neteinstein.bachelorpartybox.feature.virtual.resources.back
import org.neteinstein.bachelorpartybox.feature.virtual.resources.close
import org.neteinstein.bachelorpartybox.feature.virtual.resources.error_body
import org.neteinstein.bachelorpartybox.feature.virtual.resources.error_title
import org.neteinstein.bachelorpartybox.feature.virtual.resources.loading_tool
import org.neteinstein.bachelorpartybox.feature.virtual.resources.not_found_title
import org.neteinstein.bachelorpartybox.feature.virtual.resources.open_in_browser
import org.neteinstein.bachelorpartybox.feature.virtual.resources.open_in_new_tab
import org.neteinstein.bachelorpartybox.feature.virtual.resources.retry
import org.neteinstein.bachelorpartybox.feature.virtual.ui.components.ToolIcon
import org.neteinstein.bachelorpartybox.feature.virtual.ui.components.toolIconKey

/** One Virtual tool, its live page hosted in the platform web view. */
@Composable
fun ToolScreen(
    toolId: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ToolViewModel = koinViewModel(key = "tool-$toolId") { parametersOf(toolId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    ToolContent(
        state = state,
        onClose = onClose,
        onOpenInBrowser = { state.tool?.let { uriHandler.openUri(it.url) } },
        onLoadingChange = viewModel::onLoadingChange,
        onError = viewModel::onError,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

/**
 * On Android and iOS a slim top bar sits above the page, with Back (iOS has no system back
 * button) and "Open in browser" (for what an embedded web view can't do, such as saving a file).
 * The web build covers the whole window with its own overlay and draws those buttons itself
 * ([drawsOwnChrome]).
 */
@Composable
fun ToolContent(
    state: ToolUiState,
    onClose: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onLoadingChange: (Boolean) -> Unit,
    onError: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    showTopBar: Boolean = !drawsOwnChrome,
) {
    val labels = WebPageLabels(close = stringResource(Res.string.close), openInNewTab = stringResource(Res.string.open_in_new_tab))
    val tool = state.tool
    // A Surface, not a bare background: it sets the content colour, so text reads in dark mode too.
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (showTopBar) {
                ToolTopBar(title = tool?.title.orEmpty(), onBack = onClose, onOpenInBrowser = onOpenInBrowser.takeIf { tool != null })
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    // The page's inputs must stay above the keyboard and the navigation bar.
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
            ) {
                if (tool != null && !state.error) {
                    WebPage(
                        url = tool.url,
                        reloadKey = state.reloadKey,
                        labels = labels,
                        onLoadingChange = onLoadingChange,
                        onError = onError,
                        onClose = onClose,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                // Qualified: inside the Column, the ColumnScope overload would otherwise be picked.
                androidx.compose.animation.AnimatedVisibility(
                    tool != null && state.pageLoading && !state.error,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    if (tool != null) LoadingCurtain(tool)
                }
                if (state.error || state.notFound) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
                        if (state.notFound) {
                            EmptyState("🧭", stringResource(Res.string.not_found_title), "")
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                EmptyState(
                                    emoji = "📡",
                                    title = stringResource(Res.string.error_title),
                                    body = stringResource(Res.string.error_body),
                                    actionLabel = stringResource(Res.string.retry),
                                    onAction = onRetry,
                                )
                                OutlinedButton(onClick = onClose) { Text(labels.close) }
                            }
                        }
                    }
                }
            }
        }
        // The web overlay brings its own close pill, but only while the page shows.
        if (!showTopBar && (state.error || state.notFound || tool == null)) {
            Row(Modifier.safeDrawingPadding().padding(12.dp)) {
                FilledIconButton(
                    onClick = onClose,
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.45f),
                            contentColor = Color.White,
                        ),
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = labels.close)
                }
            }
        }
    }
}

@Composable
private fun ToolTopBar(
    title: String,
    onBack: () -> Unit,
    onOpenInBrowser: (() -> Unit)?,
) {
    val colors = BachelorPartyBoxTheme.world(World.VIRTUAL)
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.gradient)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onBack,
            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.22f)),
            modifier = Modifier.size(44.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back), tint = colors.onAccent)
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (onOpenInBrowser != null) {
            TextButton(onClick = onOpenInBrowser) {
                Text("↗ " + stringResource(Res.string.open_in_browser), color = colors.onAccent, maxLines = 1)
            }
        }
    }
}

@Composable
private fun LoadingCurtain(tool: VirtualTool) {
    val colors = BachelorPartyBoxTheme.world(World.VIRTUAL)
    Box(Modifier.fillMaxSize().background(colors.verticalGradient), contentAlignment = Alignment.Center) {
        WorldDecoration(World.VIRTUAL)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
                initialValue = 0.92f,
                targetValue = 1.06f,
                animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
                label = "scale",
            )
            ToolIcon(
                tool.emoji,
                Modifier
                    .size(112.dp)
                    .sharedElementIfAvailable(toolIconKey(tool.id))
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    },
            )
            Text(
                stringResource(Res.string.loading_tool, tool.title),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onAccent,
            )
        }
    }
}

@Preview
@Composable
private fun ToolLoadingPreview() {
    BachelorPartyBoxTheme {
        ToolContent(
            state =
                ToolUiState(
                    tool =
                        VirtualTool(
                            id = "quites",
                            title = "Quites",
                            description = "Split expenses with friends and find out who pays whom.",
                            url = "https://tnbahia.github.io/quites/",
                            emoji = "🧾",
                            author = "Tiago Bahia",
                            pageLanguages = setOf(AppLanguage.PT),
                        ),
                ),
            onClose = {},
            onOpenInBrowser = {},
            onLoadingChange = {},
            onError = {},
            onRetry = {},
            showTopBar = true,
        )
    }
}
