package com.example.ui.components

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.TabItem
import java.io.ByteArrayInputStream

private val AD_TRACKER_DOMAINS = listOf(
    "google-analytics.com",
    "doubleclick.net",
    "adservice.google.com",
    "pagead2.googlesyndication.com",
    "amazon-adsystem.com",
    "facebook.net/tr",
    "taboola.com",
    "outbrain.com",
    "scorecardresearch.com",
    "quantserve.com",
    "pubmatic.com",
    "rubiconproject.com",
    "criteo.com",
    "adnxs.com",
    "media.net",
    "popads.net"
)

private const val DESKTOP_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"

@Composable
fun WebViewContainer(
    tab: TabItem,
    adBlockerEnabled: Boolean = true,
    forceWebDarkMode: Boolean = false,
    onPageStarted: (String) -> Unit,
    onPageFinished: (String, String?, Boolean, Boolean) -> Unit,
    onProgressChanged: (Float) -> Unit,
    onDownloadTriggered: (fileName: String, url: String, fileSize: Long, mimeType: String?) -> Unit,
    onTrackerBlocked: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isInitialSetup by remember { mutableStateOf(true) }

    val webView = remember(tab.id) {
        WebView(context).apply {
            setupWebViewSettings(this, tab.isDesktopSite)
        }
    }

    DisposableEffect(tab.id) {
        onDispose {
            webView.destroy()
        }
    }

    LaunchedEffect(tab.isDesktopSite) {
        if (!isInitialSetup) {
            if (tab.isDesktopSite) {
                webView.settings.userAgentString = DESKTOP_USER_AGENT
                webView.settings.useWideViewPort = true
                webView.settings.loadWithOverviewMode = true
            } else {
                webView.settings.userAgentString = null
                webView.settings.useWideViewPort = true
                webView.settings.loadWithOverviewMode = true
            }
            webView.reload()
        } else {
            isInitialSetup = false
        }
    }

    LaunchedEffect(tab.url) {
        if (webView.url != tab.url) {
            webView.loadUrl(tab.url)
        }
    }

    AndroidView(
        factory = {
            webView.apply {
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        url?.let { onPageStarted(it) }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        url?.let {
                            onPageFinished(it, view?.title, view?.canGoBack() ?: false, view?.canGoForward() ?: false)
                        }
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        if (adBlockerEnabled && request != null) {
                            val host = request.url.host?.lowercase() ?: ""
                            if (AD_TRACKER_DOMAINS.any { domain -> host.contains(domain) }) {
                                onTrackerBlocked()
                                return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
                            }
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                        if (url == null) return false
                        if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("about:")) {
                            return false
                        }
                        return try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            true
                        }
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        super.onProgressChanged(view, newProgress)
                        onProgressChanged(newProgress / 100f)
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        super.onReceivedTitle(view, title)
                        view?.url?.let { currentUrl ->
                            onPageFinished(currentUrl, title, view.canGoBack(), view.canGoForward())
                        }
                    }
                }

                setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
                    val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
                    try {
                        val request = DownloadManager.Request(Uri.parse(url)).apply {
                            setMimeType(mimetype)
                            addRequestHeader("User-Agent", userAgent)
                            setDescription("Downloading file via Claude Browser...")
                            setTitle(fileName)
                            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                        }
                        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        downloadManager.enqueue(request)
                        Toast.makeText(context, "Download started: $fileName", Toast.LENGTH_SHORT).show()

                        onDownloadTriggered(fileName, url, contentLength, mimetype)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Download failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        },
        update = {
            // Updated when re-composed
        },
        modifier = modifier.fillMaxSize()
    )
}

private fun setupWebViewSettings(webView: WebView, isDesktop: Boolean) {
    webView.setBackgroundColor(android.graphics.Color.parseColor("#0F172A"))

    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        useWideViewPort = true
        loadWithOverviewMode = true
        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false
        allowFileAccess = false
        allowContentAccess = true
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        if (isDesktop) {
            userAgentString = DESKTOP_USER_AGENT
        }
    }

    CookieManager.getInstance().setAcceptCookie(true)
    CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
}
