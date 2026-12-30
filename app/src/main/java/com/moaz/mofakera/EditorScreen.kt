package com.moaz.mofakera

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun NoteEditor(
    initial: Note?,
    autoFocus: Boolean,
    isPinned: Boolean,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit
) {
    var value by remember(initial?.id) {
        val text = initial?.body ?: ""
        mutableStateOf(TextFieldValue(text, selection = TextRange(text.length)))
    }
    var confirmDelete by remember { mutableStateOf(false) }
    var committed by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }

    fun commit() {
        if (committed) return
        committed = true
        onSave(value.text)
    }

    LaunchedEffect(Unit) {
        if (autoFocus) {
            delay(160)
            runCatching { focus.requestFocus() }
        }
    }

    DisposableEffect(Unit) { onDispose { commit() } }
    BackHandler { commit() }

    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconAction("save", "حفظ وخروج", { commit() }) { GlyphBack(22.dp, TextMain) }
            Spacer(Modifier.weight(1f))
            if (initial != null) {
                IconAction("pin", if (isPinned) "شيل التثبيت" else "ثبّت المفكرة", onTogglePin) {
                    GlyphPin(19.dp, if (isPinned) Gold else TextDim, filled = isPinned)
                }
                IconAction("delete", "حذف المفكرة", { confirmDelete = true }) { GlyphTrash(19.dp, Danger) }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
            if (value.text.isEmpty()) {
                Text("اكتب هنا…", style = ts(19, color = TextFaint), modifier = Modifier.padding(top = 2.dp))
            }
            BasicTextField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.fillMaxSize().testTag("editor_field").focusRequester(focus),
                textStyle = ts(19, lineHeight = 32).copy(textDirection = TextDirection.ContentOrRtl),
                cursorBrush = SolidColor(Gold),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )
        }

        if (initial != null) {
            Text(
                text = "آخر تعديل " + stampText(initial.updated),
                style = ts(12, color = TextFaint),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = CardHi,
            titleContentColor = TextMain,
            textContentColor = TextDim,
            title = { Text("تحذف المفكرة؟", style = ts(19, FontWeight.Bold)) },
            text = { Text("هتتمسح خالص ومش هترجع تاني.", style = ts(15, color = TextDim, lineHeight = 24)) },
            confirmButton = {
                Text(
                    text = "حذف",
                    style = ts(16, FontWeight.Bold, Danger),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            committed = true
                            confirmDelete = false
                            onDelete()
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("confirm_delete")
                )
            },
            dismissButton = {
                Text(
                    text = "إلغاء",
                    style = ts(16, color = TextDim),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { confirmDelete = false }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("cancel_delete")
                )
            }
        )
    }
}
