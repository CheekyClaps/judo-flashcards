package dev.judocards.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import dev.judocards.app.data.Category
import dev.judocards.app.data.Store
import dev.judocards.app.data.Techniques
import dev.judocards.app.data.Trivia
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.GhostButton
import dev.judocards.app.ui.components.PrimaryButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.openUrl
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
    val greeting = slotFor(LocalTime.now().hour).greeting
    var showCredits by remember { mutableStateOf(false) }
    var showTrivia by remember { mutableStateOf(false) }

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
                text = greeting,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Judo Cards",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Learn the Japanese names of the Kodokan waza.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Progress card
        CardShell(shape = MaterialTheme.shapes.largeIncreased) {
            SectionLabel("YOUR PROGRESS")
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$knownCount",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = " / $total known",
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
        SectionLabel("START")
        PrimaryButton(label = "Study flashcards", onClick = { onQuickStart(TAB_CARDS) })
        GhostButton(label = "Browse the reference", onClick = { onQuickStart(TAB_REFERENCE) })
        GhostButton(label = "Take a test", onClick = { onQuickStart(TAB_TEST) })

        Spacer(Modifier.height(8.dp))
        Text(
            text = "112 cards: 68 nage-waza, 32 katame-waza, 5 ukemi, 7 kata. " +
                "Belt mapping follows the JBN kyu exam guidelines.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GhostButton(label = "did you know", onClick = { showTrivia = true })
        GhostButton(label = "credits & about", onClick = { showCredits = true })
        Spacer(Modifier.height(16.dp))
    }

    if (showCredits) {
        CreditsDialog(onDismiss = { showCredits = false })
    }
    if (showTrivia) {
        DidYouKnowDialog(onDismiss = { showTrivia = false })
    }
}

/** The infotainment section: ranked high-percentage throws + a featured watch. */
@Composable
private fun DidYouKnowDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = "Did you know?",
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
                    text = "Top 15 high-percentage throws — what to drill first:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                                t.why,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Legends — short, excellent examples to watch:",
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
                        Text(l.title, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            l.note,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
                Text("CLOSE", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = "Credits & about",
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
                    text = "Judo Cards is a passion project: a way to help me and everyone " +
                        "on the same mat with our judo journey — learning the Japanese names " +
                        "of the techniques, one card at a time.",
                    fontSize = 14.sp,
                )
                Text(
                    text = "Thank you to the Kodokan for the mastery and the examples. The " +
                        "Kodokan is the best in the world, and the time and effort they take " +
                        "to show it to the world is extraordinary — their demonstrations are " +
                        "the clearly best examples of the techniques on the internet.",
                    fontSize = 14.sp,
                )
                Text(
                    text = "Thank you to the artists: Michael Hultström (CC BY-SA 3.0) for " +
                        "the illustrations, and the Wikipedia contributors (CC BY / CC BY-SA " +
                        "/ CC0 / public domain) for the example photos. Every picture's " +
                        "author and licence is shown on its card.",
                    fontSize = 14.sp,
                )
                Text(
                    text = "Videos: the KODOKAN × IJF Academy “100 Techniques” playlist. " +
                        "Belt mapping follows the Judo Bond Nederland (JBN) kyu exam " +
                        "guidelines.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}