package com.elevatenote.app.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.elevatenote.app.R
import com.elevatenote.app.util.FileUtils
import com.elevatenote.app.util.PrefsManager
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefsManager: PrefsManager
    private lateinit var viewModel: NoteViewModel

    private val backupLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { backupData(it) }
    }

    private val restoreLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { restoreData(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefsManager = PrefsManager(this)
        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupToolbar()
        setupDarkMode()
        setupAppLock()
        setupBackupRestore()
        setupNoteCount()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDarkMode() {
        val switchDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)
        switchDarkMode.isChecked = prefsManager.isDarkMode

        findViewById<android.view.View>(R.id.darkModeRow).setOnClickListener {
            switchDarkMode.isChecked = !switchDarkMode.isChecked
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.isDarkMode = isChecked
            prefsManager.applyTheme()
            recreate()
        }
    }

    private fun setupNoteCount() {
        val switchShowCount = findViewById<SwitchMaterial>(R.id.switchShowCount)
        switchShowCount.isChecked = prefsManager.showNoteCount

        findViewById<android.view.View>(R.id.noteCountRow).setOnClickListener {
            switchShowCount.isChecked = !switchShowCount.isChecked
        }

        switchShowCount.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.showNoteCount = isChecked
        }
    }

    private fun setupAppLock() {
        val switchAppLock = findViewById<SwitchMaterial>(R.id.switchAppLock)
        switchAppLock.isChecked = prefsManager.appLockEnabled

        findViewById<android.view.View>(R.id.appLockRow).setOnClickListener {
            if (!prefsManager.appLockEnabled) {
                showSetPinDialog()
            } else {
                switchAppLock.isChecked = false
                prefsManager.appLockEnabled = false
            }
        }

        switchAppLock.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                showSetPinDialog()
            } else {
                prefsManager.appLockEnabled = false
            }
        }
    }

    private fun showSetPinDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_pin, null)
        val pinEditText = dialogView.findViewById<EditText>(R.id.pinEditText)

        AlertDialog.Builder(this)
            .setTitle("Set App Lock PIN")
            .setView(dialogView)
            .setPositiveButton("Set") { _, _ ->
                val pin = pinEditText.text.toString().trim()
                if (pin.length >= 4) {
                    prefsManager.appLockPin = com.elevatenote.app.util.SecurityUtils.hashPin(pin)
                    prefsManager.appLockEnabled = true
                    Toast.makeText(this, "App lock enabled", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupBackupRestore() {
        findViewById<android.view.View>(R.id.backupRow).setOnClickListener {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "elevatenote_backup_${System.currentTimeMillis()}.json")
            }
            backupLauncher.launch(intent)
        }

        findViewById<android.view.View>(R.id.restoreRow).setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
            }
            restoreLauncher.launch(intent)
        }
    }

    private fun backupData(uri: Uri) {
        lifecycleScope.launch {
            viewModel.notes.observe(this@SettingsActivity) { notes ->
                if (FileUtils.backupNotes(notes, this@SettingsActivity, uri)) {
                    Toast.makeText(this@SettingsActivity, "Backup successful", Toast.LENGTH_SHORT).show()
                    prefsManager.lastBackupPath = uri.toString()
                } else {
                    Toast.makeText(this@SettingsActivity, "Backup failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun restoreData(uri: Uri) {
        lifecycleScope.launch {
            val notes = FileUtils.restoreNotes(this@SettingsActivity, uri)
            if (notes != null) {
                notes.forEach { note ->
                    viewModel.insertNote(note.copy(id = 0))
                }
                Toast.makeText(this@SettingsActivity, "Restored ${notes.size} notes", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@SettingsActivity, "Restore failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
