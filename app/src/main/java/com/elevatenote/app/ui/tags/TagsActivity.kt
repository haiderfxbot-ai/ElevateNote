package com.elevatenote.app.ui.tags

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.elevatenote.app.R
import com.elevatenote.app.data.entity.Tag
import com.elevatenote.app.ui.adapter.TagAdapter
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class TagsActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var tagAdapter: TagAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tags)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeTags()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.tagsRecyclerView)
        tagAdapter = TagAdapter(
            onTagClick = { tag ->
                // Open notes with this tag
                finish()
            },
            onTagLongClick = { tag ->
                showTagOptions(tag)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@TagsActivity)
            adapter = tagAdapter
        }
    }

    private fun setupFab() {
        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fabAddTag)
        fab.setOnClickListener {
            showAddTagDialog()
        }
    }

    private fun observeTags() {
        viewModel.tags.observe(this) { tags ->
            tagAdapter.submitList(tags)
            val emptyView = findViewById<LinearLayout>(R.id.emptyView)
            val recyclerView = findViewById<RecyclerView>(R.id.tagsRecyclerView)
            emptyView.visibility = if (tags.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (tags.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun showAddTagDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_tag, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextTagName)

        AlertDialog.Builder(this)
            .setTitle("Add Tag")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = editTextName.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.insertTag(Tag(name = name))
                    Toast.makeText(this, "Tag added", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showTagOptions(tag: Tag) {
        val options = arrayOf("Edit", "Delete")
        AlertDialog.Builder(this)
            .setTitle(tag.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditTagDialog(tag)
                    1 -> {
                        AlertDialog.Builder(this)
                            .setTitle("Delete Tag")
                            .setMessage("Are you sure you want to delete this tag?")
                            .setPositiveButton("Delete") { _, _ ->
                                viewModel.deleteTag(tag)
                                Toast.makeText(this, "Tag deleted", Toast.LENGTH_SHORT).show()
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                }
            }
            .show()
    }

    private fun showEditTagDialog(tag: Tag) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_tag, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextTagName)
        editTextName.setText(tag.name)

        AlertDialog.Builder(this)
            .setTitle("Edit Tag")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = editTextName.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.updateTag(tag.copy(name = name))
                    Toast.makeText(this, "Tag updated", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
