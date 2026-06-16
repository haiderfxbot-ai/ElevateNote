package com.elevatenote.app.ui.trash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elevatenote.app.R
import com.elevatenote.app.ui.adapter.TrashAdapter
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.button.MaterialButton

class TrashActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var trashAdapter: TrashAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trash)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupToolbar()
        setupRecyclerView()
        setupEmptyTrashButton()
        observeDeletedNotes()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.trashRecyclerView)
        trashAdapter = TrashAdapter(
            onRestoreClick = { note ->
                viewModel.restoreNote(note.id)
                Toast.makeText(this, "Note restored", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { note ->
                AlertDialog.Builder(this)
                    .setTitle("Permanently Delete")
                    .setMessage("This action cannot be undone. Delete this note permanently?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.permanentlyDeleteNote(note.id)
                        Toast.makeText(this, "Note permanently deleted", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@TrashActivity)
            adapter = trashAdapter
        }
    }

    private fun setupEmptyTrashButton() {
        val btnEmptyTrash = findViewById<MaterialButton>(R.id.btnEmptyTrash)
        btnEmptyTrash.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Empty Trash")
                .setMessage("Permanently delete all items in trash?")
                .setPositiveButton("Empty") { _, _ ->
                    viewModel.emptyTrash()
                    Toast.makeText(this, "Trash emptied", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun observeDeletedNotes() {
        viewModel.deletedNotes.observe(this) { notes ->
            trashAdapter.submitList(notes)
            val emptyView = findViewById<LinearLayout>(R.id.emptyView)
            val recyclerView = findViewById<RecyclerView>(R.id.trashRecyclerView)
            val btnEmptyTrash = findViewById<MaterialButton>(R.id.btnEmptyTrash)
            emptyView.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
            btnEmptyTrash.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
        }
    }
}
