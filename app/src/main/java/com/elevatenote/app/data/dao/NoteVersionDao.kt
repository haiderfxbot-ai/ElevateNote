package com.elevatenote.app.data.dao

import androidx.room.*
import com.elevatenote.app.data.entity.NoteVersion
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteVersionDao {

    @Query("SELECT * FROM note_versions WHERE noteId = :noteId ORDER BY versionNumber DESC")
    fun getVersionsForNote(noteId: Long): Flow<List<NoteVersion>>

    @Query("SELECT * FROM note_versions WHERE id = :versionId")
    suspend fun getVersionById(versionId: Long): NoteVersion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: NoteVersion): Long

    @Delete
    suspend fun deleteVersion(version: NoteVersion)

    @Query("DELETE FROM note_versions WHERE noteId = :noteId")
    suspend fun deleteAllVersionsForNote(noteId: Long)

    @Query("SELECT MAX(versionNumber) FROM note_versions WHERE noteId = :noteId")
    suspend fun getMaxVersionNumber(noteId: Long): Int?
}
