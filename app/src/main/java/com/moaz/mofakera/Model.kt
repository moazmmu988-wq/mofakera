package com.moaz.mofakera

import java.time.Instant
import java.time.ZoneId

/** مفكرة واحدة. أول سطر هو العنوان، والباقي معاينة. */
data class Note(
    val id: String,
    val body: String,
    val created: Long,
    val updated: Long,
    val pinned: Boolean = false
) {
    val title: String get() = titleOf(body)
    val preview: String get() = previewOf(body)
}

/** أول سطر مش فاضي = العنوان. */
fun titleOf(body: String): String {
    val first = body.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    return if (first.isEmpty()) "مفكرة بدون عنوان" else first
}

/** باقي السطور = معاينة قصيرة. */
fun previewOf(body: String): String =
    body.lineSequence().drop(1).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")

/** ٣ مفكرات / مفكرة واحدة / مفيش. */
fun countLabel(n: Int): String = when {
    n == 0 -> "مفيش مفكرات"
    n == 1 -> "مفكرة واحدة"
    n == 2 -> "مفكرتين"
    n in 3..10 -> "$n مفكرات"
    else -> "$n مفكرة"
}

/** النهاردة ٩:٤٠ م / امبارح / ٢٨/١٢/٢٠٢٦ — بأرقام عادية زي باقي التطبيقات. */
fun stampText(updated: Long, now: Long = System.currentTimeMillis()): String {
    val zone = ZoneId.systemDefault()
    val d = Instant.ofEpochMilli(updated).atZone(zone)
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val hour12 = if (d.hour % 12 == 0) 12 else d.hour % 12
    val mm = if (d.minute < 10) "0${d.minute}" else "${d.minute}"
    val suffix = if (d.hour < 12) "ص" else "م"
    return when (d.toLocalDate()) {
        today -> "النهاردة $hour12:$mm $suffix"
        today.minusDays(1) -> "امبارح $hour12:$mm $suffix"
        else -> {
            val dd = if (d.dayOfMonth < 10) "0${d.dayOfMonth}" else "${d.dayOfMonth}"
            val mo = if (d.monthValue < 10) "0${d.monthValue}" else "${d.monthValue}"
            "$dd/$mo/${d.year}"
        }
    }
}
