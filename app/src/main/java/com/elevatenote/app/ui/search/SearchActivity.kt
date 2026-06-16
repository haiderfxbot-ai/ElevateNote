package com.elevatenote.app.ui.search

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.elevatenote.app.R
import com.elevatenote.app.data.entity.Note
import com.elevatenote.app.ui.adapter.NoteAdapter
import com.elevatenote.app.ui.editor.EditorActivity
import com.elevatenote.app.viewmodel.NoteViewModel

class SearchActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var noteAdapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupToolbar()
        setupSearch()
        setupRecyclerView()
        observeNotes()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupSearch() {
        val searchEditText = findViewById<EditText>(R.id.searchEditText)
        searchEditText.requestFocus()
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.searchResultsRecyclerView)
        noteAdapter = NoteAdapter(
            onNoteClick = { note -> openNoteEditor(note) },
            onNoteLongClick = { },
            onPinClick = { },
            onFavoriteClick = { }
        )

        recyclerView.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            adapter = noteAdapter
        }
    }

    private fun observeNotes() {
        viewModel.notes.observe(this) { notes ->
            noteAdapter.submitList(notes)
            val emptyView = findViewById<LinearLayout>(R.id.emptyView)
            val recyclerView = findViewById<RecyclerView>(R.id.searchResultsRecyclerView)
            emptyView.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun openNoteEditor(note: Note) {
        val intent = Intent(this, EditorActivity::class.java).apply {
            putExtra("note_id", note.id)
        }
        startActivity(intent)
    }
}
