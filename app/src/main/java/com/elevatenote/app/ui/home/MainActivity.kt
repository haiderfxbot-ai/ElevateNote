package com.elevatenote.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.ViewModelProvider
import com.elevatenote.app.R
import com.elevatenote.app.ui.editor.EditorActivity
import com.elevatenote.app.ui.categories.CategoriesActivity
import com.elevatenote.app.ui.search.SearchActivity
import com.elevatenote.app.ui.settings.SettingsActivity
import com.elevatenote.app.ui.tags.TagsActivity
import com.elevatenote.app.ui.trash.TrashActivity
import com.elevatenote.app.util.PrefsManager
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var viewModel: NoteViewModel
    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_drawer)

        prefsManager = PrefsManager(this)
        prefsManager.applyTheme()

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        setupToolbar()
        setupNavigationDrawer()

        if (savedInstanceState == null) {
            loadFragment(NotesFragment.newInstance(NotesFragment.TYPE_ALL))
            navigationView.setCheckedItem(R.id.nav_notes)
        }
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.app_name, R.string.app_name
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
    }

    private fun setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener { menuItem ->
            handleNavigationItemSelected(menuItem)
            true
        }
    }

    private fun handleNavigationItemSelected(menuItem: MenuItem) {
        when (menuItem.itemId) {
            R.id.nav_notes -> {
                loadFragment(NotesFragment.newInstance(NotesFragment.TYPE_ALL))
                supportActionBar?.title = getString(R.string.all_notes)
            }
            R.id.nav_pinned -> {
                loadFragment(NotesFragment.newInstance(NotesFragment.TYPE_PINNED))
                supportActionBar?.title = getString(R.string.pinned_notes)
            }
            R.id.nav_favorites -> {
                loadFragment(NotesFragment.newInstance(NotesFragment.TYPE_FAVORITES))
                supportActionBar?.title = getString(R.string.favorites)
            }
            R.id.nav_archive -> {
                loadFragment(NotesFragment.newInstance(NotesFragment.TYPE_ARCHIVED))
                supportActionBar?.title = getString(R.string.archive)
            }
            R.id.nav_categories -> {
                startActivity(Intent(this, CategoriesActivity::class.java))
            }
            R.id.nav_tags -> {
                startActivity(Intent(this, TagsActivity::class.java))
            }
            R.id.nav_trash -> {
                startActivity(Intent(this, TrashActivity::class.java))
            }
            R.id.nav_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
    }

    private fun loadFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
