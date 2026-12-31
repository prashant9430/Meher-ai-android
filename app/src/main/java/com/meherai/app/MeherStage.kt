package com.meherai.app

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat
import kotlinx.coroutines.delay

/**
 * Meher's stage for voice mode.
 *
 * Her portrait is always visible; the live 3D scene (three.js in a WebView)
 * fades in on top only after it has actually drawn a frame. So the panel is
 * never empty - not while loading, not if WebGL is missing, not if the model
 * fails. Any failure shows a short reason that can be copied and sent back.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MeherStage(
    state: Presence,
    level: Float,
    modifier: Modifier = Modifier
) {
    var frameSeen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    val clipboard = LocalClipboardManager.current

    // If nothing has drawn by now, stop pretending and show the reason.
    LaunchedEffect(Unit) {
        delay(7000)
        if (!frameSeen && error == null) {
            error = "3D ne 7 second me koi frame nahi diya (WebGL/WebView issue)"
        }
    }

    Box(
        modifier.fillMaxWidth().height(330.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF3A1730), Color(0xFF191020), Color(0xFF0B0D17))
                )
            )
    ) {
        // 1. Portrait backdrop - always there.
        Image(
            painter = painterResource(id = R.drawable.meher_splash_girl),
            contentDescription = "Meher",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = if (frameSeen) 0f else 1f }
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0.45f to Color.Transparent,
                    1f to Color(0xE6090B14)
                )
            )
        )

        // 2. Live 3D on top, only once it has really rendered.
        if (error == null) {
            AndroidView(
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer { alpha = if (frameSeen) 1f else 0f },
                factory = { context ->
                    val assetLoader = WebViewAssetLoader.Builder()
                        .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                        .build()
                    WebView(context).apply {
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.allowFileAccessFromFileURLs = true
                        settings.allowUniversalAccessFromFileURLs = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        webViewClient = object : WebViewClientCompat() {
                            override fun shouldInterceptRequest(
                                view: WebView,
                                request: WebResourceRequest
                            ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)
                        }
                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun frame() {
                                frameSeen = true
                            }

                            @JavascriptInterface
                            fun failed(message: String) {
                                error = message.ifBlank { "3D failed" }
                            }

                            @JavascriptInterface
                            fun progress(message: String) {}
                        }, "MeherAndroid")
                        // https origin, so fetch() inside the page works
                        loadUrl("https://appassets.androidplatform.net/assets/web/meher.html")
                        webView = this
                    }
                },
                update = { view -> webView = view }
            )
            LaunchedEffect(state, level) {
                val jsState = when (state) {
                    Presence.SPEAKING -> "speaking"
                    Presence.THINKING -> "thinking"
                    Presence.LISTENING -> "listening"
                    else -> "idle"
                }
                val l = (level.coerceIn(0f, 1f) * 1000).toInt() / 1000f
                webView?.evaluateJavascript(
                    "window.MeherStage&&window.MeherStage.set('$jsState',$l);",
                    null
                )
            }
            DisposableEffect(Unit) {
                onDispose {
                    webView?.stopLoading()
                    webView?.destroy()
                    webView = null
                }
            }
        }

        // 3. State label + failure reason, small and copyable.
        Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
            Text(
                when (state) {
                    Presence.SPEAKING -> "Meher bol rahi hai"
                    Presence.LISTENING -> "Sun rahi hoon"
                    Presence.THINKING -> "Soch rahi hoon"
                    else -> "Meher"
                },
                color = Color(0xFFFF79B8), fontSize = 11.sp
            )
            error?.let { reason ->
                Text(
                    "3D error: $reason (copy ke liye dabaiye)",
                    color = Color(0xFFFFC9C9), fontSize = 9.sp,
                    modifier = Modifier.padding(top = 3.dp).clickable {
                        clipboard.setText(AnnotatedString("Meher 3D error: $reason"))
                    }
                )
            }
        }
    }
}
