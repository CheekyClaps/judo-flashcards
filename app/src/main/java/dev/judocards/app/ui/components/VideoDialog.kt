package dev.judocards.app.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog

/**
 * Plays a technique video in-app: a YouTube embed in a 16:9 dialog. The deck
 * itself stays offline; this is the only thing that touches the network.
 *
 * Hardened WebViews (GrapheneOS ships Vanadium) can load the embed page yet
 * never paint the player, hence the always-visible escape hatch.
 */
@Composable
fun VideoDialog(videoId: String, watchUrl: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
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
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC000000))
                    .clickable { openUrl(context, watchUrl) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "open in browser",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun webviewPlaying(ctx: Context, videoId: String): WebView =
    WebView(ctx).apply {
        settings.javaScriptEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        // The default WebView UA carries a "wv" marker that makes YouTube
        // serve a degraded player; present as a normal mobile browser and
        // load the watch page (full player) instead of the embed iframe.
        settings.userAgentString =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8a) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
        webViewClient = WebViewClient()
        loadUrl("https://m.youtube.com/watch?v=$videoId")
    }

/** Hands a link to the browser / the YouTube app. */
fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}