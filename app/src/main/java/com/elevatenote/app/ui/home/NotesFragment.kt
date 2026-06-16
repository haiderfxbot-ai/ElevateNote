package com.elevatenote.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.elevatenote.app.R
import com.elevatenote.app.data.entity.Note
import com.elevatenote.app.ui.adapter.NoteAdapter
import com.elevatenote.app.ui.editor.EditorActivity
import com.elevatenote.app.util.PrefsManager
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.extendedfloatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar

class NotesFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var noteAdapter: NoteAdapter
    private var noteType: String = TYPE_ALL

    companion object {
        const val TYPE_ALL = "all"
        const val TYPE_PINNED = "pinned"
        const val TYPE_FAVORITES = "favorites"
        const val TYPE_ARCHIVED = "archived"
        const val ARG_TYPE = "note_type"

        fun newInstance(type: String): NotesFragment {
            return NotesFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TYPE, type)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        noteType = arguments?.getString(ARG_TYPE) ?: TYPE_ALL
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]

        setupRecyclerView(view)
        setupSearch(view)
        setupSortChips(view)
        setupFab(view)
        observeNotes()
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.notesRecyclerView)
        noteAdapter = NoteAdapter(
            onNoteClick = { note -> openNoteEditor(note) },
            onNoteLongClick = { note -> showNoteOptions(note) },
            onPinClick = { note -> viewModel.togglePin(note) },
            onFavoriteClick = { note -> viewModel.toggleFavorite(note) }
        )

        recyclerView.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            adapter = noteAdapter
            clipToPadding = false
            setPadding(0, 0, 0, 88.dpToPx())
        }
    }

    private fun setupSearch(view: View) {
        val searchEditText = view.findViewById<EditText>(R.id.searchEditText)
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupSortChips(view: View) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.sortChipGroup)
        val chips = listOf(
            R.id.chipAll to NotesFragment.TYPE_ALL,
            R.id.chipPinned to NotesFragment.TYPE_PINNED,
            R.id.chipFavorites to NotesFragment.TYPE_FAVORITES,
            R.id.chipArchived to NotesFragment.TYPE_ARCHIVED
        )

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chipId = checkedIds[0]
                when (chipId) {
                    R.id.chipAll -> {
                        viewModel.setSelectedCategory(null)
                        viewModel.setSelectedTag(null)
                        viewModel.setSortOrder(PrefsManager.SORT_BY_UPDATED)
                    }
                    R.id.chipPinned -> viewModel.setSortOrder(PrefsManager.SORT_BY_UPDATED)
                    R.id.chipFavorites -> viewModel.setSortOrder(PrefsManager.SORT_BY_UPDATED)
                    R.id.chipArchived -> viewModel.setSortOrder(PrefsManager.SORT_BY_UPDATED)
                }
            }
        }
    }

    private fun setupFab(view: View) {
        val fab = view.findViewById<ExtendedFloatingActionButton>(R.id.fabAddNote)
        fab.setOnClickListener {
            val intent = Intent(requireContext(), EditorActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeNotes() {
        val notesLiveData = when (noteType) {
            TYPE_PINNED -> viewModel.pinnedNotes
            TYPE_FAVORITES -> viewModel.favoriteNotes
            TYPE_ARCHIVED -> viewModel.archivedNotes
            else -> viewModel.notes
        }

        notesLiveData.observe(viewLifecycleOwner) { notes ->
            noteAdapter.submitList(notes)
            updateEmptyView(notes.isEmpty())
            updateNoteCount(notes.size)
        }
    }

    private fun openNoteEditor(note: Note) {
        val intent = Intent(requireContext(), EditorActivity::class.java).apply {
            putExtra("note_id", note.id)
        }
        startActivity(intent)
    }

    private fun showNoteOptions(note: Note) {
        val options = arrayOf("Pin", "Favorite", "Archive", "Duplicate", "Delete")
        AlertDialog.Builder(requireContext())
            .setTitle("Note Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> viewModel.togglePin(note)
                    1 -> viewModel.toggleFavorite(note)
                    2 -> {
                        viewModel.toggleArchive(note)
                        Snackbar.make(
                            requireView(),
                            if (note.isArchived) "Unarchived" else "Archived",
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                    3 -> {
                        viewModel.duplicateNote(note)
                        Snackbar.make(requireView(), "Note duplicated", Snackbar.LENGTH_SHORT).show()
                    }
                    4 -> {
                        AlertDialog.Builder(requireContext())
                            .setTitle("Delete Note")
                            .setMessage("This note will be moved to trash.")
                            .setPositiveButton("Delete") { _, _ ->
                                viewModel.deleteNote(note)
                                Snackbar.make(requireView(), "Note moved to trash", Snackbar.LENGTH_SHORT).show()
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                }
            }
            .show()
    }

    private fun updateEmptyView(isEmpty: Boolean) {
        view?.let { v ->
            val emptyView = v.findViewById<LinearLayout>(R.id.emptyView)
            val recyclerView = v.findViewById<RecyclerView>(R.id.notesRecyclerView)
            emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
            recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun updateNoteCount(count: Int) {
        view?.let { v ->
            val countText = v.findViewById<TextView>(R.id.noteCountText)
            countText.text = "$count notes"
        }
    }

    private fun Int.dpToPx(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}
