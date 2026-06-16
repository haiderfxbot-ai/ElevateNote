package com.elevatenote.app.ui.editor

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.elevatenote.app.R
import com.elevatenote.app.data.entity.Note
import com.elevatenote.app.util.FileUtils
import com.elevatenote.app.util.NoteColors
import com.elevatenote.app.util.PdfExporter
import com.elevatenote.app.viewmodel.NoteViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class EditorActivity : AppCompatActivity() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var titleEditText: EditText
    private lateinit var contentEditText: EditText
    private lateinit var wordCountText: TextView

    private var currentNote: Note? = null
    private var noteId: Long = 0
    private var currentColor: Int = NoteColors.COLOR_NONE
    private var currentCategoryId: Long? = null
    private var currentTags: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        titleEditText = findViewById(R.id.titleEditText)
        contentEditText = findViewById(R.id.contentEditText)
        wordCountText = findViewById(R.id.wordCountText)

        setupToolbar()
        setupFormatBar()
        setupSaveButton()
        setupBottomActions()
        loadNote()
        setupWordCounter()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadNote() {
        noteId = intent.getLongExtra("note_id", 0)
        if (noteId > 0) {
            lifecycleScope.launch {
                currentNote = viewModel.repository.getNoteById(noteId)
                currentNote?.let { note ->
                    titleEditText.setText(note.title)
                    contentEditText.setText(note.content)
                    currentColor = note.color
                    currentCategoryId = note.categoryId
                    currentTags = note.tags
                    updateWordCount()
                }
            }
        }
    }

    private fun setupFormatBar() {
        val btnBold = findViewById<ImageButton>(R.id.btnBold)
        val btnItalic = findViewById<ImageButton>(R.id.btnItalic)
        val btnUnderline = findViewById<ImageButton>(R.id.btnUnderline)
        val btnHeading = findViewById<ImageButton>(R.id.btnHeading)
        val btnBullet = findViewById<ImageButton>(R.id.btnBullet)

        btnBold.setOnClickListener { toggleBold() }
        btnItalic.setOnClickListener { toggleItalic() }
        btnUnderline.setOnClickListener { toggleUnderline() }
        btnHeading.setOnClickListener { applyHeading() }
        btnBullet.setOnClickListener { applyBulletList() }
    }

    private fun toggleBold() {
        val start = contentEditText.selectionStart
        val end = contentEditText.selectionEnd
        if (start < end) {
            val text = contentEditText.text
            val spans = text.getSpans(start, end, StyleSpan::class.java)
            val isBold = spans.any { it.style == android.graphics.Typeface.BOLD }
            if (isBold) {
                text.removeSpan(StyleSpan(android.graphics.Typeface.BOLD))
            } else {
                text.setSpan(
                    StyleSpan(android.graphics.Typeface.BOLD),
                    start, end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }

    private fun toggleItalic() {
        val start = contentEditText.selectionStart
        val end = contentEditText.selectionEnd
        if (start < end) {
            val text = contentEditText.text
            val spans = text.getSpans(start, end, StyleSpan::class.java)
            val isItalic = spans.any { it.style == android.graphics.Typeface.ITALIC }
            if (isItalic) {
                text.removeSpan(StyleSpan(android.graphics.Typeface.ITALIC))
            } else {
                text.setSpan(
                    StyleSpan(android.graphics.Typeface.ITALIC),
                    start, end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }

    private fun toggleUnderline() {
        val start = contentEditText.selectionStart
        val end = contentEditText.selectionEnd
        if (start < end) {
            val text = contentEditText.text
            val spans = text.getSpans(start, end, UnderlineSpan::class.java)
            if (spans.isNotEmpty()) {
                text.removeSpan(spans[0])
            } else {
                text.setSpan(
                    UnderlineSpan(),
                    start, end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }

    private fun applyHeading() {
        val start = contentEditText.selectionStart
        val text = contentEditText.text
        val lineStart = text.lastIndexOf("\n", start - 1) + 1
        val lineEnd = text.indexOf("\n", start)
        val end = if (lineEnd == -1) text.length else lineEnd

        val line = text.substring(lineStart, end)
        if (line.startsWith("# ")) {
            text.replace(lineStart, end, line.removePrefix("# "))
        } else {
            text.replace(lineStart, end, "# $line")
        }
    }

    private fun applyBulletList() {
        val start = contentEditText.selectionStart
        val text = contentEditText.text
        val lineStart = text.lastIndexOf("\n", start - 1) + 1
        val lineEnd = text.indexOf("\n", start)
        val end = if (lineEnd == -1) text.length else lineEnd

        val line = text.substring(lineStart, end)
        if (line.startsWith("- ")) {
            text.replace(lineStart, end, line.removePrefix("- "))
        } else {
            text.replace(lineStart, end, "- $line")
        }
    }

    private fun setupSaveButton() {
        val btnSave = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
        btnSave.setOnClickListener { saveNote() }
    }

    private fun saveNote() {
        val title = titleEditText.text.toString().trim()
        val content = contentEditText.text.toString()
        val plainText = contentEditText.text.toString()

        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, "Please enter a title or content", Toast.LENGTH_SHORT).show()
            return
        }

        val wordCount = plainText.split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
        val charCount = plainText.length

        val note = Note(
            id = noteId,
            title = title,
            content = content,
            plainText = plainText,
            color = currentColor,
            categoryId = currentCategoryId,
            tags = currentTags,
            wordCount = wordCount,
            characterCount = charCount,
            createdAt = currentNote?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        if (noteId > 0) {
            viewModel.createVersion(note)
            viewModel.updateNote(note)
        } else {
            viewModel.insertNote(note) { id ->
                noteId = id
            }
        }

        Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun setupBottomActions() {
        val btnColor = findViewById<ImageButton>(R.id.btnColor)
        val btnCategory = findViewById<ImageButton>(R.id.btnCategory)
        val btnTags = findViewById<ImageButton>(R.id.btnTags)

        btnColor.setOnClickListener { showColorPicker() }
        btnCategory.setOnClickListener { showCategoryPicker() }
        btnTags.setOnClickListener { showTagPicker() }
    }

    private fun showColorPicker() {
        val colors = NoteColors.getAllColors()
        val colorNames = colors.map { it.second }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Color")
            .setItems(colorNames) { _, which ->
                currentColor = colors[which].first
            }
            .show()
    }

    private fun showCategoryPicker() {
        viewModel.categories.observe(this) { categories ->
            val names = categories.map { it.name }.toTypedArray()
            val ids = categories.map { it.id }

            AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setItems(names) { _, which ->
                    currentCategoryId = ids[which]
                }
                .setNeutralButton("None") { _, _ ->
                    currentCategoryId = null
                }
                .show()
        }
    }

    private fun showTagPicker() {
        viewModel.tags.observe(this) { tags ->
            val names = tags.map { it.name }.toTypedArray()
            val selected = BooleanArray(names.size)

            AlertDialog.Builder(this)
                .setTitle("Select Tags")
                .setMultiChoiceItems(names, selected) { _, which, isChecked ->
                    selected[which] = isChecked
                }
                .setPositiveButton("OK") { _, _ ->
                    val selectedTags = names.filterIndexed { index, _ -> selected[index] }
                    currentTags = selectedTags.joinToString(",")
                }
                .show()
        }
    }

    private fun setupWordCounter() {
        contentEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateWordCount()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun updateWordCount() {
        val text = contentEditText.text.toString()
        val words = text.split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
        val chars = text.length
        wordCountText.text = "Words: $words | Chars: $chars"
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_editor, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_share -> {
                shareNote()
                true
            }
            R.id.action_more -> {
                showMoreOptions()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun shareNote() {
        val title = titleEditText.text.toString()
        val content = contentEditText.text.toString()
        val shareText = if (title.isNotEmpty()) {
            "$title\n\n$content"
        } else {
            content
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, title)
        }
        startActivity(Intent.createChooser(intent, "Share Note"))
    }

    private fun showMoreOptions() {
        val options = arrayOf("Export as TXT", "Export as PDF", "Duplicate", "Delete")
        AlertDialog.Builder(this)
            .setTitle("More Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> exportAsTxt()
                    1 -> exportAsPdf()
                    2 -> {
                        duplicateNote()
                        finish()
                    }
                    3 -> {
                        deleteNote()
                    }
                }
            }
            .show()
    }

    private fun exportAsTxt() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "${titleEditText.text}.txt")
        }
        startActivityForResult(intent, REQUEST_EXPORT_TXT)
    }

    private fun exportAsPdf() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
            putExtra(Intent.EXTRA_TITLE, "${titleEditText.text}.pdf")
        }
        startActivityForResult(intent, REQUEST_EXPORT_PDF)
    }

    private fun duplicateNote() {
        val title = titleEditText.text.toString()
        val content = contentEditText.text.toString()
        val note = Note(
            title = "$title (Copy)",
            content = content,
            plainText = content,
            color = currentColor,
            categoryId = currentCategoryId,
            tags = currentTags
        )
        viewModel.insertNote(note)
        Toast.makeText(this, "Note duplicated", Toast.LENGTH_SHORT).show()
    }

    private fun deleteNote() {
        if (noteId > 0) {
            AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("This note will be moved to trash.")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deleteNote(Note(id = noteId))
                    Toast.makeText(this, "Note moved to trash", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            when (requestCode) {
                REQUEST_EXPORT_TXT -> {
                    val note = Note(
                        id = noteId,
                        title = titleEditText.text.toString(),
                        content = contentEditText.text.toString(),
                        plainText = contentEditText.text.toString()
                    )
                    if (FileUtils.exportNoteAsTxt(this, note, uri)) {
                        Toast.makeText(this, "Exported as TXT", Toast.LENGTH_SHORT).show()
                    }
                }
                REQUEST_EXPORT_PDF -> {
                    val note = Note(
                        id = noteId,
                        title = titleEditText.text.toString(),
                        content = contentEditText.text.toString(),
                        plainText = contentEditText.text.toString()
                    )
                    if (PdfExporter.exportNoteToPdf(this, note, uri)) {
                        Toast.makeText(this, "Exported as PDF", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        autoSave()
    }

    private fun autoSave() {
        val title = titleEditText.text.toString().trim()
        val content = contentEditText.text.toString()
        if (title.isNotEmpty() || content.isNotEmpty()) {
            saveNote()
        }
    }

    companion object {
        private const val REQUEST_EXPORT_TXT = 1001
        private const val REQUEST_EXPORT_PDF = 1002
    }
}
