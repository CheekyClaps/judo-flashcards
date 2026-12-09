package dev.judocards.app.ui.screens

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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.data.Category
import dev.judocards.app.data.Store
import dev.judocards.app.data.Techniques
import dev.judocards.app.ui.components.CardShell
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
    val greeting = slotFor(LocalTime.now().hour).greeting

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
        Text(
            text = "Pictures: Michael Hultström (CC BY-SA 3.0) and Wikipedia " +
                "contributors (CC BY / CC BY-SA / CC0); each picture's credit " +
                "is shown on its card.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
    }
}