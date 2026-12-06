package com.sveratus.notes

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        adapter = NotesAdapter()
        val recycler = findViewById<RecyclerView>(R.id.notesList)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        findViewById<FloatingActionButton>(R.id.addNote).setOnClickListener {
            startActivity(Intent(this, NoteEditorActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.reload()
    }

    private inner class NotesAdapter : RecyclerView.Adapter<NoteViewHolder>() {

        private val dateFormat =
            SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())

        var notes: List<Note> = emptyList()

        fun reload() {
            notes = NoteStore.load(this@MainActivity)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_note, parent, false)
            return NoteViewHolder(view)
        }

        override fun getItemCount(): Int = notes.size

        override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
            val note = notes[position]
            holder.title.text = note.title.ifBlank { getString(R.string.untitled) }
            holder.preview.text = note.content.lineSequence().firstOrNull() ?: ""
            holder.date.text = dateFormat.format(Date(note.updatedAt))

            holder.itemView.setOnClickListener {
                val intent = Intent(this@MainActivity, NoteEditorActivity::class.java)
                    .putExtra(NoteEditorActivity.EXTRA_ID, note.id)
                startActivity(intent)
            }
            holder.itemView.setOnLongClickListener {
                confirmDelete(note)
                true
            }
        }

        private fun confirmDelete(note: Note) {
            AlertDialog.Builder(this@MainActivity)
                .setTitle(R.string.delete_note)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete) { _, _ ->
                    NoteStore.delete(this@MainActivity, note.id)
                    reload()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }
}

class NoteViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
    val title: TextView = itemView.findViewById(R.id.noteTitle)
    val preview: TextView = itemView.findViewById(R.id.notePreview)
    val date: TextView = itemView.findViewById(R.id.noteDate)
}
