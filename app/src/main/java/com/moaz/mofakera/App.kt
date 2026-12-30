package com.moaz.mofakera

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.LayoutDirection

sealed interface Screen {
    data object List : Screen
    data class Edit(val id: String?) : Screen
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MofakeraApp(store: NotesStore) {
    val notes by store.notes.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.List) }
    var query by remember { mutableStateOf("") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Bg)
                .semantics { testTagsAsResourceId = true }
        ) {
            when (val s = screen) {
                is Screen.List -> NotesScreen(
                    notes = notes,
                    query = query,
                    onQuery = { q ->
                        query = q
                        if (q.isNotBlank()) {
                            Log.i("Mofakera", "SEARCH q=$q hits=${filterNotes(notes, q).size}")
                        }
                    },
                    onOpen = { n -> screen = Screen.Edit(n.id) },
                    onNew = { screen = Screen.Edit(null) }
                )

                is Screen.Edit -> {
                    val note = s.id?.let { store.get(it) }
                    NoteEditor(
                        initial = note,
                        autoFocus = s.id == null,
                        isPinned = note?.pinned == true,
                        onSave = { text ->
                            if (s.id == null) store.create(text) else store.updateText(s.id, text)
                            query = ""
                            screen = Screen.List
                        },
                        onDelete = {
                            s.id?.let { store.delete(it) }
                            query = ""
                            screen = Screen.List
                        },
                        onTogglePin = { s.id?.let { store.togglePin(it) } }
                    )
                }
            }
        }
    }
}
