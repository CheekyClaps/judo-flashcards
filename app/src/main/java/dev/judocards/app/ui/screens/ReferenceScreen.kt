package dev.judocards.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import dev.judocards.app.R
import dev.judocards.app.data.Belt
import dev.judocards.app.data.Category
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.data.Trivia
import dev.judocards.app.ui.components.BeltBadge
import dev.judocards.app.ui.components.BeltDot
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.Tag
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.judocards.app.data.Credits
import dev.judocards.app.data.Links
import dev.judocards.app.ui.components.TechniqueImage
import dev.judocards.app.ui.components.openUrl
import dev.judocards.app.ui.components.rememberTechniqueImage
import dev.judocards.app.ui.isDutch
import dev.judocards.app.ui.factText
import dev.judocards.app.ui.meaningText

private val refBelts = listOf(Belt.NONE, Belt.YELLOW, Belt.ORANGE, Belt.GREEN, Belt.BLUE, Belt.BROWN)

/** Dan degrees offered in the reference belt filter (1e dan only). */
private val refDans = listOf(1)

@Composable
fun ReferenceScreen(store: Store, modifier: Modifier = Modifier) {
    val state by store.state.collectAsState()
    val known = state.known

    var belt by remember { mutableStateOf(Belt.NONE) }
    var dan by remember { mutableStateOf(0) }
    var categories by remember { mutableStateOf(setOf<Category>()) }
    var oldSchool by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Technique?>(null) }

    val results = remember(belt, dan, categories, oldSchool, query) {
        Techniques.all
            .filter { t ->
                if (oldSchool && !t.isOldSchool) return@filter false
                if (categories.isNotEmpty() && t.category !in categories) return@filter false
                // The 1e dan chip shows the waza graded at that dan; kyu belts
                // filter cumulatively.
                if (dan > 0) {
                    if (t.belt != Belt.BLACK) return@filter false
                } else if (belt != Belt.NONE && (t.belt.rank < 0 || t.belt.rank > belt.rank)) {
                    return@filter false
                }
                query.isBlank() ||
                    t.romaji.contains(query, true) ||
                    t.kanji.contains(query) ||
                    t.meaning.contains(query, true)
            }
            .sortedBy { it.romaji.lowercase() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = stringResource(R.string.ref_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.ref_all_cards, Techniques.all.size),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.search_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Spacer(Modifier.height(10.dp))
        SectionLabel(stringResource(R.string.label_belt))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(refBelts) { b ->
                FilterChip(
                    label = if (b == Belt.NONE) stringResource(R.string.belt_all) else stringResource(b.labelRes),
                    selected = belt == b && dan == 0,
                    onClick = { belt = b; dan = 0 },
                )
            }
            items(refDans) { d ->
                FilterChip(
                    label = stringResource(R.string.belt_dan, d),
                    selected = dan == d,
                    onClick = { dan = d; belt = Belt.NONE },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        SectionLabel(stringResource(R.string.label_category))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    label = stringResource(R.string.belt_all),
                    selected = categories.isEmpty() && !oldSchool,
                    onClick = { categories = emptySet(); oldSchool = false },
                )
            }
            items(Category.entries) { c ->
                FilterChip(
                    label = c.label,
                    selected = c in categories,
                    onClick = {
                        categories = if (c in categories) categories - c else categories + c
                        oldSchool = false
                    },
                )
            }
            item {
                FilterChip(
                    label = stringResource(R.string.ref_old_school),
                    selected = oldSchool,
                    onClick = { oldSchool = !oldSchool; if (oldSchool) categories = emptySet() },
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.ref_techniques, results.size),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(results) { t ->
                TechniqueRow(
                    technique = t,
                    isKnown = known.contains(t.id),
                    onClick = { selected = t },
                )
            }
        }
    }

    selected?.let { t ->
        TechniqueDetailDialog(
            technique = t,
            isKnown = known.contains(t.id),
            onToggleKnown = { store.setKnown(t.id, !known.contains(t.id)) },
            onDismiss = { selected = null },
        )
    }
}

@Composable
private fun TechniqueRow(technique: Technique, isKnown: Boolean, onClick: () -> Unit) {
    CardShell(
        modifier = Modifier.fillMaxWidth(),
        container = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Clickable area wraps the text; the whole row opens the detail.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BeltDot(technique.belt)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = technique.romaji,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = "${technique.kanji} · ${technique.meaningText()}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isKnown) {
                Tag(stringResource(R.string.cards_known), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechniqueDetailDialog(
    technique: Technique,
    isKnown: Boolean,
    onToggleKnown: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val hasPicture = rememberTechniqueImage(technique.id) != null
    val credit = Credits.byId[technique.id] ?: if (hasPicture) Credits.hultstrom else null

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(onClick = onToggleKnown) {
                Text(
                    stringResource(if (isKnown) R.string.ref_mark_learning else R.string.ref_mark_known),
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } },
        title = {
            Column {
                Text(technique.kanji, fontSize = 30.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                Text(technique.romaji, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                TechniqueImage(technique.id, maxHeight = 240.dp)
                credit?.let { c ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${c.author}, ${c.license}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { openUrl(context, c.url) },
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(technique.meaningText().replaceFirstChar { it.uppercase() }, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                BeltBadge(technique.belt)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(technique.category.display)
                    Tag(technique.group)
                    technique.flags.forEach { flag ->
                        Tag(flag.name.lowercase().replace('_', ' '))
                    }
                }
                technique.factText()?.let { fact ->
                    Spacer(Modifier.height(12.dp))
                    Text(fact, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Legend examples that showcase this technique, linked in.
                val legends = Trivia.legends.filter { it.techniqueId == technique.id }
                if (legends.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.dyk_legends_title),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    legends.forEach { l ->
                        Spacer(Modifier.height(4.dp))
                        FilterChip(
                            label = if (isDutch()) l.titleNl else l.title,
                            selected = false,
                            onClick = { openUrl(context, "https://www.youtube.com/watch?v=${l.videoId}") },
                        )
                    }
                }
                // FlowRow so a chip that doesn't fit moves to the next line
                // whole, instead of its label breaking mid-word.
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Links.wikiUrl(technique.id)?.let { url ->
                        FilterChip(
                            label = stringResource(R.string.ref_wikipedia),
                            selected = false,
                            onClick = { openUrl(context, url) },
                        )
                    }
                    Links.videoUrl(technique.id)?.let { id ->
                        FilterChip(
                            label = stringResource(R.string.ref_youtube),
                            selected = false,
                            onClick = { openUrl(context, "https://www.youtube.com/watch?v=$id") },
                        )
                    }
                }
            }
        },
    )
}