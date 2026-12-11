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
    var themeMode: ThemeMode = ThemeMode.DARK,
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

    val knownCount: Int get() = _state.value.known.size
}