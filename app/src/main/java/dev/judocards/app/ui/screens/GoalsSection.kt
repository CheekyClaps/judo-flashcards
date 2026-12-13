package dev.judocards.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.R
import dev.judocards.app.data.Belt
import dev.judocards.app.data.Goal
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.GhostButton
import dev.judocards.app.ui.components.SectionLabel
import dev.judocards.app.ui.meaningText
import java.util.UUID

private val goalBelts = listOf(Belt.YELLOW, Belt.ORANGE, Belt.GREEN, Belt.BLUE, Belt.BROWN)

/** Hard cap on sensei checklists, so the home screen stays scannable. */
private const val MAX_GOALS = 5

/**
 * The sensei checklist: named goals (belt presets or custom picks) with
 * per-technique done marks and a progress bar, on the home screen.
 */
@Composable
fun GoalsSection(store: Store, modifier: Modifier = Modifier) {
    val state by store.state.collectAsState()
    var newGoal by remember { mutableStateOf(false) }
    var openId by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(stringResource(R.string.goals_label))
        if (state.goals.isEmpty()) {
            Text(
                text = stringResource(R.string.goals_empty),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.goals.forEach { g ->
            val done = g.done.count { g.ids.contains(it) }
            CardShell(
                shape = MaterialTheme.shapes.largeIncreased,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openId = g.id },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(g.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "$done / ${g.ids.size}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { if (g.ids.isNotEmpty()) done.toFloat() / g.ids.size else 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (state.goals.size < MAX_GOALS) {
            GhostButton(
                label = stringResource(R.string.goals_new),
                onClick = { newGoal = true },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (newGoal) {
        NewGoalDialog(store = store, onDismiss = { newGoal = false })
    }
    val open = state.goals.firstOrNull { it.id == openId }
    if (open != null) {
        GoalDialog(store = store, goal = open, onDismiss = { openId = null })
    }
}

/** Techniques a belt preset starts with (cumulative, JBN mapping). */
private fun beltPreset(belt: Belt): Set<String> =
    Techniques.all.filter { t -> t.belt.rank in 0..belt.rank }.map { it.id }.toSet()

/**
 * Write your own goal: a name, a colour band that preselects its techniques,
 * and a searchable move list to select / de-select on top of that.
 */
@Composable
private fun NewGoalDialog(store: Store, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var belt by remember { mutableStateOf(Belt.YELLOW) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(beltPreset(Belt.YELLOW)) }
    // Switching belt re-seeds the preselection; manual picks reset with it.
    LaunchedEffect(belt) { selected = beltPreset(belt) }
    // Resolved in composable context so the onClick lambda can use it.
    val defaultName = stringResource(R.string.goals_default_name, stringResource(belt.labelRes))
    val shown = remember(query) {
        Techniques.all.filter { t ->
            query.isBlank() ||
                t.romaji.contains(query, true) ||
                t.kanji.contains(query) ||
                t.meaning.contains(query, true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(
                onClick = {
                    store.addGoal(
                        Goal(
                            id = UUID.randomUUID().toString(),
                            name = name.ifBlank { defaultName },
                            ids = selected.toList(),
                        ),
                    )
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.goals_create), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
        title = {
            Text(
                text = stringResource(R.string.goals_new_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.goals_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    goalBelts.forEach { b ->
                        FilterChip(
                            label = stringResource(b.labelRes),
                            selected = belt == b,
                            onClick = { belt = b },
                        )
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.search_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    shown.forEach { t ->
                        GoalRow(
                            technique = t,
                            done = selected.contains(t.id),
                            onClick = {
                                selected =
                                    if (selected.contains(t.id)) selected - t.id else selected + t.id
                            },
                        )
                    }
                }
            }
        },
    )
}

/** The checklist itself: tick what's learned, delete or extend the goal. */
@Composable
private fun GoalDialog(store: Store, goal: Goal, onDismiss: () -> Unit) {
    var adding by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } },
        title = {
            Text(
                text = goal.name,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            // The whole body scrolls (not just the list) so the add and
            // delete buttons at the bottom stay reachable on long lists.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.goals_done_count, goal.done.size, goal.ids.size),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                goal.ids.mapNotNull { Techniques.byId(it) }.forEach { t ->
                    GoalRow(
                        technique = t,
                        done = goal.done.contains(t.id),
                        onClick = { store.setGoalDone(goal.id, t.id, !goal.done.contains(t.id)) },
                    )
                }
                GhostButton(
                    label = stringResource(R.string.goals_add),
                    onClick = { adding = true },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        store.removeGoal(goal.id)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.largeIncreased,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.goals_delete), fontWeight = FontWeight.Bold)
                }
            }
        },
    )

    if (adding) {
        AddTechniquesDialog(store = store, goal = goal, onDismiss = { adding = false })
    }
}

@Composable
private fun GoalRow(technique: Technique, done: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = done, onCheckedChange = null)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(technique.romaji, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                "${technique.kanji} · ${technique.meaningText()}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** "The sensei wants to see particular things": pick extra techniques. */
@Composable
private fun AddTechniquesDialog(store: Store, goal: Goal, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf(setOf<String>()) }
    val candidates = Techniques.all.filter { !goal.ids.contains(it.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(
                onClick = {
                    store.extendGoal(goal.id, selected.toList())
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.goals_add_count, selected.size), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
        title = {
            Text(
                text = stringResource(R.string.goals_add_title),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    candidates.forEach { t ->
                        GoalRow(
                            technique = t,
                            done = selected.contains(t.id),
                            onClick = {
                                selected =
                                    if (selected.contains(t.id)) selected - t.id else selected + t.id
                            },
                        )
                    }
                }
            }
        },
    )
}