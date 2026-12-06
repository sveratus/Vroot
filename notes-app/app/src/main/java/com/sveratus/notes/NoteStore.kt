package com.sveratus.notes

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val updatedAt: Long
)

object NoteStore {

    private const val PREFS = "notes"
    private const val KEY = "notes_json"

    fun load(context: Context): List<Note> {
        val raw = prefs(context).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Note(
                    id = obj.getLong("id"),
                    title = obj.getString("title"),
                    content = obj.getString("content"),
                    updatedAt = obj.getLong("updatedAt")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, id: Long, title: String, content: String): Long {
        val notes = load(context).toMutableList()
        val now = System.currentTimeMillis()
        val newId: Long
        if (id == -1L) {
            newId = (notes.maxOfOrNull { it.id } ?: 0L) + 1
            notes.add(0, Note(newId, title, content, now))
        } else {
            newId = id
            val index = notes.indexOfFirst { it.id == id }
            val note = Note(id, title, content, now)
            if (index >= 0) notes[index] = note else notes.add(0, note)
        }
        save(context, notes)
        return newId
    }

    fun delete(context: Context, id: Long) {
        save(context, load(context).filterNot { it.id == id })
    }

    private fun save(context: Context, notes: List<Note>) {
        val array = JSONArray()
        notes.forEach { note ->
            array.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("title", note.title)
                    put("content", note.content)
                    put("updatedAt", note.updatedAt)
                }
            )
        }
        prefs(context).edit().putString(KEY, array.toString()).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
