
package com.example.data.repository

import com.example.data.dao.NoteDao
import com.example.data.model.NoteEntity
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    fun getAllNotes(): Flow<List<NoteEntity>> {
        return noteDao.getAllNotes()
    }

    fun searchNotes(query: String): Flow<List<NoteEntity>> {
        return noteDao.searchNotes(query.trim())
    }

    fun getNotesByCategory(
        category: String
    ): Flow<List<NoteEntity>> {
        return noteDao.getNotesByCategory(category)
    }

    suspend fun getNoteById(id: Long): NoteEntity? {
        return noteDao.getNoteById(id)
    }

    suspend fun createNote(
        title: String,
        content: String,
        category: String = "Personal"
    ): Long {
        val now = System.currentTimeMillis()

        return noteDao.insertNote(
            NoteEntity(
                title = title.trim(),
                content = content.trim(),
                category = category,
                isPinned = false,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateNote(
        note: NoteEntity,
        title: String,
        content: String,
        category: String
    ) {
        noteDao.updateNote(
            note.copy(
                title = title.trim(),
                content = content.trim(),
                category = category,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun togglePin(note: NoteEntity) {
        noteDao.updatePinStatus(
            id = note.id,
            isPinned = !note.isPinned,
            updatedAt = System.currentTimeMillis()
        )
    }
}
