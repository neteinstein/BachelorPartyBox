package org.neteinstein.bachelorpartybox.core.webview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Shows a web page (a Virtual tool such as Quites) inside the app. This is the one place the app
 * genuinely needs platform code: Android uses android.webkit.WebView, iOS uses WKWebView, and the
 * web build lays an <iframe> over the Compose canvas (the pages send no X-Frame-Options, so
 * framing is allowed). JavaScript and DOM storage are on: the tools keep their data in the
 * browser's localStorage, so without it the user's work would be lost.
 *
 * @param reloadKey change it to reload the page (e.g. after a "Retry").
 * @param onLoadingChange true while the main document loads.
 * @param onError the main document failed to load (offline, DNS, HTTP error).
 * @param onClose only used where the web view draws its own chrome ([drawsOwnChrome]).
 */
@Composable
expect fun WebPage(
    url: String,
    reloadKey: Int,
    labels: WebPageLabels,
    onLoadingChange: (Boolean) -> Unit,
    onError: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
)

/** User-visible strings for chrome the platform view may draw itself (web overlay). */
data class WebPageLabels(
    val close: String,
    val openInNewTab: String,
)

/**
 * True where the page covers the Compose UI completely (web: an HTML overlay above the canvas),
 * so the caller's own close button would be unreachable and the platform draws one instead.
 */
expect val drawsOwnChrome: Boolean

