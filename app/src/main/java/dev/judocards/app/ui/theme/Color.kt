package dev.judocards.app.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// --- Brand constants: exported so screens can hard-match the accent chips ---
val Gold = Color(0xFFF6C24B)
val GoldDeep = Color(0xFF5C4715)
val OnGold = Color(0xFF241A00)
val Lavender = Color(0xFFAFC2FF)
val LavenderDeep = Color(0xFF3A4A78)
val PurpleTint = Color(0xFFD0A9FF)
val PurpleDeep = Color(0xFF4A2A6E)
val TextHi = Color(0xFFEDEAF6)
val TextLo = Color(0xFFC3BFCC)
val Outline = Color(0xFF6F6B7A)
val OutlineSoft = Color(0xFF453F52)
val Warn = Color(0xFFFFB4A8)
val WarnDeep = Color(0xFF6E2F28)

enum class DaySlot(val label: String, @StringRes val greetingRes: Int) {
    DAWN("dawn", dev.judocards.app.R.string.greeting_dawn),
    DAY("day", dev.judocards.app.R.string.greeting_day),
    DUSK("dusk", dev.judocards.app.R.string.greeting_dusk),
    NIGHT("night", dev.judocards.app.R.string.greeting_night),
}

fun slotFor(hour: Int): DaySlot = when (hour) {
    in 5..10 -> DaySlot.DAWN
    in 11..16 -> DaySlot.DAY
    in 17..21 -> DaySlot.DUSK
    else -> DaySlot.NIGHT
}

/**
 * One elevation ladder per time of day. The app is opened in the morning and at
 * night, so the palette shifts instead of the screen. Deep blue/purple base,
 * golden accent — never pure black, never a light theme at 6am.
 */
private data class SlotColors(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val container: Color,
    val containerHigh: Color,
    val dim: Color,
)

private val SlotDawn = SlotColors(
    background = Color(0xFF15102F), surface = Color(0xFF1D1740), surfaceHigh = Color(0xFF272050),
    container = Color(0xFF231C47), containerHigh = Color(0xFF2C2456), dim = Color(0xFF120D28),
)
private val SlotDay = SlotColors(
    background = Color(0xFF0B1E36), surface = Color(0xFF122A47), surfaceHigh = Color(0xFF1A3557),
    container = Color(0xFF16304F), containerHigh = Color(0xFF1E3A5C), dim = Color(0xFF081827),
)
private val SlotDusk = SlotColors(
    background = Color(0xFF140E2E), surface = Color(0xFF1F1742), surfaceHigh = Color(0xFF2A2054),
    container = Color(0xFF251C4C), containerHigh = Color(0xFF2F2660), dim = Color(0xFF100B24),
)
private val SlotNight = SlotColors(
    background = Color(0xFF05070F), surface = Color(0xFF0C1122), surfaceHigh = Color(0xFF141A31),
    container = Color(0xFF101527), containerHigh = Color(0xFF171D33), dim = Color(0xFF03050A),
)

fun schemeFor(slot: DaySlot): ColorScheme {
    val c = when (slot) {
        DaySlot.DAWN -> SlotDawn
        DaySlot.DAY -> SlotDay
        DaySlot.DUSK -> SlotDusk
        DaySlot.NIGHT -> SlotNight
    }
    return darkColorScheme(
        primary = Gold,
        onPrimary = OnGold,
        primaryContainer = GoldDeep,
        onPrimaryContainer = Color(0xFFFFE3A3),
        secondary = Lavender,
        onSecondary = Color(0xFF0B1B3A),
        secondaryContainer = LavenderDeep,
        onSecondaryContainer = Color(0xFFDCE6FF),
        tertiary = PurpleTint,
        onTertiary = Color(0xFF2C0A4A),
        tertiaryContainer = PurpleDeep,
        onTertiaryContainer = Color(0xFFEBDCFF),
        background = c.background,
        onBackground = TextHi,
        surface = c.surface,
        onSurface = TextHi,
        surfaceVariant = c.surfaceHigh,
        onSurfaceVariant = TextLo,
        surfaceTint = Gold,
        surfaceContainer = c.container,
        surfaceContainerHigh = c.containerHigh,
        surfaceContainerHighest = c.surfaceHigh,
        surfaceContainerLow = c.surface,
        surfaceContainerLowest = c.dim,
        surfaceDim = c.dim,
        inverseSurface = Color(0xFFE8E5F1),
        inverseOnSurface = Color(0xFF17122A),
        inversePrimary = Color(0xFFC6922A),
        error = Warn,
        onError = WarnDeep,
        errorContainer = Color(0xFF5C211C),
        onErrorContainer = Color(0xFFFFDAD4),
        outline = Outline,
        outlineVariant = OutlineSoft,
    )
}

/**
 * The light counterpart: same brand accents, paper-blue surfaces and a deep
 * gold primary so the gold stays readable on light backgrounds. Chosen from
 * the theme dialog; light is the default.
 */
fun lightScheme(): ColorScheme = lightColorScheme(
    primary = Color(0xFF775A00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE08A),
    onPrimaryContainer = Color(0xFF241A00),
    secondary = Color(0xFF3A4A78),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE6FF),
    onSecondaryContainer = Color(0xFF0B1B3A),
    tertiary = Color(0xFF4A2A6E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEBDCFF),
    onTertiaryContainer = Color(0xFF2C0A4A),
    background = Color(0xFFF2F5FA),
    onBackground = Color(0xFF1A1B22),
    surface = Color(0xFFFBFCFE),
    onSurface = Color(0xFF1A1B22),
    surfaceVariant = Color(0xFFE8EDF5),
    onSurfaceVariant = Color(0xFF4A4C59),
    surfaceTint = Color(0xFF775A00),
    surfaceContainer = Color(0xFFE9EEF6),
    surfaceContainerHigh = Color(0xFFE1E7F1),
    surfaceContainerHighest = Color(0xFFDDE4EF),
    surfaceContainerLow = Color(0xFFF1F4FA),
    surfaceContainerLowest = Color(0xFFD8DEE9),
    surfaceDim = Color(0xFFD8DEE9),
    inverseSurface = Color(0xFF2E3038),
    inverseOnSurface = Color(0xFFF1F1F6),
    inversePrimary = Gold,
    error = Color(0xFFA63A2E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF5C211C),
    outline = Outline,
    outlineVariant = Color(0xFFC9C5D2),
)