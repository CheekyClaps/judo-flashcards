package dev.judocards.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The Gokyo-sheet illustration for a technique, from assets/techniques/<id>.jpg.
 * Only the 40 Gokyo-no-waza have one today; everything else returns null and the
 * callers simply show no picture. Source: Wikimedia Commons, CC BY-SA 3.0.
 */
@Composable
fun rememberTechniqueImage(id: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(id) {
        runCatching {
            context.assets.open("techniques/$id.jpg").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()?.asImageBitmap()
    }
}

/** Fit-width illustration, capped so a tall card never pushes the text off. */
@Composable
fun TechniqueImage(
    id: String,
    modifier: Modifier = Modifier,
    maxHeight: Dp = 160.dp,
) {
    val bitmap = rememberTechniqueImage(id) ?: return
    Image(
        bitmap = bitmap,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = maxHeight),
    )
}