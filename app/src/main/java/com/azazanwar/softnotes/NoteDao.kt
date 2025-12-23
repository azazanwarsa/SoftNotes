package com.azazanwar.softnotes

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    // Insert a new note. If a note with the same ID already exists, replace it.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note)

    // Get all notes from the table, ordered by the newest first.
    // Flow allows the UI to automatically update when the data changes.
    @Query("SELECT * FROM note_table ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<Note>>

    // Add this function to get a single note by its ID
    @Query("SELECT * FROM note_table WHERE id = :noteId")
    fun getNoteById(noteId: Int): Flow<Note>

    // Add this function to update an existing note
    @Update
    suspend fun update(note: Note)
    @Delete
    suspend fun delete(note: Note)
}
