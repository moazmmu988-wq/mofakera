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
 * تعديل، تثبيت، حذف بتأكيد، وإعادة فتح. وبيحفظ صور من شاشة الجهاز.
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

    private fun saveTo(file: File, bitmap: Bitmap) {
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
    }

    /**
     * صورة من شاشة الجهاز نفسه. بتتحفظ في مكانين: جوه مجلد التطبيق
     * (مقروء من بره بـ run-as لأن نسخة الاختبار debuggable)، ومحاولة في
     * /data/local/tmp كمان.
     */
    private fun shot(name: String) {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        val bitmap = ui.takeScreenshot() ?: return

        saveTo(File(File(ctx.filesDir, "shots"), "$name.png"), bitmap)
        runCatching { saveTo(File(File(ctx.getExternalFilesDir(null), "shots"), "$name.png"), bitmap) }
        runCatching {
            ui.executeShellCommand("mkdir -p /data/local/tmp/mofakera-shots").use { pfd ->
                ParcelFileDescriptor.AutoCloseInputStream(pfd).readBytes()
            }
            val pipe = ui.executeShellCommand("cat > /data/local/tmp/mofakera-shots/$name.png")
            FileOutputStream(pipe.fileDescriptor).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            pipe.close()
        }
        bitmap.recycle()
    }

    private fun store() = NotesStore(ctx)

    /** الكتابة على الجهاز ممكن تلاقي الكيبورد لسه متوصلش، فبنعيد المحاولة. */
    private fun type(text: String, tag: String = "editor_field") {
        var last: Throwable? = null
        repeat(4) {
            try {
                compose.onNodeWithTag(tag).performClick()
                compose.waitForIdle()
                Thread.sleep(400)
                compose.onNodeWithTag(tag).performTextInput(text)
                compose.waitForIdle()
                return
            } catch (t: Throwable) {
                last = t
                Thread.sleep(700)
            }
        }
        throw AssertionError("could not type into $tag", last)
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
        Thread.sleep(300)
    }

    @Test
    fun writeSearchEditPinDeleteAndReopen() {
        compose.onNodeWithText("مفكراتك فاضية").assertIsDisplayed()
        shot("01-empty")

        // 1. مفكرة جديدة بالعربي
        tap("fab_new")
        shot("02-new-note")
        type("مذاكرة رياضة كل يوم الساعة 6\nالمكان: النادي، وبعدين فطار")
        shot("03-typing")
        tap("save")
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        assertEquals(1, store().notes.value.size)
        shot("04-one-note")

        // 2. مفكرة تانية وتالتة
        tap("fab_new")
        type("قايمة مشتريات\nلبن وعيش وجبنة وبيض")
        tap("save")

        tap("fab_new")
        type("فكرة تطبيق\nتطبيق يحسب المصاريف اليومية")
        tap("save")
        assertEquals(3, store().notes.value.size)
        shot("05-three-notes")

        // 3. البحث بإملاء مختلف: رياضه بدل رياضة
        type("رياضه", "search")
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").assertIsDisplayed()
        compose.onNodeWithText("قايمة مشتريات").assertDoesNotExist()
        shot("06-search")
        tap("search_clear")
        compose.onNodeWithText("قايمة مشتريات").assertIsDisplayed()

        // 4. تعديل
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").performClick()
        compose.waitForIdle()
        Thread.sleep(400)
        type(" وبعدين فطار")
        tap("save")
        assertTrue(store().notes.value.any { it.body.contains("وبعدين فطار") })

        // 5. تثبيت
        compose.onNodeWithText("مذاكرة رياضة كل يوم الساعة 6").performClick()
        compose.waitForIdle()
        Thread.sleep(400)
        tap("pin")
        tap("save")
        assertTrue(store().notes.value.first().pinned)
        assertEquals("مذاكرة رياضة كل يوم الساعة 6", store().notes.value.first().title)
        shot("07-pinned")

        // 6. حذف: إلغاء الأول، وبعدين تأكيد
        compose.onNodeWithText("فكرة تطبيق").performClick()
        compose.waitForIdle()
        Thread.sleep(400)
        tap("delete")
        compose.onNodeWithText("تحذف المفكرة؟").assertIsDisplayed()
        shot("08-delete-confirm")
        tap("cancel_delete")
        assertEquals(3, store().notes.value.size)

        tap("delete")
        tap("confirm_delete")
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
