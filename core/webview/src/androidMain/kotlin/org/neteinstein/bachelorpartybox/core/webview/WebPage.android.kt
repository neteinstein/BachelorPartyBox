package org.neteinstein.bachelorpartybox.core.webview

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

actual val drawsOwnChrome: Boolean = false

private class ReloadState(
    var key: Int,
)

/** The file-chooser callback the page is waiting on (an `<input type="file">`, e.g. "Import from file"). */
private class PendingFileChooser(
    var callback: ValueCallback<Array<Uri>>? = null,
) {
    fun deliver(result: Array<Uri>?) {
        callback?.onReceiveValue(result)
        callback = null
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
actual fun WebPage(
    url: String,
    reloadKey: Int,
    labels: WebPageLabels,
    onLoadingChange: (Boolean) -> Unit,
    onError: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier,
) {
    val loading by rememberUpdatedState(onLoadingChange)
    val error by rememberUpdatedState(onError)
    val reload = remember { ReloadState(reloadKey) }
    val pending = remember { PendingFileChooser() }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            pending.deliver(uri?.let { arrayOf(it) })
        }
    val home = remember(url) { Uri.parse(url).host }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                settings.javaScriptEnabled = true
                // The tools keep the user's data (e.g. Quites' group and expenses) in localStorage.
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                overScrollMode = WebView.OVER_SCROLL_NEVER
                webChromeClient =
                    object : WebChromeClient() {
                        override fun onShowFileChooser(
                            view: WebView,
                            callback: ValueCallback<Array<Uri>>,
                            params: FileChooserParams,
                        ): Boolean {
                            pending.deliver(null)
                            pending.callback = callback
                            // accept="" may hold extensions (".json") rather than MIME types: GetContent needs a MIME type.
                            val type = params.acceptTypes.firstOrNull { it.contains('/') } ?: "*/*"
                            return try {
                                picker.launch(type)
                                true
                            } catch (_: ActivityNotFoundException) {
                                pending.callback = null
                                false
                            }
                        }
                    }
                webViewClient =
                    object : WebViewClient() {
                        // Links that leave the tool's site (its source code, a donation page) open in the browser.
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest,
                        ): Boolean {
                            val target = request.url
                            if (!request.isForMainFrame || target.host == home) return false
                            return try {
                                view.context.startActivity(Intent(Intent.ACTION_VIEW, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                true
                            } catch (_: ActivityNotFoundException) {
                                false
                            }
                        }

                        override fun onPageStarted(
                            view: WebView,
                            url: String?,
                            favicon: Bitmap?,
                        ) = loading(true)

                        override fun onPageFinished(
                            view: WebView,
                            url: String?,
                        ) = loading(false)

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            err: WebResourceError,
                        ) {
                            if (request.isForMainFrame) {
                                loading(false)
                                error()
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView,
                            request: WebResourceRequest,
                            errorResponse: WebResourceResponse,
                        ) {
                            if (request.isForMainFrame && errorResponse.statusCode >= 400) {
                                loading(false)
                                error()
                            }
                        }
                    }
                loadUrl(url)
            }
        },
        update = { view ->
            if (reload.key != reloadKey) {
                reload.key = reloadKey
                view.loadUrl(url)
            }
        },
        onRelease = { view ->
            pending.deliver(null)
            view.stopLoading()
            view.destroy()
        },
    )
}
