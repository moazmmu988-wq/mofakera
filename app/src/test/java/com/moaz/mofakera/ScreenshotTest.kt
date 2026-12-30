package com.moaz.mofakera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w390dp-h844dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val now = System.currentTimeMillis()

    private fun sample(): List<Note> = listOf(
        Note("1", "قايمة مشتريات\nلبن، عيش، جبنة، بيض\nوكمان شاي", now - 60_000, now - 60_000, true),
        Note("2", "مذاكرة رياضة كل يوم الساعة 6\nالمكان: النادي، وبعدين فطار", now - 3_600_000, now - 3_600_000),
        Note("3", "فكرة تطبيق\nتطبيق يحسب المصاريف اليومية ويوريك انت صرفت كام", now - 90_000_000, now - 90_000_000)
    )

    private fun shot(name: String, content: @Composable () -> Unit): Unit {
        compose.setContent {
            MofakeraTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.fillMaxSize().background(Bg)) { content() }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun emptyList() {
        shot("01-empty") {
            NotesScreen(notes = emptyList<Note>(), query = "", onQuery = {}, onOpen = {}, onNew = {})
        }
    }

    @Test
    fun listWithNotes() {
        shot("02-list") {
            NotesScreen(notes = sample(), query = "", onQuery = {}, onOpen = {}, onNew = {})
        }
    }

    @Test
    fun searchResults() {
        shot("03-search") {
            NotesScreen(notes = sample(), query = "رياضه", onQuery = {}, onOpen = {}, onNew = {})
        }
    }

    @Test
    fun newNote() {
        shot("04-new-note") {
            NoteEditor(initial = null, autoFocus = false, isPinned = false, onSave = {}, onDelete = {}, onTogglePin = {})
        }
    }

    @Test
    fun editingNote() {
        shot("05-editing") {
            NoteEditor(
                initial = sample()[0],
                autoFocus = false,
                isPinned = true,
                onSave = {},
                onDelete = {},
                onTogglePin = {}
            )
        }
    }
}
