package dev.judocards.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.R
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.data.Trivia
import dev.judocards.app.ui.isDutch
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.PrimaryButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.openUrl

/** The topics of the infotainment section; each opens its own popup. */
private enum class Topic(val titleRes: Int, val blurbRes: Int) {
    TOP15(R.string.dyk_topic_top15, R.string.dyk_blurb_top15),
    LEGENDS(R.string.dyk_topic_legends, R.string.dyk_blurb_legends),
    KUMI(R.string.dyk_topic_kumi, R.string.dyk_blurb_kumi),
}

/** Weight-class buckets for the top-15 filter; null means "all". */
private val weightFilters = listOf<String?>(null, "light", "middle", "heavy")

/**
 * The infotainment section on the home screen: a card per topic with a short,
 * purposeful intro, so the section never feels empty and grows one topic at a
 * time. Scrolls with the home page.
 */
@Composable
fun DidYouKnowSection(store: Store, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf<Topic?>(null) }
    var refSel by remember { mutableStateOf<Technique?>(null) }
    val state by store.state.collectAsState()
    val known = state.known

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(stringResource(R.string.dyk_label))
        Text(
            text = stringResource(R.string.dyk_intro),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Topic.entries.forEach { topic ->
            CardShell(shape = MaterialTheme.shapes.largeIncreased) {
                Text(
                    stringResource(topic.titleRes).replaceFirstChar { it.uppercase() },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(topic.blurbRes),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(label = stringResource(R.string.dyk_open), onClick = { open = topic })
            }
        }
    }

    when (open) {
        Topic.TOP15 -> TopThrowsDialog(onOpenCard = { refSel = it }, onDismiss = { open = null })
        Topic.LEGENDS -> LegendsDialog(onOpenCard = { refSel = it }, onDismiss = { open = null })
        Topic.KUMI -> KumiDialog(onDismiss = { open = null })
        null -> Unit
    }

    // A reference card opened from a topic dialog stacks on top of it.
    refSel?.let { t ->
        TechniqueDetailDialog(
            technique = t,
            isKnown = known.contains(t.id),
            onToggleKnown = { store.setKnown(t.id, !known.contains(t.id)) },
            onDismiss = { refSel = null },
        )
    }
}

@Composable
private fun TopThrowsDialog(onOpenCard: (Technique) -> Unit, onDismiss: () -> Unit) {
    var weight by remember { mutableStateOf<String?>(null) }
    val shown = remember(weight) {
        Trivia.topThrows.filter { weight == null || it.weight == weight }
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
                text = stringResource(R.string.dyk_top15_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    weightFilters.forEach { w ->
                        FilterChip(
                            label = stringResource(
                                when (w) {
                                    null -> R.string.dyk_wc_all
                                    "light" -> R.string.dyk_wc_light
                                    "middle" -> R.string.dyk_wc_middle
                                    else -> R.string.dyk_wc_heavy
                                },
                            ),
                            selected = weight == w,
                            onClick = { weight = w },
                        )
                    }
                }
                shown.forEach { t ->
                    val tech = Techniques.byId(t.romaji)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = tech != null) { tech?.let(onOpenCard) },
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${Trivia.topThrows.indexOf(t) + 1}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(24.dp),
                        )
                        Column {
                            Text("${t.romaji} · ${t.kanji}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (isDutch()) t.whyNl else t.why,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun LegendsDialog(onOpenCard: (Technique) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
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
                text = stringResource(R.string.dyk_legends_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.dyk_legends_intro),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Trivia.legends.forEach { l ->
                    Column {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    openUrl(context, "https://www.youtube.com/watch?v=${l.videoId}")
                                }
                                .padding(vertical = 4.dp),
                        ) {
                            Text(
                                if (isDutch()) l.titleNl else l.title,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                if (isDutch()) l.noteNl else l.note,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        // Legends that showcase a named technique link to its card.
                        l.techniqueId?.let { id ->
                            Techniques.byId(id)?.let { tech ->
                                FilterChip(
                                    label = stringResource(R.string.dyk_view_card),
                                    selected = false,
                                    onClick = { onOpenCard(tech) },
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

/** Grip-fighting notes: short, purposeful lines, one per idea. */
@Composable
private fun KumiDialog(onDismiss: () -> Unit) {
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
                text = stringResource(R.string.dyk_kumi_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Trivia.grips.forEach { g ->
                    Text(
                        text = if (isDutch()) g.textNl else g.text,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    )
}