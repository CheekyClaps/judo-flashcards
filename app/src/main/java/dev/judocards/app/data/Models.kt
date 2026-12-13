package dev.judocards.app.data

import kotlinx.serialization.Serializable

/**
 * JBN belt ladder. `rank` increases as a judoka advances, so a kyu deck for belt
 * X is every technique whose belt rank is <= X's rank (cumulative — what a
 * student at that grade is expected to know). The 1e dan (black) deck is the set
 * of techniques graded at that dan — the waza beyond the kyu exams — and is not
 * cumulative. [Belt.NONE] is only the "all belts" filter sentinel.
 */
@Serializable
enum class Belt(
    val label: String,
    val labelRes: Int,
    val kyu: String,
    /** JBN minimum age for the grade (docs/grading.md); "—" where none. */
    val minAge: String,
    val rank: Int,
) {
    NONE("no grade", dev.judocards.app.R.string.belt_none, "", "—", -1),
    WHITE("white", dev.judocards.app.R.string.belt_white, "6e kyu", "—", 0),
    YELLOW("yellow", dev.judocards.app.R.string.belt_yellow, "5e kyu", "6–7", 1),
    ORANGE("orange", dev.judocards.app.R.string.belt_orange, "4e kyu", "7–8", 2),
    GREEN("green", dev.judocards.app.R.string.belt_green, "3e kyu", "9–10", 3),
    BLUE("blue", dev.judocards.app.R.string.belt_blue, "2e kyu", "10–11", 4),
    BROWN("brown", dev.judocards.app.R.string.belt_brown, "1e kyu", "11–12", 5),
    BLACK("black", dev.judocards.app.R.string.belt_black, "1e dan", "16+", 6),
}

/** Top-level category, used for the reference-page category filter. Named in Japanese. */
enum class Category(val label: String, val kanji: String) {
    NAGE("Nage-waza", "投技"),
    KATAME("Katame-waza", "固技"),
    KATA("Kata", "形"),
    UKEMI("Ukemi", "受け身"),
    ;

    /** Romaji + kanji, e.g. "Nage-waza 投技" — for rows and tags with room to spare. */
    val display: String get() = "$label $kanji"
}

/** Cross-cutting markers. LEG_GRAB / FORBIDDEN / RETIRED drive the "old school" filter. */
enum class TechFlag { LEG_GRAB, FORBIDDEN, RETIRED, NEW_2017 }

@Serializable
data class Technique(
    val id: String,
    val romaji: String,
    val kanji: String,
    val meaning: String,
    val category: Category,
    /** Sub-group: Gokyo group for throws, osaekomi/shime/kansetsu for ground, etc. */
    val group: String,
    val belt: Belt = Belt.NONE,
    val flags: Set<TechFlag> = emptySet(),
    /** One piece of cool knowledge, shown when the card is opened. */
    val fact: String? = null,
) {
    val isOldSchool: Boolean
        get() = flags.any { it == TechFlag.LEG_GRAB || it == TechFlag.FORBIDDEN || it == TechFlag.RETIRED }
}

/** A deck selection: a belt scope (cumulative) and/or a category, or everything. */
data class DeckFilter(
    val belt: Belt = Belt.NONE, // Belt.NONE here means "all belts"
    val category: Category? = null, // null means "all categories"
    val oldSchoolOnly: Boolean = false,
) {
    fun matches(t: Technique): Boolean {
        if (oldSchoolOnly && !t.isOldSchool) return false
        if (category != null && t.category != category) return false
        // 1e dan is its own deck: the waza graded at that dan, not cumulative.
        if (belt == Belt.BLACK) return t.belt == Belt.BLACK
        if (belt != Belt.NONE && (t.belt.rank < 0 || t.belt.rank > belt.rank)) return false
        return true
    }
}
/** Light/dark preference, persisted in the store. */
enum class ThemeMode(val labelRes: Int) {
    DARK(dev.judocards.app.R.string.theme_dark),
    LIGHT(dev.judocards.app.R.string.theme_light),
    SYSTEM(dev.judocards.app.R.string.theme_system),
}

/** A sensei-set checklist: a named list of techniques to learn, with done marks. */
@Serializable
data class Goal(
    val id: String,
    val name: String,
    val ids: List<String>,
    val done: MutableSet<String> = mutableSetOf(),
)
