package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var noteAdapter: NoteAdapter
    private val notes = mutableListOf<Note>()

    private val PREFS_NAME = "notes_prefs"
    private val NOTES_KEY = "notes_list"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editTextNote = findViewById<EditText>(R.id.editTextNote)
        val buttonAdd = findViewById<Button>(R.id.buttonAdd)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // Load saved notes
        loadNotes()

        noteAdapter = NoteAdapter(
            notes,
            onDelete = { position ->
                notes.removeAt(position)
                noteAdapter.notifyDataSetChanged()
                saveNotes()
            },
            onEdit = { position ->
                editTextNote.setText(notes[position].text)
                notes.removeAt(position)
                noteAdapter.notifyDataSetChanged()
                saveNotes()
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = noteAdapter

        buttonAdd.setOnClickListener {
            val text = editTextNote.text.toString()
            if (text.isNotEmpty()) {
                notes.add(Note(text))
                noteAdapter.notifyDataSetChanged()
                editTextNote.text.clear()
                saveNotes()
            }
        }
    }

    // Save notes to SharedPreferences
    private fun saveNotes() {
        val sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()

        val jsonArray = JSONArray()
        for (note in notes) {
            jsonArray.put(note.text)
        }

        editor.putString(NOTES_KEY, jsonArray.toString())
        editor.apply()
    }

    // Load notes from SharedPreferences
    private fun loadNotes() {
        val sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = sharedPrefs.getString(NOTES_KEY, null)

        if (jsonString != null) {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                notes.add(Note(jsonArray.getString(i)))
            }
        }
    }
}
