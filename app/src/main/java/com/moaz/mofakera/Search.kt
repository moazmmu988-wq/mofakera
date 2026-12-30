package com.moaz.mofakera

/**
 * تطبيع عربي للبحث: نشيل التشكيل والتطويل، ونوحّد الألف والياء والتاء المربوطة،
 * عشان "رياضه" تلاقي "رياضة" و"احمد" يلاقي "أحمد".
 */
fun normalizeArabic(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '\u064B'..'\u0652', '\u0670', '\u0640', in '\u06D6'..'\u06ED' -> Unit
            'أ', 'إ', 'آ', 'ٱ', 'ٲ', 'ٳ' -> sb.append('ا')
            'ى' -> sb.append('ي')
            'ة' -> sb.append('ه')
            'ؤ' -> sb.append('و')
            'ئ' -> sb.append('ي')
            else -> sb.append(ch.lowercaseChar())
        }
    }
    return sb.toString().replace(Regex("\\s+"), " ").trim()
}

/** كل كلمة في البحث لازم تكون موجودة في المفكرة. */
fun matchesQuery(note: Note, query: String): Boolean {
    val q = normalizeArabic(query)
    if (q.isEmpty()) return true
    val hay = normalizeArabic(note.body)
    var i = 0
    for (word in q.split(' ')) {
        if (word.isEmpty()) continue
        i++
        if (!hay.contains(word)) return false
    }
    return i > 0
}

fun filterNotes(notes: List<Note>, query: String): List<Note> =
    if (normalizeArabic(query).isEmpty()) notes else notes.filter { matchesQuery(it, query) }
