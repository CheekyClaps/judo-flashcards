package dev.judocards.app.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog

/**
 * Plays a technique video in-app: a YouTube embed in a 16:9 dialog. The deck
 * itself stays offline; this is the only thing that touches the network.
 */
@Composable
fun VideoDialog(videoId: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black),
        ) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { ctx ->
                    webviewPlaying(ctx, videoId)
                },
                onRelease = { it.destroy() },
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun webviewPlaying(ctx: Context, videoId: String): WebView =
    WebView(ctx).apply {
        settings.javaScriptEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        webViewClient = WebViewClient()
        loadUrl("https://www.youtube.com/embed/$videoId?autoplay=1")
    }

/** Hands a link to the browser / the YouTube app. */
fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}