package com.moaz.mofakera

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** بيعدّي على الشاشة الحقيقية: كتابة عربي، حفظ، بحث، تعديل، حذف، وبقاء بعد إعادة الفتح. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class FlowTest {

    @get:Rule
    val compose = createComposeRule()

    private fun newStore() = NotesStore(ApplicationProvider.getApplicationContext<Context>())

    @Test
    fun fullNoteLifecycle() {
        val store = newStore()
        compose.setContent { MofakeraTheme { MofakeraApp(store) } }

        compose.onNodeWithText("مفكراتك فاضية").assertIsDisplayed()

        // مفكرة جديدة
        compose.onNodeWithTag("fab_new").performClick()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithTag("editor_field").performTextInput("مذاكرة رياضة كل يوم الساعة 6\nالمكان: النادي")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()

        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        assertEquals(1, store.notes.value.size)

        // مفكرة تانية، عشان البحث يبقى له معنى
        compose.onNodeWithTag("fab_new").performClick()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithTag("editor_field").performTextInput("قايمة مشتريات\nلبن وعيش وجبنة")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        assertEquals(2, store.notes.value.size)

        // الأحدث فوق
        assertEquals("قايمة مشتريات", store.notes.value.first().title)

        // بحث بإملاء مختلف: رياضه بدل رياضة
        compose.onNodeWithTag("search").performTextInput("رياضه")
        compose.waitForIdle()
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        compose.onNodeWithText("قايمة مشتريات").assertDoesNotExist()

        compose.onNodeWithTag("search_clear").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("قايمة مشتريات").assertIsDisplayed()

        // تعديل
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").performClick()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithTag("editor_field").performTextInput(" وبعدين فطار")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        assertTrue(store.notes.value.any { it.body.contains("وبعدين فطار") })

        // تثبيت
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").performClick()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithTag("pin").performClick()
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        assertTrue(store.notes.value.first().pinned)
        assertEquals("مذاكرة رياضة كل يوم الساعة 6", store.notes.value.first().title)

        // حذف بتأكيد
        compose.onNodeWithText("قايمة مشتريات").performClick()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithTag("delete").performClick()
        compose.onNodeWithText("تحذف المفكرة؟").assertIsDisplayed()
        compose.onNodeWithTag("cancel_delete").performClick()
        compose.waitForIdle()
        assertEquals(2, store.notes.value.size)

        compose.onNodeWithTag("delete").performClick()
        compose.onNodeWithTag("confirm_delete").performClick()
        compose.waitForIdle()
        assertEquals(1, store.notes.value.size)
        assertFalse(store.notes.value.any { it.title == "قايمة مشتريات" })

        // قفل وفتح من جديد: القراءة من التخزين
        val reopened = newStore()
        assertEquals(1, reopened.notes.value.size)
        assertTrue(reopened.notes.value.first().body.contains("وبعدين فطار"))
        assertTrue(reopened.notes.value.first().pinned)
    }
}
