package com.moaz.mofakera

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** زرار أيقونة بمساحة لمس كبيرة (٤٨dp). */
@Composable
fun IconAction(
    tag: String,
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
fun NoteCard(note: Note, onOpen: () -> Unit) {
    val preview = previewOf(note.body)
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Card)
            .border(1.dp, if (note.pinned) GoldSoft else Line, shape)
            .clickable(onClick = onOpen)
            .testTag("note_row")
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = titleOf(note.body),
                style = ts(17, FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (note.pinned) {
                Spacer(Modifier.width(8.dp))
                GlyphPin(14.dp, Gold, filled = true)
            }
        }
        if (preview.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = preview,
                style = ts(14, color = TextDim, lineHeight = 22),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(stampText(note.updated), style = ts(12, color = TextFaint))
    }
}

@Composable
fun EmptyState(title: String, hint: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Card),
            contentAlignment = Alignment.Center
        ) { GlyphPin(26.dp, GoldSoft.copy(alpha = 0.9f), filled = true) }
        Spacer(Modifier.height(18.dp))
        Text(title, style = ts(18, FontWeight.Bold))
        Spacer(Modifier.height(6.dp))
        Text(hint, style = ts(14, color = TextDim, lineHeight = 24))
    }
}

@Composable
fun GoldFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(62.dp)
            .shadow(14.dp, CircleShape)
            .clip(CircleShape)
            .background(Gold)
            .clickable(onClick = onClick)
            .testTag("fab_new")
            .semantics { contentDescription = "مفكرة جديدة" },
        contentAlignment = Alignment.Center
    ) { GlyphPlus(26.dp, OnGold, 2.8.dp) }
}

@Composable
fun Hairline(color: Color = Line) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(color))
}
