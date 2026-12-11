package dev.judocards.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.LocaleHelper
import dev.judocards.app.R
import dev.judocards.app.data.Category
import dev.judocards.app.data.Store
import dev.judocards.app.data.Techniques
import dev.judocards.app.data.ThemeMode
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.GhostButton
import dev.judocards.app.ui.components.PrimaryButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.theme.slotFor
import java.time.LocalTime

/** Tab indices, matching the order in App.kt. */
private const val TAB_CARDS = 1
private const val TAB_REFERENCE = 2
private const val TAB_TEST = 3

private data class CategoryRow(val category: Category, val knownIn: Int, val totalIn: Int)

private fun categoryRows(known: Set<String>): List<CategoryRow> =
    Category.entries.map { c ->
        val all = Techniques.all.filter { it.category == c }
        CategoryRow(c, all.count { known.contains(it.id) }, all.size)
    }

@Composable
fun HomeScreen(store: Store, modifier: Modifier = Modifier, onQuickStart: (Int) -> Unit = {}) {
    val state by store.state.collectAsState()
    val known = state.known
    val total = Techniques.all.size
    val knownCount = known.size
    val slot = slotFor(LocalTime.now().hour)
    var showCredits by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showLang by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Column {
            Text(
                text = stringResource(slot.greetingRes),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.home_tagline),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Progress card
        CardShell(shape = MaterialTheme.shapes.largeIncreased) {
            SectionLabel(stringResource(R.string.home_progress))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$knownCount",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.home_known_of, total),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { if (total > 0) knownCount.toFloat() / total else 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(14.dp))
            categoryRows(known).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = row.category.display,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${row.knownIn} / ${row.totalIn}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Quick start
        SectionLabel(stringResource(R.string.home_start))
        PrimaryButton(label = stringResource(R.string.home_study), onClick = { onQuickStart(TAB_CARDS) })
        GhostButton(label = stringResource(R.string.home_browse), onClick = { onQuickStart(TAB_REFERENCE) })
        GhostButton(label = stringResource(R.string.home_take_test), onClick = { onQuickStart(TAB_TEST) })

        Spacer(Modifier.height(18.dp))
        DidYouKnowSection()

        Spacer(Modifier.height(18.dp))
        GoalsSection(store = store)

        Spacer(Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.home_deck_line),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GhostButton(
            label = stringResource(R.string.home_theme, stringResource(state.themeMode.labelRes)),
            onClick = { showTheme = true },
        )
        GhostButton(
            label = stringResource(R.string.home_language, stringResource(langLabelRes())),
            onClick = { showLang = true },
        )
        GhostButton(label = stringResource(R.string.home_credits), onClick = { showCredits = true })
        Spacer(Modifier.height(16.dp))
    }

    if (showCredits) {
        CreditsDialog(onDismiss = { showCredits = false })
    }
    if (showTheme) {
        ThemeDialog(
            current = state.themeMode,
            onPick = { store.setThemeMode(it) },
            onDismiss = { showTheme = false },
        )
    }
    if (showLang) {
        LanguageDialog(onDismiss = { showLang = false })
    }
}

/** The string resource naming the currently active app language. */
@Composable
private fun langLabelRes(): Int = when (LocaleHelper.savedTag(LocalContext.current)) {
    "nl" -> R.string.lang_nl
    "en" -> R.string.lang_en
    else -> R.string.lang_system
}

/**
 * English / Nederlands / system default. The pick is written to the locale
 * file and the activity recreates, so attachBaseContext re-wraps every
 * resource lookup in the new language.
 */
@Composable
private fun LanguageDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val currentTag = LocaleHelper.savedTag(context)

    fun pick(tag: String?) {
        LocaleHelper.save(context, tag)
        onDismiss()
        (context as? Activity)?.recreate()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_close), fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = stringResource(R.string.lang_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    label = stringResource(R.string.lang_en),
                    selected = currentTag == "en",
                    onClick = { pick("en") },
                )
                FilterChip(
                    label = stringResource(R.string.lang_nl),
                    selected = currentTag == "nl",
                    onClick = { pick("nl") },
                )
                FilterChip(
                    label = stringResource(R.string.lang_system),
                    selected = currentTag == null,
                    onClick = { pick(null) },
                )
            }
        },
    )
}

/** Dark / light / system, persisted in the store. */
@Composable
private fun ThemeDialog(
    current: ThemeMode,
    onPick: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_close), fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = stringResource(R.string.theme_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    FilterChip(
                        label = stringResource(m.labelRes),
                        selected = current == m,
                        onClick = { onPick(m) },
                    )
                }
            }
        },
    )
}

/** The thank-you + passion-project explainer (user request: a credits section). */
@Composable
private fun CreditsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_close), fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = stringResource(R.string.credits_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.credits_passion),
                    fontSize = 14.sp,
                )
                Text(
                    text = stringResource(R.string.credits_kodokan),
                    fontSize = 14.sp,
                )
                Text(
                    text = stringResource(R.string.credits_artists),
                    fontSize = 14.sp,
                )
                Text(
                    text = stringResource(R.string.credits_thanks),
                    fontSize = 14.sp,
                )
                Text(
                    text = stringResource(R.string.credits_videos),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}