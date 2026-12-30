package com.moaz.mofakera

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StoreTest {

    private fun store(): NotesStore =
        NotesStore(ApplicationProvider.getApplicationContext<Context>())

    @Test
    fun createReadUpdateDelete() {
        val s = store()
        assertEquals(0, s.notes.value.size)

        val n = s.create("مذاكرة رياضة\nالساعة 6")!!
        assertEquals(1, s.notes.value.size)
        assertEquals("مذاكرة رياضة", n.title)

        s.updateText(n.id, "مذاكرة رياضة\nالساعة 7")
        assertTrue(s.notes.value.first().body.contains("الساعة 7"))

        s.delete(n.id)
        assertEquals(0, s.notes.value.size)
        assertNull(s.get(n.id))
    }

    @Test
    fun blankNotesAreIgnored() {
        val s = store()
        assertNull(s.create("   \n  "))
        assertEquals(0, s.notes.value.size)
    }

    @Test
    fun emptyingAnExistingNoteDeletesIt() {
        val s = store()
        val n = s.create("حاجة")!!
        s.updateText(n.id, "")
        assertEquals(0, s.notes.value.size)
    }

    @Test
    fun pinnedGoesFirstThenNewest() {
        val s = store()
        val a = s.create("أول مفكرة")!!
        Thread.sleep(5)
        val b = s.create("تاني مفكرة")!!
        Thread.sleep(5)
        val c = s.create("تالت مفكرة")!!

        assertEquals(listOf(c.id, b.id, a.id), s.notes.value.map { it.id })

        s.togglePin(a.id)
        assertEquals(listOf(a.id, c.id, b.id), s.notes.value.map { it.id })
        assertTrue(s.get(a.id)!!.pinned)
    }

    @Test
    fun survivesAppRestart() {
        val first = store()
        val n = first.create("فكرة تطبيق\nيحسب المصاريف")!!
        first.togglePin(n.id)

        // متجر جديد = قراءة من التخزين من الأول، زي فتح التطبيق بعد قفله.
        val second = store()
        assertEquals(1, second.notes.value.size)
        assertEquals("فكرة تطبيق", second.notes.value.first().title)
        assertTrue(second.notes.value.first().pinned)
        assertNotNull(second.get(n.id))
    }
}
