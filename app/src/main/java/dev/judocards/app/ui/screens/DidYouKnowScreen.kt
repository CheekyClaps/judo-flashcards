package dev.judocards.app.ui.screens

import androidx.compose.foundation.clickable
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
import dev.judocards.app.data.Trivia
import dev.judocards.app.ui.isDutch
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.PrimaryButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.openUrl

/** The topics of the infotainment section; each opens its own popup. */
private enum class Topic(val titleRes: Int, val blurbRes: Int) {
    TOP15(R.string.dyk_topic_top15, R.string.dyk_blurb_top15),
    LEGENDS(R.string.dyk_topic_legends, R.string.dyk_blurb_legends),
    KUMI(R.string.dyk_topic_kumi, R.string.dyk_blurb_kumi),
}

/**
 * The infotainment section on the home screen: a card per topic with a short,
 * purposeful intro, so the section never feels empty and grows one topic at a
 * time. Scrolls with the home page.
 */
@Composable
fun DidYouKnowSection(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf<Topic?>(null) }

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
        Topic.TOP15 -> TopThrowsDialog(onDismiss = { open = null })
        Topic.LEGENDS -> LegendsDialog(onDismiss = { open = null })
        Topic.KUMI -> KumiDialog(onDismiss = { open = null })
        null -> Unit
    }
}

@Composable
private fun TopThrowsDialog(onDismiss: () -> Unit) {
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
                Trivia.topThrows.forEachIndexed { i, t ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${i + 1}",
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
private fun LegendsDialog(onDismiss: () -> Unit) {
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
