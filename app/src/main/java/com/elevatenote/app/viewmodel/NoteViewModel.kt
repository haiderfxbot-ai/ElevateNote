package com.elevatenote.app.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.elevatenote.app.ElevateNoteApp
import com.elevatenote.app.data.entity.Category
import com.elevatenote.app.data.entity.Note
import com.elevatenote.app.data.entity.NoteVersion
import com.elevatenote.app.data.entity.Tag
import com.elevatenote.app.data.repository.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository = (application as ElevateNoteApp).repository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId

    private val _selectedTagName = MutableStateFlow<String?>(null)
    val selectedTagName: StateFlow<String?> = _selectedTagName

    private val _sortOrder = MutableStateFlow(0)
    val sortOrder: StateFlow<Int> = _sortOrder

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<Note>> = combine(
        _searchQuery,
        _selectedCategoryId,
        _selectedTagName,
        _sortOrder
    ) { query, categoryId, tagName, sortOrder ->
        Quadruple(query, categoryId, tagName, sortOrder)
    }.flatMapLatest { (query, categoryId, tagName, sortOrder) ->
        when {
            query.isNotEmpty() -> repository.searchNotes(query)
            categoryId != null -> repository.getNotesByCategory(categoryId)
            tagName != null -> repository.getNotesByTag(tagName)
            else -> when (sortOrder) {
                1 -> repository.getNotesSortedByCreated()
                2 -> repository.getNotesSortedByTitle()
                3 -> repository.getNotesSortedByColor()
                else -> repository.allNotes
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pinnedNotes: StateFlow<List<Note>> = repository.pinnedNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteNotes: StateFlow<List<Note>> = repository.favoriteNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedNotes: StateFlow<List<Note>> = repository.archivedNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deletedNotes: StateFlow<List<Note>> = repository.deletedNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tags: StateFlow<List<Tag>> = repository.allTags
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeNoteCount: StateFlow<Int> = repository.activeNoteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val deletedNoteCount: StateFlow<Int> = repository.deletedNoteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(categoryId: Long?) {
        _selectedCategoryId.value = categoryId
        _selectedTagName.value = null
    }

    fun setSelectedTag(tagName: String?) {
        _selectedTagName.value = tagName
        _selectedCategoryId.value = null
    }

    fun setSortOrder(order: Int) {
        _sortOrder.value = order
    }

    fun insertNote(note: Note, onResult: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = repository.insertNote(note)
        onResult(id)
    }

    fun updateNote(note: Note) = viewModelScope.launch {
        repository.updateNote(note)
    }

    fun deleteNote(note: Note) = viewModelScope.launch {
        repository.moveToTrash(note.id)
    }

    fun permanentlyDeleteNote(noteId: Long) = viewModelScope.launch {
        repository.permanentlyDeleteNote(noteId)
    }

    fun restoreNote(noteId: Long) = viewModelScope.launch {
        repository.restoreFromTrash(noteId)
    }

    fun togglePin(note: Note) = viewModelScope.launch {
        repository.togglePin(note.id, !note.isPinned)
    }

    fun toggleFavorite(note: Note) = viewModelScope.launch {
        repository.toggleFavorite(note.id, !note.isFavorite)
    }

    fun toggleArchive(note: Note) = viewModelScope.launch {
        repository.toggleArchive(note.id, !note.isArchived)
    }

    fun updateNoteColor(noteId: Long, color: Int) = viewModelScope.launch {
        repository.updateNoteColor(noteId, color)
    }

    fun duplicateNote(note: Note) = viewModelScope.launch {
        val newNote = note.copy(
            id = 0,
            title = "${note.title} (Copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            isPinned = false,
            isFavorite = false
        )
        repository.insertNote(newNote)
    }

    fun createVersion(note: Note) = viewModelScope.launch {
        repository.createNoteVersion(note)
    }

    fun getVersions(noteId: Long): Flow<List<NoteVersion>> {
        return repository.getVersionsForNote(noteId)
    }

    // Category operations
    fun insertCategory(category: Category) = viewModelScope.launch {
        repository.insertCategory(category)
    }

    fun updateCategory(category: Category) = viewModelScope.launch {
        repository.updateCategory(category)
    }

    fun deleteCategory(category: Category) = viewModelScope.launch {
        repository.deleteCategory(category)
    }

    // Tag operations
    fun insertTag(tag: Tag) = viewModelScope.launch {
        repository.insertTag(tag)
    }

    fun updateTag(tag: Tag) = viewModelScope.launch {
        repository.updateTag(tag)
    }

    fun deleteTag(tag: Tag) = viewModelScope.launch {
        repository.deleteTag(tag)
    }

    fun emptyTrash() = viewModelScope.launch {
        val threshold = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        repository.permanentlyDeleteOldNotes(threshold)
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
