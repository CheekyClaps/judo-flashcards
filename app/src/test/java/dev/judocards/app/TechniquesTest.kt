package dev.judocards.app

import dev.judocards.app.data.Belt
import dev.judocards.app.data.Category
import dev.judocards.app.data.DeckFilter
import dev.judocards.app.data.Techniques
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the deck against data drift: the counts and the belt mapping come from
 * docs/techniques.md and docs/grading.md (JBN kyu exam guidelines), so a typo in
 * Techniques.kt should fail here, not on the mat.
 */
class TechniquesTest {

    @Test
    fun deckHas112UniqueTechniques() {
        assertEquals(112, Techniques.all.size)
        assertEquals(Techniques.all.size, Techniques.all.map { it.id }.distinct().size)
        assertEquals(Techniques.all.size, Techniques.all.map { it.romaji }.distinct().size)
    }

    @Test
    fun categoryCountsMatchTheDocs() {
        assertEquals(68, Techniques.all.count { it.category == Category.NAGE })
        assertEquals(32, Techniques.all.count { it.category == Category.KATAME })
        assertEquals(7, Techniques.all.count { it.category == Category.KATA })
        assertEquals(5, Techniques.all.count { it.category == Category.UKEMI })
    }

    @Test
    fun everyTechniqueHasKanjiAndMeaning() {
        Techniques.all.forEach { t ->
            assertTrue("${t.id} missing kanji", t.kanji.isNotBlank())
            assertTrue("${t.id} missing meaning", t.meaning.isNotBlank())
            assertTrue("${t.id} missing group", t.group.isNotBlank())
        }
    }

    @Test
    fun beltDecksAreCumulative() {
        val yellow = Techniques.all.filter { DeckFilter(belt = Belt.YELLOW).matches(it) }
        // 5e kyu per the JBN guidelines: 5 throws, 3 pins, 2 locks, 2 chokes, 5 ukemi.
        assertEquals(17, yellow.size)
        assertTrue(yellow.any { it.id == "o-soto-gari" })
        assertTrue(yellow.none { it.id == "tomoe-nage" }) // orange
        assertTrue(yellow.none { it.id == "uchi-mata" }) // brown
        assertTrue(yellow.none { it.belt.rank < 0 }) // ungraded never in a belt deck

        val orange = Techniques.all.filter { DeckFilter(belt = Belt.ORANGE).matches(it) }
        assertEquals(22, orange.size)
        assertTrue(orange.any { it.id == "tomoe-nage" })
    }

    @Test
    fun allBeltsDeckIncludesUngradedTechniques() {
        val all = Techniques.all.filter { DeckFilter().matches(it) }
        assertEquals(Techniques.all.size, all.size)
    }

    @Test
    fun blackBeltDeckIsTheBeyondKyuTechniques() {
        val black = Techniques.all.filter { DeckFilter(belt = Belt.BLACK).matches(it) }
        // The 1e dan deck is exactly the techniques graded black, never a kyu waza.
        assertEquals(Techniques.all.count { it.belt == Belt.BLACK }, black.size)
        assertTrue(black.none { it.belt.rank in 0..5 })
        // Kyu decks never include the 1e dan waza.
        val brown = Techniques.all.filter { DeckFilter(belt = Belt.BROWN).matches(it) }
        assertTrue(brown.none { it.belt == Belt.BLACK })
    }

    @Test
    fun oldSchoolFilterFindsLegGrabsAndBannedWaza() {
        val oldSchool = Techniques.all.filter { it.isOldSchool }
        assertTrue(oldSchool.any { it.id == "kuchiki-taoshi" })
        assertTrue(oldSchool.any { it.id == "kani-basami" })
        assertTrue(oldSchool.none { it.id == "o-goshi" })
    }
}