package com.sveratus.notes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class NoteEditorActivity : AppCompatActivity() {

    private var noteId: Long = -1L
    private lateinit var titleInput: EditText
    private lateinit var contentInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note_editor)

        noteId = intent.getLongExtra(EXTRA_ID, -1L)
        titleInput = findViewById(R.id.titleInput)
        contentInput = findViewById(R.id.contentInput)

        if (noteId != -1L) {
            NoteStore.load(this).firstOrNull { it.id == noteId }?.let { note ->
                titleInput.setText(note.title)
                contentInput.setText(note.content)
            }
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        title = if (noteId == -1L) getString(R.string.new_note) else getString(R.string.edit_note)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { saveAndFinish() }

        findViewById<Button>(R.id.saveButton).setOnClickListener { saveAndFinish() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveAndFinish()
            }
        })
    }

    private fun saveAndFinish() {
        val noteTitle = titleInput.text.toString().trim()
        val noteContent = contentInput.text.toString()

        if (noteTitle.isEmpty() && noteContent.isBlank()) {
            finish()
            return
        }
        NoteStore.upsert(this, noteId, noteTitle, noteContent)
        finish()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}
