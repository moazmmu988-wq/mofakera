package com.moaz.mofakera

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun NotesScreen(
    notes: List<Note>,
    query: String,
    onQuery: (String) -> Unit,
    onOpen: (Note) -> Unit,
    onNew: () -> Unit
) {
    val shown = remember(notes, query) { filterNotes(notes, query) }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("مفكرة", style = ts(30, FontWeight.Bold))
                    Spacer(Modifier.weight(1f))
                    Text(countLabel(notes.size), style = ts(13, color = TextDim))
                }
                Spacer(Modifier.height(16.dp))
                SearchField(query, onQuery)
                Spacer(Modifier.height(10.dp))
            }

            when {
                notes.isEmpty() -> EmptyState(
                    title = "مفكراتك فاضية",
                    hint = "دوس الزرار الذهبي واكتب أول حاجة في دماغك."
                )

                shown.isEmpty() -> EmptyState(
                    title = "مفيش نتايج",
                    hint = "جرّب كلمة تانية، أو امسح البحث."
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { note ->
                        NoteCard(note = note, onOpen = { onOpen(note) })
                    }
                }
            }
        }

        GoldFab(
            onClick = onNew,
            modifier = Modifier.align(Alignment.BottomStart).padding(22.dp)
        )
    }
}

@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Card)
            .testTag("search_row")
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlyphSearch(17.dp, TextDim)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("دوّر في المفكرات…", style = ts(15, color = TextFaint))
            }
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = ts(15),
                cursorBrush = SolidColor(Gold),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().testTag("search")
            )
        }
        if (query.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .width(26.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardHi)
                    .clickable { onQuery("") }
                    .testTag("search_clear"),
                contentAlignment = Alignment.Center
            ) { GlyphClose(12.dp, TextDim, 1.8.dp) }
        }
    }
}
