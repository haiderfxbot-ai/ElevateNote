package com.elevatenote.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.elevatenote.app.data.database.ElevateNoteDatabase
import com.elevatenote.app.data.repository.NoteRepository
import com.elevatenote.app.util.PrefsManager

class ElevateNoteApp : Application() {

    val database by lazy { ElevateNoteDatabase.getDatabase(this) }
    val repository by lazy {
        NoteRepository(
            database.noteDao(),
            database.categoryDao(),
            database.tagDao(),
            database.noteVersionDao()
        )
    }
    val prefsManager by lazy { PrefsManager(this) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Note Reminders",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Reminders for notes"
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "elevate_note_channel"
    }
}
