package com.elevatenote.app.util

import android.content.Context
import android.net.Uri
import com.elevatenote.app.data.entity.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.*

object FileUtils {

    private val gson = Gson()

    fun exportNoteAsTxt(context: Context, note: Note, uri: Uri): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                val writer = OutputStreamWriter(outputStream)
                writer.write("Title: ${note.title}\n")
                writer.write("Created: ${formatDate(note.createdAt)}\n")
                writer.write("Modified: ${formatDate(note.updatedAt)}\n")
                writer.write("-".repeat(40) + "\n\n")
                writer.write(note.plainText)
                writer.flush()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun importNoteFromTxt(context: Context, uri: Uri): Note? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val reader = BufferedReader(InputStreamReader(inputStream))
                val content = reader.readText()
                val lines = content.split("\n")
                var title = ""
                var body = content
                if (lines.isNotEmpty() && lines[0].startsWith("Title: ")) {
                    title = lines[0].removePrefix("Title: ").trim()
                    val bodyStart = content.indexOf("\n\n")
                    if (bodyStart != -1) {
                        body = content.substring(bodyStart + 2)
                    }
                }
                Note(
                    title = title,
                    content = body,
                    plainText = body,
                    wordCount = body.split("\\s+".toRegex()).filter { it.isNotEmpty() }.size,
                    characterCount = body.length
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    fun backupNotes(notes: List<Note>, context: Context, uri: Uri): Boolean {
        return try {
            val json = gson.toJson(notes)
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                val writer = OutputStreamWriter(outputStream)
                writer.write(json)
                writer.flush()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun restoreNotes(context: Context, uri: Uri): List<Note>? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val reader = BufferedReader(InputStreamReader(inputStream))
                val json = reader.readText()
                val type = object : TypeToken<List<Note>>() {}.type
                gson.fromJson<List<Note>>(json, type)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun getFileName(context: Context, uri: Uri): String {
        var name = "note"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    fun generateExportFileName(note: Note): String {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val dateStr = sdf.format(Date())
        val titlePart = note.title.take(20).replace("[^a-zA-Z0-9]".toRegex(), "_")
        return "ElevateNote_${titlePart}_${dateStr}"
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
