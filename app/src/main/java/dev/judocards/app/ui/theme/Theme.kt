package dev.judocards.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.judocards.app.data.ThemeMode
import kotlinx.coroutines.delay
import java.time.LocalTime

/**
 * Material 3 Expressive: the expressive motion scheme (springs that overshoot),
 * a pill-first shape ladder, and a palette that follows the clock. Copied from
 * the Dirty Sets app — same theme, same shapes, same daypart morph.
 */

/**
 * Two shapes the library ladder cannot express: a diagonally pinched card and a
 * true pill. Everything else should ask `MaterialTheme.shapes` for a slot.
 */
object Judo {
    /** Cards: soft corners, the expressive "cut" look. Absolute dp — see below. */
    val Card: Shape = RoundedCornerShape(22.dp)

    /** Hero card: diagonal pinch — opposite corners round, the other two tight. */
    val Notch: Shape = RoundedCornerShape(topStart = 36.dp, topEnd = 10.dp, bottomEnd = 36.dp, bottomStart = 10.dp)

    /** Chips, pills, progress bars. */
    val Chip: Shape = RoundedCornerShape(10.dp)

    /** The one percent shape we want: a true stadium, whatever the height. */
    val Pill: Shape = RoundedCornerShape(percent = 50)
}

/**
 * HARD RULE: every radius here is `.dp`, never the bare-int overload.
 *
 * `RoundedCornerShape(28)` is `percent = 28`, and `CornerSize.Percent` resolves
 * to 28% of the shape's *shortest* side. On a tall card that is a huge radius,
 * and `Card` clips its content — a section label inset by 18dp lands *outside*
 * the corner arc and gets guillotined mid-glyph. Percent shapes are only safe
 * on fixed-height things (`Pill` above).
 */
private val JudoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
    largeIncreased = RoundedCornerShape(34.dp),
    extraLargeIncreased = RoundedCornerShape(40.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

private val JudoTypography = Typography()

/**
 * The palette slides between four dayparts (dawn/day/dusk/night) roughly every
 * five minutes of wall-clock time. Deep blue-purple base, golden accent, always
 * dark. Colour morph is slow (1.6s) so the change is felt, not noticed.
 */
@Composable
fun JudoTheme(mode: ThemeMode = ThemeMode.LIGHT, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    var slot by remember { mutableStateOf(slotFor(LocalTime.now().hour)) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5 * 60 * 1000L)
            val next = slotFor(LocalTime.now().hour)
            if (next != slot) slot = next
        }
    }

    // The daypart morph only means something in dark; light is a fixed ladder.
    val base = if (dark) schemeFor(slot) else lightScheme()
    val morph = tween<Color>(durationMillis = 1600)
    val colorScheme = base.copy(
        background = animateColorAsState(base.background, morph, label = "bg-shift").value,
        surface = animateColorAsState(base.surface, morph, label = "surface-shift").value,
        surfaceVariant = animateColorAsState(base.surfaceVariant, morph, label = "variant-shift").value,
        surfaceContainer = animateColorAsState(base.surfaceContainer, morph, label = "container-shift").value,
        surfaceContainerHigh =
            animateColorAsState(base.surfaceContainerHigh, morph, label = "container-high-shift").value,
    )

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = JudoShapes,
        typography = JudoTypography,
        content = content,
    )
}