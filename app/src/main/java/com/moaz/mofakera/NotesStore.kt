package com.moaz.mofakera

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * تخزين محلي بحت: SharedPreferences + JSON.
 * مفيش نت، مفيش حساب، مفيش سيرفر، مفيش صلاحيات.
 */
class NotesStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("mofakera_v1", Context.MODE_PRIVATE)

    private val _notes = MutableStateFlow(load())
    val notes: StateFlow<List<Note>> = _notes

    init {
        Log.i(TAG, "LOADED count=${_notes.value.size}")
    }

    private fun load(): List<Note> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        val parsed = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                Note(
                    id = o.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                    body = o.optString("body", ""),
                    created = o.optLong("created", 0L),
                    updated = o.optLong("updated", 0L),
                    pinned = o.optBoolean("pinned", false)
                )
            }.filter { it.body.isNotBlank() }
        }.getOrDefault(emptyList())
        return order(parsed)
    }

    private fun save(list: List<Note>) {
        val ordered = order(list)
        val arr = JSONArray()
        ordered.forEach { n ->
            val o = JSONObject()
            o.put("id", n.id)
            o.put("body", n.body)
            o.put("created", n.created)
            o.put("updated", n.updated)
            o.put("pinned", n.pinned)
            arr.put(o)
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
        _notes.value = ordered
    }

    fun get(id: String): Note? = _notes.value.firstOrNull { it.id == id }

    fun create(body: String): Note? {
        val text = body.trimEnd()
        if (text.isBlank()) return null
        val now = System.currentTimeMillis()
        val note = Note(id = UUID.randomUUID().toString(), body = text, created = now, updated = now)
        save(_notes.value + note)
        Log.i(TAG, "SAVED id=${note.id} chars=${text.length} total=${_notes.value.size}")
        return note
    }

    fun updateText(id: String, body: String) {
        val text = body.trimEnd()
        if (text.isBlank()) {
            delete(id)
            return
        }
        val old = get(id) ?: return
        if (old.body == text) return
        save(_notes.value.map { if (it.id == id) it.copy(body = text, updated = System.currentTimeMillis()) else it })
        Log.i(TAG, "SAVED id=$id chars=${text.length} total=${_notes.value.size}")
    }

    fun togglePin(id: String) {
        val old = get(id) ?: return
        save(_notes.value.map { if (it.id == id) it.copy(pinned = !it.pinned) else it })
        Log.i(TAG, "PIN id=$id pinned=${!old.pinned}")
    }

    fun delete(id: String) {
        if (get(id) == null) return
        save(_notes.value.filterNot { it.id == id })
        Log.i(TAG, "DELETED id=$id total=${_notes.value.size}")
    }

    companion object {
        private const val TAG = "Mofakera"
        private const val KEY = "notes"

        /** المثبتة الأول، وبعدين الأحدث تعديلًا. */
        fun order(list: List<Note>): List<Note> =
            list.sortedWith(
                compareByDescending<Note> { it.pinned }
                    .thenByDescending { it.updated }
                    .thenByDescending { it.created }
            )
    }
}
