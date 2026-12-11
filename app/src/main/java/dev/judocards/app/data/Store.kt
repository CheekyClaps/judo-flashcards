package dev.judocards.app.data

import android.content.Context
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One finished test, kept so the grade history survives a restart. */
@Serializable
data class TestResult(
    val epochDay: Long,
    val scope: String,
    val total: Int,
    val correct: Int,
    val wrongIds: List<String> = emptyList(),
)

@Serializable
data class AppState(
    val known: MutableSet<String> = mutableSetOf(),
    val results: MutableList<TestResult> = mutableListOf(),
    var themeMode: ThemeMode = ThemeMode.LIGHT,
    val goals: MutableList<Goal> = mutableListOf(),
)

/**
 * One JSON file in app-private storage, written through kotlinx.serialization —
 * the same deliberately simple pattern as the Dirty Sets app. No Room, no KSP.
 */
class Store(context: Context) {

    private val file = File(context.filesDir, "judocards.json")
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private fun load(): AppState = runCatching {
        if (file.exists()) json.decodeFromString<AppState>(file.readText()) else AppState()
    }.getOrDefault(AppState())

    private fun update(transform: (AppState) -> Unit) {
        val current = _state.value
        val next = current.copy(
            known = current.known.toMutableSet(),
            results = current.results.toMutableList(),
            // Fresh list instance: mutating the shared one in place would keep
            // AppState.equals() true and StateFlow would drop the emission.
            goals = current.goals.toMutableList(),
        )
        transform(next)
        _state.value = next
        runCatching { file.writeText(json.encodeToString(AppState.serializer(), next)) }
    }

    fun setKnown(id: String, known: Boolean) = update { s ->
        if (known) s.known.add(id) else s.known.remove(id)
    }

    fun addResult(result: TestResult) = update { s -> s.results.add(result) }

    fun setThemeMode(mode: ThemeMode) = update { s -> s.themeMode = mode }

    fun addGoal(goal: Goal) = update { s -> s.goals.add(goal) }

    fun removeGoal(goalId: String) = update { s -> s.goals.removeAll { it.id == goalId } }

    fun setGoalDone(goalId: String, techniqueId: String, done: Boolean) = update { s ->
        val i = s.goals.indexOfFirst { it.id == goalId }
        if (i >= 0) {
            // Replace the Goal instead of mutating it in place: AppState is a
            // data class and StateFlow drops emissions whose equals() matches,
            // so an in-place mutation of a shared nested object is invisible.
            val g = s.goals[i]
            val nextDone = g.done.toMutableSet()
            if (done) nextDone.add(techniqueId) else nextDone.remove(techniqueId)
            s.goals[i] = g.copy(done = nextDone)
        }
    }

    fun extendGoal(goalId: String, ids: List<String>) = update { s ->
        val i = s.goals.indexOfFirst { it.id == goalId }
        if (i >= 0) s.goals[i] = s.goals[i].copy(ids = s.goals[i].ids + ids)
    }

    val knownCount: Int get() = _state.value.known.size
}