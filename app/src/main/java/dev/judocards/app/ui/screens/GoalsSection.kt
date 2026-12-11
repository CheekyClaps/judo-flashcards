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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.judocards.app.data.Belt
import dev.judocards.app.data.Goal
import dev.judocards.app.data.Store
import dev.judocards.app.data.Technique
import dev.judocards.app.data.Techniques
import dev.judocards.app.ui.components.CardShell
import dev.judocards.app.ui.components.FilterChip
import dev.judocards.app.ui.components.GhostButton
import dev.judocards.app.ui.components.SectionLabel
import java.util.UUID

private val goalBelts = listOf(Belt.YELLOW, Belt.ORANGE, Belt.GREEN, Belt.BLUE, Belt.BROWN)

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
        SectionLabel("GOALS")
        if (state.goals.isEmpty()) {
            Text(
                text = "No goals yet — the checklist your sensei sets lives here.",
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
        GhostButton(label = "new goal", onClick = { newGoal = true })
    }

    if (newGoal) {
        NewGoalDialog(store = store, onDismiss = { newGoal = false })
    }
    val open = state.goals.firstOrNull { it.id == openId }
    if (open != null) {
        GoalDialog(store = store, goal = open, onDismiss = { openId = null })
    }
}

/** Name + belt preset (cumulative, JBN mapping); the list can grow after. */
@Composable
private fun NewGoalDialog(store: Store, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var belt by remember { mutableStateOf(Belt.YELLOW) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        confirmButton = {
            TextButton(
                onClick = {
                    val ids = Techniques.all.filter { t -> t.belt.rank in 0..belt.rank }.map { it.id }
                    store.addGoal(
                        Goal(
                            id = UUID.randomUUID().toString(),
                            name = name.ifBlank { "${belt.label} belt goals" },
                            ids = ids,
                        ),
                    )
                    onDismiss()
                },
            ) {
                Text("CREATE", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } },
        title = {
            Text(
                text = "New goal",
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("name (e.g. what my sensei wants)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "Belt (cumulative list, JBN mapping):",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    goalBelts.forEach { b ->
                        FilterChip(
                            label = b.label,
                            selected = belt == b,
                            onClick = { belt = b },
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
        confirmButton = { TextButton(onClick = onDismiss) { Text("CLOSE") } },
        dismissButton = {
            TextButton(
                onClick = {
                    store.removeGoal(goal.id)
                    onDismiss()
                },
            ) {
                Text("DELETE")
            }
        },
        title = {
            Text(
                text = goal.name,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${goal.done.size} / ${goal.ids.size} done — tap a line to tick it.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    goal.ids.mapNotNull { Techniques.byId(it) }.forEach { t ->
                        GoalRow(
                            technique = t,
                            done = goal.done.contains(t.id),
                            onClick = { store.setGoalDone(goal.id, t.id, !goal.done.contains(t.id)) },
                        )
                    }
                }
                GhostButton(label = "add techniques", onClick = { adding = true })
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
                "${technique.kanji} · ${technique.meaning}",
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
                Text("ADD ${selected.size}", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } },
        title = {
            Text(
                text = "Add techniques",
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