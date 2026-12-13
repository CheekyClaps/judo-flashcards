package dev.judocards.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.R
import dev.judocards.app.data.Belt
import dev.judocards.app.data.Category
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.ui.components.BeltBadge
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.GhostButton
import dev.judocards.app.ui.components.PrimaryButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.Tag
import dev.judocards.app.ui.components.rememberTechniqueImage
import dev.judocards.app.ui.factText
import dev.judocards.app.ui.meaningText
import dev.judocards.app.ui.theme.Judo

/** Belts that have techniques in the deck (white is empty). */
private val deckBelts = listOf(Belt.NONE, Belt.YELLOW, Belt.ORANGE, Belt.GREEN, Belt.BLUE, Belt.BROWN, Belt.BLACK)

@Composable
private fun beltLabel(belt: Belt): String =
    if (belt == Belt.NONE) stringResource(R.string.cards_all_belts) else stringResource(belt.labelRes)

@Composable
fun CardsScreen(store: Store, modifier: Modifier = Modifier) {
    val state by store.state.collectAsState()
    val known = state.known

    var belt by remember { mutableStateOf(Belt.NONE) }
    var category by remember { mutableStateOf<Category?>(null) }
    var skipKnown by rememberSaveable { mutableStateOf(true) }
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    // Shuffled once per filter change so sessions don't run in deck order.
    val deck = remember(belt, category) {
        Techniques.all.filter { t ->
            if (category != null && t.category != category) return@filter false
            // 1e dan is its own deck (the waza beyond the kyu exams); kyu decks
            // are cumulative.
            if (belt == Belt.BLACK) {
                if (t.belt != Belt.BLACK) return@filter false
            } else if (belt != Belt.NONE && (t.belt.rank < 0 || t.belt.rank > belt.rank)) {
                return@filter false
            }
            true
        }.shuffled()
    }
    // Known cards are filtered out of the shuffled list (not reshuffled), so
    // marking a card keeps the order of the rest stable.
    val activeDeck = remember(deck, skipKnown, known) {
        if (skipKnown) deck.filter { !known.contains(it.id) } else deck
    }

    // Clamp the index whenever the deck shrinks.
    val safeIndex = index.coerceIn(0, (activeDeck.size - 1).coerceAtLeast(0))
    val card = activeDeck.getOrNull(safeIndex)
    val deckKnown = activeDeck.count { known.contains(it.id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.cards_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
        )

        // Belt filter
        SectionLabel(stringResource(R.string.label_belt))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(deckBelts) { b ->
                FilterChip(
                    label = beltLabel(b),
                    selected = belt == b,
                    onClick = { belt = b; index = 0; flipped = false },
                )
            }
        }

        // Category filter
        SectionLabel(stringResource(R.string.label_category))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Category.entries) { c ->
                FilterChip(
                    label = c.label,
                    selected = category == c,
                    onClick = { category = if (category == c) null else c; index = 0; flipped = false },
                )
            }
        }

        // Deck options
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                label = stringResource(R.string.cards_skip_known),
                selected = skipKnown,
                onClick = { skipKnown = !skipKnown; index = 0; flipped = false },
            )
        }

        if (card == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.cards_no_match),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }

        // Deck stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${safeIndex + 1} / ${activeDeck.size}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (skipKnown) {
                    stringResource(R.string.cards_skipped)
                } else {
                    stringResource(R.string.cards_known_in, deckKnown)
                },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // The card
        FlashCard(
            technique = card,
            isKnown = known.contains(card.id),
            flipped = flipped,
            onFlip = { flipped = !flipped },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        // Actions
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostButton(
                label = stringResource(R.string.cards_still),
                onClick = {
                    store.setKnown(card.id, false)
                    index = (safeIndex + 1) % activeDeck.size
                    flipped = false
                },
                modifier = Modifier.weight(1f),
            )
            PrimaryButton(
                label = stringResource(R.string.cards_got),
                onClick = {
                    store.setKnown(card.id, true)
                    // With skip-known on the card leaves the deck; the next
                    // one slides into this slot, so keep the index.
                    if (!skipKnown) index = (safeIndex + 1) % activeDeck.size
                    flipped = false
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun FlashCard(
    technique: Technique,
    isKnown: Boolean,
    flipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CardShell(
        modifier = modifier.heightIn(min = 320.dp),
        shape = Judo.Notch,
        container = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onFlip)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!flipped) {
                // FRONT: the illustration alone — picture first, name on the
                // back. No text: a well-displayed picture is the prompt.
                val bitmap = rememberTechniqueImage(technique.id)
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    // No illustration for this one: the meaning is the prompt.
                    Text(
                        text = technique.meaningText().replaceFirstChar { it.uppercase() },
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Tag(technique.category.display)
                        Tag(technique.group)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.cards_tap_reveal),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // BACK: the answer — Japanese name, meaning, knowledge.
                Text(
                    text = technique.kanji,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = technique.romaji,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = technique.meaningText(),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                BeltBadge(technique.belt)
                technique.factText()?.let { fact ->
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = fact,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isKnown) {
                    Spacer(Modifier.height(12.dp))
                    Tag(stringResource(R.string.cards_known), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}