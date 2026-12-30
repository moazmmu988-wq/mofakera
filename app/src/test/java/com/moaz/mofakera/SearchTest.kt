package com.moaz.mofakera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTest {

    private fun note(body: String) = Note("1", body, 0L, 0L)

    @Test
    fun normalizesAlefVariants() {
        assertEquals("احمد", normalizeArabic("أحمد"))
        assertEquals("اسلام", normalizeArabic("إسلام"))
        assertEquals("امال", normalizeArabic("آمال"))
    }

    @Test
    fun stripsTashkeelAndTatweel() {
        assertEquals("مذاكره", normalizeArabic("مُذَاكَرَة"))
        assertEquals("كتاب", normalizeArabic("كتـــاب"))
    }

    @Test
    fun unifiesYehAndTehMarbuta() {
        assertEquals("رياضه", normalizeArabic("رياضة"))
        assertEquals("مصطفي", normalizeArabic("مصطفى"))
    }

    @Test
    fun findsNoteWithDifferentSpelling() {
        val n = note("مذاكرة رياضة كل يوم الساعة 6")
        assertTrue(matchesQuery(n, "رياضه"))
        assertTrue(matchesQuery(n, "مذاكره"))
        assertTrue(matchesQuery(n, "الساعه 6"))
    }

    @Test
    fun multiWordQueryNeedsEveryWord() {
        val n = note("قايمة مشتريات\nلبن وعيش وجبنة")
        assertTrue(matchesQuery(n, "لبن جبنة"))
        assertFalse(matchesQuery(n, "لبن شوكولاتة"))
    }

    @Test
    fun emptyQueryMatchesEverything() {
        assertTrue(matchesQuery(note("أي حاجة"), ""))
        assertTrue(matchesQuery(note("أي حاجة"), "   "))
    }

    @Test
    fun filterKeepsOrder() {
        val a = Note("a", "مذاكرة رياضة", 3L, 3L)
        val b = Note("b", "قايمة مشتريات", 2L, 2L)
        val c = Note("c", "فكرة تطبيق", 1L, 1L)
        val list = NotesStore.order(listOf(a, b, c))
        assertEquals(listOf("a", "b", "c"), list.map { it.id })
        assertEquals(listOf("a"), filterNotes(list, "مذاكره").map { it.id })
    }

    @Test
    fun titleIsFirstNonBlankLine() {
        assertEquals("قايمة مشتريات", titleOf("\n\n  قايمة مشتريات  \nلبن"))
        assertEquals("مفكرة بدون عنوان", titleOf("   \n  "))
    }

    @Test
    fun previewSkipsTitle() {
        assertEquals("لبن وعيش", previewOf("قايمة مشتريات\nلبن\nوعيش"))
        assertEquals("", previewOf("سطر واحد بس"))
    }
}
