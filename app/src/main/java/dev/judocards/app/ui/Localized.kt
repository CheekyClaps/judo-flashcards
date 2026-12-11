package dev.judocards.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import dev.judocards.app.data.Technique
import dev.judocards.app.data.TechniquesNl

/**
 * Content language helpers. The locale override lives on the activity's base
 * context (LocaleHelper), so LocalConfiguration is the single source of truth
 * for which language the UI renders in.
 */

/** True when the app currently renders in Dutch. */
@Composable
fun isDutch(): Boolean = LocalConfiguration.current.locales[0].language == "nl"

/** The technique's meaning in the active language (English fallback). */
@Composable
fun Technique.meaningText(): String =
    if (isDutch()) TechniquesNl.meanings[id] ?: meaning else meaning

/** The technique's fact in the active language, if any (English fallback). */
@Composable
fun Technique.factText(): String? =
    if (isDutch()) TechniquesNl.facts[id] ?: fact else fact