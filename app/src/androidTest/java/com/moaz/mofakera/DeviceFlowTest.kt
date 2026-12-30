package com.moaz.mofakera

import android.content.Context
import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * بيمشي على التطبيق الحقيقي على جهاز/محاكي أندرويد: كتابة عربي، حفظ، بحث،
 * تعديل، تثبيت، حذف بتأكيد، وإعادة فتح. وبيحفظ صور من الشاشة.
 */
@RunWith(AndroidJUnit4::class)
class DeviceFlowTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val ctx: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun clean() {
        ctx.getSharedPreferences("mofakera_v1", Context.MODE_PRIVATE).edit().clear().commit()
    }

    /**
     * صورة من شاشة الجهاز نفسه. وبتنسخ بره مجلد التطبيق كمان، لأن
     * التطبيق بيتشال في آخر الاختبار وملفاته معاه.
     */
    private fun shot(name: String) {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        val bitmap = ui.takeScreenshot() ?: return
        val dir = File(ctx.getExternalFilesDir(null), "shots").apply { mkdirs() }
        val file = File(dir, "$name.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        val pfd: ParcelFileDescriptor = ui.executeShellCommand(
            "mkdir -p /data/local/tmp/mofakera-shots && cp " + file.absolutePath +
                " /data/local/tmp/mofakera-shots/" + name + ".png"
        )
        runCatching { ParcelFileDescriptor.AutoCloseInputStream(pfd).use { it.readBytes() } }
    }

    private fun store() = NotesStore(ctx)

    @Test
    fun writeSearchEditPinDeleteAndReopen() {
        compose.onNodeWithText("مفكراتك فاضية").assertIsDisplayed()
        shot("01-empty")

        // 1. مفكرة جديدة بالعربي
        compose.onNodeWithTag("fab_new").performClick()
        compose.waitForIdle()
        shot("02-new-note")
        compose.onNodeWithTag("editor_field").performTextInput("مذاكرة رياضة كل يوم الساعة 6\nالمكان: النادي، وبعدين فطار")
        compose.waitForIdle()
        shot("03-typing")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        assertEquals(1, store().notes.value.size)
        shot("04-one-note")

        // 2. مفكرة تانية وتالتة
        compose.onNodeWithTag("fab_new").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("editor_field").performTextInput("قايمة مشتريات\nلبن وعيش وجبنة وبيض")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()

        compose.onNodeWithTag("fab_new").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("editor_field").performTextInput("فكرة تطبيق\nتطبيق يحسب المصاريف اليومية")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        assertEquals(3, store().notes.value.size)
        shot("05-three-notes")

        // 3. البحث بإملاء مختلف: رياضه بدل رياضة
        compose.onNodeWithTag("search").performTextInput("رياضه")
        compose.waitForIdle()
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        compose.onNodeWithText("قايمة مشتريات").assertDoesNotExist()
        shot("06-search")
        compose.onNodeWithTag("search_clear").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("قايمة مشتريات").assertIsDisplayed()

        // 4. تعديل
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("editor_field").performTextInput(" وبعدين فطار")
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        assertTrue(store().notes.value.any { it.body.contains("وبعدين فطار") })

        // 5. تثبيت
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pin").performClick()
        compose.onNodeWithTag("save").performClick()
        compose.waitForIdle()
        assertTrue(store().notes.value.first().pinned)
        assertEquals("مذاكرة رياضة كل يوم الساعة 6", store().notes.value.first().title)
        shot("07-pinned")

        // 6. حذف: إلغاء الأول، وبعدين تأكيد
        compose.onNodeWithText("فكرة تطبيق").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("delete").performClick()
        compose.onNodeWithText("تحذف المفكرة؟").assertIsDisplayed()
        shot("08-delete-confirm")
        compose.onNodeWithTag("cancel_delete").performClick()
        compose.waitForIdle()
        assertEquals(3, store().notes.value.size)

        compose.onNodeWithTag("delete").performClick()
        compose.onNodeWithTag("confirm_delete").performClick()
        compose.waitForIdle()
        assertEquals(2, store().notes.value.size)
        assertFalse(store().notes.value.any { it.title == "فكرة تطبيق" })
        shot("09-after-delete")

        // 7. قفل وفتح: قراءة من التخزين من جديد + إعادة بناء الشاشة
        val fromDisk = store()
        assertEquals(2, fromDisk.notes.value.size)
        assertTrue(fromDisk.notes.value.first().pinned)
        assertTrue(fromDisk.notes.value.first().body.contains("وبعدين فطار"))

        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        shot("10-reopened")
    }
}
