package com.example.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.NunitoFontFamily

private const val ALLOWED_HOST = "dawateislami.net"

private fun isAllowedHttpsUrl(uri: Uri?): Boolean {
    if (uri == null) return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    val host = uri.host?.lowercase() ?: return false
    return host == ALLOWED_HOST || host.endsWith(".$ALLOWED_HOST")
}

private fun openExternally(context: Context, url: String) {
    val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return
    if (!uri.scheme.equals("https", ignoreCase = true)) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }.onFailure {
        Toast.makeText(context, "Browser open nahi ho saka.", Toast.LENGTH_SHORT).show()
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SiratUlJinanScreen(
    url: String,
    title: String,
    palette: QuranPalette = rememberQuranPalette(),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val safeInitialUrl = remember(url) {
        val parsed = runCatching { Uri.parse(url) }.getOrNull()
        if (isAllowedHttpsUrl(parsed)) url else "https://www.$ALLOWED_HOST/bookslibrary/ur/sirat-ul-jinan-jild-1"
    }

    fun destroyWebViewSafely(target: WebView?) {
        target ?: return
        runCatching {
            target.stopLoading()
            (target.parent as? ViewGroup)?.removeView(target)
            target.destroy()
        }
        if (webViewRef === target) {
            webViewRef = null
        }
    }

    fun reloadOrRecreate() {
        hasError = false
        isLoading = true
        progress = 0
        val wv = webViewRef
        if (rendererCrashed || wv == null) {
            destroyWebViewSafely(wv)
            rendererCrashed = false
            webViewGeneration++
        } else {
            runCatching { wv.reload() }.onFailure {
                destroyWebViewSafely(wv)
                rendererCrashed = false
                webViewGeneration++
            }
        }
    }

    BackHandler {
        val wv = webViewRef
        if (!hasError && !rendererCrashed && wv != null && runCatching { wv.canGoBack() }.getOrDefault(false)) {
            runCatching { wv.goBack() }
        } else {
            onBack()
        }
    }

    DisposableEffect(webViewGeneration) {
        onDispose {
            destroyWebViewSafely(webViewRef)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top header bar with Back, Arabic/Urdu title, Refresh, and Open in Browser
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                onClick = {
                    val wv = webViewRef
                    if (!hasError && !rendererCrashed && wv != null && runCatching { wv.canGoBack() }.getOrDefault(false)) {
                        runCatching { wv.goBack() }
                    } else {
                        onBack()
                    }
                },
                shape = RoundedCornerShape(10.dp),
                color = palette.topBarBg,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("quran_top_back_button")
                    .border(1.dp, palette.topBarBorder, RoundedCornerShape(10.dp)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = palette.ink,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    fontFamily = ArabicQuranFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Dawateislami Books Library",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                onClick = { reloadOrRecreate() },
                shape = RoundedCornerShape(10.dp),
                color = palette.topBarBg,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sirat_refresh_button")
                    .border(1.dp, palette.topBarBorder, RoundedCornerShape(10.dp)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh page",
                        tint = palette.accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Surface(
                onClick = {
                    val currentUrl = if (!rendererCrashed) {
                        runCatching { webViewRef?.url }.getOrNull()
                    } else {
                        null
                    }
                    openExternally(
                        context,
                        currentUrl?.takeIf { isAllowedHttpsUrl(Uri.parse(it)) } ?: safeInitialUrl,
                    )
                },
                shape = RoundedCornerShape(10.dp),
                color = palette.topBarBg,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sirat_open_browser_button")
                    .border(1.dp, palette.topBarBorder, RoundedCornerShape(10.dp)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open in Browser",
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (isLoading && !hasError) {
            LinearProgressIndicator(
                progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                color = palette.accent,
                trackColor = palette.pillTrack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.surfaceBg),
        ) {
            if (!rendererCrashed) {
                key(webViewGeneration) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("sirat_webview"),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                settings.setSupportMultipleWindows(false)
                                settings.mediaPlaybackRequiresUserGesture = true
                                settings.cacheMode = WebSettings.LOAD_DEFAULT
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    settings.safeBrowsingEnabled = true
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, true)
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                        if (newProgress >= 100) {
                                            isLoading = false
                                        }
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                                        isLoading = true
                                        hasError = false
                                    }

                                    override fun onPageFinished(view: WebView?, pageUrl: String?) {
                                        isLoading = false
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val target = request?.url ?: return true
                                        return if (isAllowedHttpsUrl(target)) {
                                            false
                                        } else {
                                            if (target.scheme.equals("https", ignoreCase = true)) {
                                                openExternally(ctx, target.toString())
                                            }
                                            true
                                        }
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?,
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            hasError = true
                                            isLoading = false
                                        }
                                    }

                                    override fun onReceivedSslError(
                                        view: WebView?,
                                        handler: SslErrorHandler?,
                                        error: SslError?,
                                    ) {
                                        handler?.cancel()
                                        hasError = true
                                        isLoading = false
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?,
                                    ): Boolean {
                                        // Detach and destroy the crashed renderer instance and keep the app alive
                                        destroyWebViewSafely(view)
                                        rendererCrashed = true
                                        hasError = true
                                        isLoading = false
                                        return true
                                    }
                                }

                                loadUrl(safeInitialUrl)
                                webViewRef = this
                            }
                        },
                    )
                }
            }

            if (hasError) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.surfaceBg)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = "Connection error",
                        tint = palette.accent,
                        modifier = Modifier.size(56.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (rendererCrashed) "$title reader band ho gaya" else "$title load nahi ho saki",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = palette.ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (rendererCrashed) {
                            "In-app page renderer crash hua tha. Retry dabayein ya Open in Browser me kitab kholein."
                        } else {
                            "Internet connection check karein aur dobara try karein, ya browser me kholein."
                        },
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = palette.muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { reloadOrRecreate() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent,
                            ),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Retry", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { openExternally(context, safeInitialUrl) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                "Open in Browser",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                            )
                        }
                    }
                }
            }
        }
    }
}
