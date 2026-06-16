package com.elevatenote.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.elevatenote.app.data.dao.*
import com.elevatenote.app.data.entity.*

@Database(
    entities = [Note::class, Category::class, Tag::class, NoteVersion::class],
    version = 1,
    exportSchema = false
)
abstract class ElevateNoteDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun categoryDao(): CategoryDao
    abstract fun tagDao(): TagDao
    abstract fun noteVersionDao(): NoteVersionDao

    companion object {
        @Volatile
        private var INSTANCE: ElevateNoteDatabase? = null

        fun getDatabase(context: Context): ElevateNoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ElevateNoteDatabase::class.java,
                    "elevate_note_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
