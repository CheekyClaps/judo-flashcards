package dev.judocards.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.R
import dev.judocards.app.data.Belt
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.data.TestResult
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.GhostButton
import dev.judocards.app.ui.components.PrimaryButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.components.rememberTechniqueImage
import dev.judocards.app.ui.meaningText
import java.time.LocalDate

private enum class Phase { SETUP, TESTING, RESULTS }

private val lengths = listOf(15, 50, 100)
private val testBelts = listOf(Belt.NONE, Belt.YELLOW, Belt.ORANGE, Belt.GREEN, Belt.BLUE, Belt.BROWN)

private data class Question(
    val technique: Technique,
    val options: List<String>,
    val correctIndex: Int,
)

/**
 * Build exactly [length] questions by cycling the shuffled deck (a 100-question
 * test on a small belt deck repeats techniques — that is fine, repetition is the
 * point), then shuffle the result. Distractors are biased towards the same
 * category first, so wrong answers are plausible rather than random.
 */
private fun buildQuestions(deck: List<Technique>, length: Int): List<Question> {
    if (deck.isEmpty()) return emptyList()
    val shuffled = deck.shuffled()
    val all = Techniques.all
    val questions = ArrayList<Question>(length)
    for (i in 0 until length) {
        val t = shuffled[i % shuffled.size]
        val sameCat = all.filter { it.id != t.id && it.category == t.category }.shuffled()
        val other = all.filter { it.id != t.id && it.category != t.category }.shuffled()
        val distractors = (sameCat + other).take(3)
        val options = (listOf(t) + distractors).shuffled()
        questions.add(Question(t, options.map { it.romaji }, options.indexOfFirst { it.id == t.id }))
    }
    return questions.shuffled()
}

@StringRes
private fun gradeFor(pct: Int): Int = when {
    pct >= 90 -> R.string.test_grade_excellent
    pct >= 75 -> R.string.test_grade_good
    pct >= 60 -> R.string.test_grade_close
    else -> R.string.test_grade_work
}

@Composable
fun TestScreen(store: Store, modifier: Modifier = Modifier, onQuickStart: (Int) -> Unit = {}) {
    var phase by remember { mutableStateOf(Phase.SETUP) }
    var length by remember { mutableStateOf(15) }
    var belt by remember { mutableStateOf(Belt.NONE) }
    var questions by remember { mutableStateOf<List<Question>>(emptyList()) }
    var index by remember { mutableStateOf(0) }
    var answered by remember { mutableStateOf<Int?>(null) }
    var correct by remember { mutableStateOf(0) }
    var wrongIds by remember { mutableStateOf<List<String>>(emptyList()) }

    fun deckFor(b: Belt): List<Technique> =
        Techniques.all.filter { t -> b == Belt.NONE || t.belt.rank in 0..b.rank }

    fun startTest() {
        questions = buildQuestions(deckFor(belt), length)
        index = 0
        answered = null
        correct = 0
        wrongIds = emptyList()
        phase = Phase.TESTING
    }

    fun answer(i: Int) {
        val q = questions.getOrNull(index) ?: return
        if (answered != null) return
        answered = i
        if (i == q.correctIndex) correct++ else wrongIds = wrongIds + q.technique.id
    }

    fun finishTest() {
        val total = questions.size
        store.addResult(
            TestResult(
                epochDay = LocalDate.now().toEpochDay(),
                scope = if (belt == Belt.NONE) "all belts" else "${belt.label} belt",
                total = total,
                correct = correct,
                wrongIds = wrongIds,
            )
        )
        phase = Phase.RESULTS
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.test_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
        )

        when (phase) {
            Phase.SETUP -> {
                SectionLabel(stringResource(R.string.test_length))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    lengths.forEach { n ->
                        FilterChip(
                            label = stringResource(R.string.test_n_questions, n),
                            selected = length == n,
                            onClick = { length = n },
                        )
                    }
                }
                SectionLabel(stringResource(R.string.test_belt_scope))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(testBelts) { b ->
                        FilterChip(
                            label = if (b == Belt.NONE) stringResource(R.string.belt_all) else stringResource(b.labelRes),
                            selected = belt == b,
                            onClick = { belt = b },
                        )
                    }
                }
                val deckSize = deckFor(belt).size
                Text(
                    text = stringResource(R.string.test_deck, deckSize) +
                        if (length > deckSize) stringResource(R.string.test_repeat, length) else "",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PrimaryButton(label = stringResource(R.string.test_start), onClick = { startTest() })
            }

            Phase.TESTING -> {
                val q = questions.getOrNull(index)
                if (q == null) {
                    // Safety net: index should never outrun the question list.
                    Text(
                        stringResource(R.string.test_something_wrong),
                        color = MaterialTheme.colorScheme.error,
                    )
                    PrimaryButton(label = stringResource(R.string.test_back_setup), onClick = { phase = Phase.SETUP })
                } else {
                    LinearProgressIndicator(
                        progress = { (index + if (answered != null) 1 else 0).toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.test_question, index + 1, questions.size, correct),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    CardShell(shape = MaterialTheme.shapes.largeIncreased) {
                        // The prompt is the picture when one exists (the stills
                        // are cropped name-free); the meaning is the fallback.
                        val bitmap = rememberTechniqueImage(q.technique.id)
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 260.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.test_what_called),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                text = q.technique.meaningText().replaceFirstChar { it.uppercase() },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.test_which_name),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    q.options.forEachIndexed { i, option ->
                        val revealed = answered != null
                        val isCorrect = i == q.correctIndex
                        val isSelected = answered == i
                        val bg = when {
                            !revealed -> MaterialTheme.colorScheme.surfaceContainer
                            isCorrect -> Color(0xFF2E7D32)
                            isSelected -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.surfaceContainer
                        }
                        val fg = when {
                            revealed && (isCorrect || isSelected) -> Color.White
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = answered == null) { answer(i) },
                        ) {
                            CardShell(
                                modifier = Modifier.fillMaxWidth(),
                                container = bg,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = option,
                                    fontSize = 16.sp,
                                    fontWeight = if (revealed && (isCorrect || isSelected)) FontWeight.Bold else FontWeight.Medium,
                                    color = fg,
                                )
                            }
                        }
                    }

                    if (answered != null) {
                        if (index < questions.size - 1) {
                            PrimaryButton(label = stringResource(R.string.test_next), onClick = { index++; answered = null })
                        } else {
                            PrimaryButton(label = stringResource(R.string.test_results), onClick = { finishTest() })
                        }
                    }
                }
            }

            Phase.RESULTS -> {
                val total = questions.size
                val pct = if (total > 0) correct * 100 / total else 0
                CardShell(shape = MaterialTheme.shapes.largeIncreased) {
                    SectionLabel(
                        if (belt == Belt.NONE) {
                            stringResource(R.string.test_all_belts)
                        } else {
                            stringResource(R.string.test_belt_test, stringResource(belt.labelRes).uppercase())
                        },
                    )
                    Text(
                        text = "$correct / $total",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.test_grade, pct, stringResource(gradeFor(pct))),
                        fontSize = 15.sp,
                    )
                }

                if (wrongIds.isNotEmpty()) {
                    SectionLabel(stringResource(R.string.test_review))
                    wrongIds.distinct().forEach { id ->
                        val t = Techniques.byId(id) ?: return@forEach
                        CardShell(
                            modifier = Modifier.fillMaxWidth(),
                            container = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Text("${t.romaji} · ${t.kanji}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(t.meaningText(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                PrimaryButton(label = stringResource(R.string.test_new), onClick = { phase = Phase.SETUP })
                GhostButton(label = stringResource(R.string.test_back_cards), onClick = { onQuickStart(1) })
            }
        }
    }
}