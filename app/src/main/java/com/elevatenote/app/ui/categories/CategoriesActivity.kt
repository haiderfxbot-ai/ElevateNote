package com.elevatenote.app.ui.categories

import android.content.Intent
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
import com.elevatenote.app.data.entity.Category
import com.elevatenote.app.ui.adapter.CategoryAdapter
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class CategoriesActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeCategories()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.categoriesRecyclerView)
        categoryAdapter = CategoryAdapter(
            onCategoryClick = { category ->
                // Open notes in this category
                finish()
            },
            onMoreClick = { category ->
                showCategoryOptions(category)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@CategoriesActivity)
            adapter = categoryAdapter
        }
    }

    private fun setupFab() {
        val fab = findViewById<ExtendedFloatingActionButton>(R.id.fabAddCategory)
        fab.setOnClickListener {
            showAddCategoryDialog()
        }
    }

    private fun observeCategories() {
        viewModel.categories.observe(this) { categories ->
            categoryAdapter.submitList(categories)
            val emptyView = findViewById<LinearLayout>(R.id.emptyView)
            val recyclerView = findViewById<RecyclerView>(R.id.categoriesRecyclerView)
            emptyView.visibility = if (categories.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (categories.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun showAddCategoryDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_category, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextName)

        AlertDialog.Builder(this)
            .setTitle("Add Category")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = editTextName.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.insertCategory(Category(name = name))
                    Toast.makeText(this, "Category added", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCategoryOptions(category: Category) {
        val options = arrayOf("Edit", "Delete")
        AlertDialog.Builder(this)
            .setTitle(category.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditCategoryDialog(category)
                    1 -> {
                        AlertDialog.Builder(this)
                            .setTitle("Delete Category")
                            .setMessage("Are you sure you want to delete this category?")
                            .setPositiveButton("Delete") { _, _ ->
                                viewModel.deleteCategory(category)
                                Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show()
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                }
            }
            .show()
    }

    private fun showEditCategoryDialog(category: Category) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_category, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextName)
        editTextName.setText(category.name)

        AlertDialog.Builder(this)
            .setTitle("Edit Category")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = editTextName.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.updateCategory(category.copy(name = name))
                    Toast.makeText(this, "Category updated", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
