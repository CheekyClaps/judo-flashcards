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
import dev.judocards.app.data.Belt
import dev.judocards.app.data.Category
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.ui.components.BeltBadge
import dev.judocards.app.ui.components.BeltDot
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.Tag
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import dev.judocards.app.data.Credits
import dev.judocards.app.data.Links
import dev.judocards.app.ui.components.TechniqueImage
import dev.judocards.app.ui.components.VideoDialog
import dev.judocards.app.ui.components.openUrl
import dev.judocards.app.ui.components.rememberTechniqueImage

private val refBelts = listOf(Belt.NONE, Belt.YELLOW, Belt.ORANGE, Belt.GREEN, Belt.BLUE, Belt.BROWN)

@Composable
fun ReferenceScreen(store: Store, modifier: Modifier = Modifier) {
    val state by store.state.collectAsState()
    val known = state.known

    var belt by remember { mutableStateOf(Belt.NONE) }
    var category by remember { mutableStateOf<Category?>(null) }
    var oldSchool by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Technique?>(null) }

    val results = remember(belt, category, oldSchool) {
        Techniques.all.filter { t ->
            if (oldSchool && !t.isOldSchool) return@filter false
            if (category != null && t.category != category) return@filter false
            if (belt != Belt.NONE && (t.belt.rank < 0 || t.belt.rank > belt.rank)) return@filter false
            true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Reference",
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "All ${Techniques.all.size} cards — thin them out with the filters.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(10.dp))
        SectionLabel("BELT")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(refBelts) { b ->
                FilterChip(
                    label = if (b == Belt.NONE) "all" else b.label,
                    selected = belt == b,
                    onClick = { belt = b },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        SectionLabel("CATEGORY")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    label = "all",
                    selected = category == null && !oldSchool,
                    onClick = { category = null; oldSchool = false },
                )
            }
            items(Category.entries) { c ->
                FilterChip(
                    label = c.label,
                    selected = category == c,
                    onClick = { category = if (category == c) null else c; oldSchool = false },
                )
            }
            item {
                FilterChip(
                    label = "old school",
                    selected = oldSchool,
                    onClick = { oldSchool = !oldSchool; if (oldSchool) category = null },
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "${results.size} techniques",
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
                    text = "${technique.kanji} · ${technique.meaning}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isKnown) {
                Tag("known", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TechniqueDetailDialog(
    technique: Technique,
    isKnown: Boolean,
    onToggleKnown: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var playing by remember { mutableStateOf(false) }
    val hasPicture = rememberTechniqueImage(technique.id) != null
    val credit = Credits.byId[technique.id] ?: if (hasPicture) Credits.hultstrom else null

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(onClick = onToggleKnown) {
                Text(
                    if (isKnown) "mark as learning" else "mark as known",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CLOSE") } },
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
                Text(technique.meaning.replaceFirstChar { it.uppercase() }, fontSize = 15.sp)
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
                technique.fact?.let { fact ->
                    Spacer(Modifier.height(12.dp))
                    Text(fact, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        FilterChip(label = "wikipedia", selected = false, onClick = { openUrl(context, url) })
                    }
                    Links.videoUrl(technique.id)?.let { id ->
                        FilterChip(
                            label = "youtube",
                            selected = false,
                            onClick = { openUrl(context, "https://www.youtube.com/watch?v=$id") },
                        )
                        FilterChip(label = "play in app", selected = false, onClick = { playing = true })
                    }
                }
            }
        },
    )

    if (playing) {
        Links.video[technique.id]?.let { id ->
            VideoDialog(
                videoId = id,
                watchUrl = "https://www.youtube.com/watch?v=$id",
                onDismiss = { playing = false },
            )
        }
    }
}