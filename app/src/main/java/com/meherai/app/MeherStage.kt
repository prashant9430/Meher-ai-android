package com.meherai.app

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

/**
 * Meher's real-time 3D stage for voice mode.
 *
 * A glTF character is rendered by three.js inside a WebView (WebGL), framed
 * from the chest up and lit warm. Android pushes her state and the live audio
 * loudness in, so her head moves while she thinks and her mouth opens while
 * she speaks.
 *
 * If WebGL or the model is unavailable, the stage falls back to her portrait
 * instead of showing a black box.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MeherStage(
    state: Presence,
    level: Float,
    modifier: Modifier = Modifier
) {
    var failed by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(Unit) {
        delay(9000)
        if (!ready) failed = true
    }

    Box(
        modifier.fillMaxWidth().height(330.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2A2140), Color(0xFF141626), Color(0xFF0B0D17))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (failed) {
            MeherAvatar(size = 132.dp, state = state)
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.allowFileAccessFromFileURLs = true
                        settings.allowUniversalAccessFromFileURLs = true
                        setLayerType(WebView.LAYER_TYPE_HARDWARE, null)
                        webViewClient = WebViewClient()
                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun ready() {
                                ready = true
                            }

                            @JavascriptInterface
                            fun failed(message: String) {
                                failed = true
                            }
                        }, "MeherAndroid")
                        loadUrl("file:///android_asset/web/meher.html")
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
    }
}
