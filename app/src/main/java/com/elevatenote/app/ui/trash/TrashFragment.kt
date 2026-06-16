package com.elevatenote.app.ui.trash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elevatenote.app.R
import com.elevatenote.app.ui.adapter.TrashAdapter
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.button.MaterialButton

class TrashFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var trashAdapter: TrashAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_trash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]

        setupRecyclerView(view)
        setupEmptyTrashButton(view)
        observeDeletedNotes(view)
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.trashRecyclerView)
        trashAdapter = TrashAdapter(
            onRestoreClick = { note ->
                viewModel.restoreNote(note.id)
                Toast.makeText(requireContext(), "Note restored", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { note ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Permanently Delete")
                    .setMessage("This action cannot be undone.")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.permanentlyDeleteNote(note.id)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = trashAdapter
        }
    }

    private fun setupEmptyTrashButton(view: View) {
        val btnEmptyTrash = view.findViewById<MaterialButton>(R.id.btnEmptyTrash)
        btnEmptyTrash.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Empty Trash")
                .setMessage("Permanently delete all items in trash?")
                .setPositiveButton("Empty") { _, _ ->
                    viewModel.emptyTrash()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun observeDeletedNotes(view: View) {
        viewModel.deletedNotes.observe(viewLifecycleOwner) { notes ->
            trashAdapter.submitList(notes)
            val emptyView = view.findViewById<LinearLayout>(R.id.emptyView)
            val recyclerView = view.findViewById<RecyclerView>(R.id.trashRecyclerView)
            val btnEmptyTrash = view.findViewById<MaterialButton>(R.id.btnEmptyTrash)
            emptyView.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
            btnEmptyTrash.visibility = if (notes.isEmpty()) View.GONE else View.VISIBLE
        }
    }
}
