package com.elevatenote.app.data.repository

import com.elevatenote.app.data.dao.*
import com.elevatenote.app.data.entity.*
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao,
    private val categoryDao: CategoryDao,
    private val tagDao: TagDao,
    private val noteVersionDao: NoteVersionDao
) {

    // Note operations
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    val pinnedNotes: Flow<List<Note>> = noteDao.getPinnedNotes()
    val favoriteNotes: Flow<List<Note>> = noteDao.getFavoriteNotes()
    val archivedNotes: Flow<List<Note>> = noteDao.getArchivedNotes()
    val deletedNotes: Flow<List<Note>> = noteDao.getDeletedNotes()
    val activeNoteCount: Flow<Int> = noteDao.getActiveNoteCount()
    val deletedNoteCount: Flow<Int> = noteDao.getDeletedNoteCount()

    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)
    suspend fun updateNote(note: Note) = noteDao.updateNote(note)
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
    suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)
    fun getNoteByIdLive(id: Long): Flow<Note?> = noteDao.getNoteByIdLive(id)
    suspend fun togglePin(noteId: Long, isPinned: Boolean) = noteDao.togglePin(noteId, isPinned)
    suspend fun toggleFavorite(noteId: Long, isFavorite: Boolean) = noteDao.toggleFavorite(noteId, isFavorite)
    suspend fun toggleArchive(noteId: Long, isArchived: Boolean) = noteDao.toggleArchive(noteId, isArchived)
    suspend fun moveToTrash(noteId: Long) = noteDao.moveToTrash(noteId)
    suspend fun restoreFromTrash(noteId: Long) = noteDao.restoreFromTrash(noteId)
    suspend fun permanentlyDeleteNote(noteId: Long) = noteDao.permanentlyDeleteNote(noteId)
    suspend fun permanentlyDeleteOldNotes(threshold: Long) = noteDao.permanentlyDeleteOldNotes(threshold)
    suspend fun updateNoteColor(noteId: Long, color: Int) = noteDao.updateNoteColor(noteId, color)

    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)
    fun getNotesByCategory(categoryId: Long): Flow<List<Note>> = noteDao.getNotesByCategory(categoryId)
    fun getNotesByTag(tagName: String): Flow<List<Note>> = noteDao.getNotesByTag(tagName)
    fun getNotesSortedByTitle(): Flow<List<Note>> = noteDao.getNotesSortedByTitle()
    fun getNotesSortedByCreated(): Flow<List<Note>> = noteDao.getNotesSortedByCreated()
    fun getNotesSortedByColor(): Flow<List<Note>> = noteDao.getNotesSortedByColor()

    // Category operations
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    val categoryCount: Flow<Int> = categoryDao.getCategoryCount()

    suspend fun insertCategory(category: Category): Long = categoryDao.insertCategory(category)
    suspend fun updateCategory(category: Category) = categoryDao.updateCategory(category)
    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)
    suspend fun deleteCategoryById(categoryId: Long) = categoryDao.deleteCategoryById(categoryId)
    suspend fun getCategoryById(id: Long): Category? = categoryDao.getCategoryById(id)

    // Tag operations
    val allTags: Flow<List<Tag>> = tagDao.getAllTags()
    val tagCount: Flow<Int> = tagDao.getTagCount()

    suspend fun insertTag(tag: Tag): Long = tagDao.insertTag(tag)
    suspend fun updateTag(tag: Tag) = tagDao.updateTag(tag)
    suspend fun deleteTag(tag: Tag) = tagDao.deleteTag(tag)
    suspend fun deleteTagById(tagId: Long) = tagDao.deleteTagById(tagId)
    suspend fun getTagById(id: Long): Tag? = tagDao.getTagById(id)

    // Version operations
    fun getVersionsForNote(noteId: Long): Flow<List<NoteVersion>> = noteVersionDao.getVersionsForNote(noteId)
    suspend fun insertVersion(version: NoteVersion): Long = noteVersionDao.insertVersion(version)
    suspend fun deleteVersion(version: NoteVersion) = noteVersionDao.deleteVersion(version)
    suspend fun deleteAllVersionsForNote(noteId: Long) = noteVersionDao.deleteAllVersionsForNote(noteId)
    suspend fun getMaxVersionNumber(noteId: Long): Int = noteVersionDao.getMaxVersionNumber(noteId) ?: 0

    suspend fun createNoteVersion(note: Note) {
        val maxVersion = getMaxVersionNumber(note.id)
        val version = NoteVersion(
            noteId = note.id,
            title = note.title,
            content = note.content,
            versionNumber = maxVersion + 1
        )
        insertVersion(version)
    }
}
