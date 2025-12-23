package com.azazanwar.softnotes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// AndroidViewModel is a ViewModel that is aware of the Application context.
class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val noteDao: NoteDao
    // StateFlow to hold the list of all notes.
    // The UI will collect this flow to get updates automatically.
    val allNotes: StateFlow<List<Note>>
    private val backupRepository = BackupRepository()


    init {
        // Get a reference to the DAO from the database instance.
        val database = NoteDatabase.getDatabase(application)
        noteDao = database.noteDao()
        // Initialize allNotes by converting the Flow from the DAO into a StateFlow.
        // This makes it easy for the Compose UI to collect the data.
        allNotes = noteDao.getAllNotes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    /**
     * Launch a new coroutine to insert a note in a non-blocking way
     */
    fun insert(note: Note) = viewModelScope.launch {
        noteDao.insert(note)
    }
    // Add this function to update a note
    fun update(note: Note) = viewModelScope.launch {
        noteDao.update(note)
    }
    // Inside NoteViewModel class
    fun delete(note: Note) = viewModelScope.launch {
        noteDao.delete(note)
    }
    // Add this function to get a single note
    fun getNoteById(noteId: Int): Flow<Note> {
        return noteDao.getNoteById(noteId)
    }

    fun backupNotesToCloud(onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            // Get current value of allNotes
            val currentNotes = allNotes.value

            backupRepository.backupNotes(
                notes = currentNotes,
                onSuccess = { onResult(true, "Backup successful!") },
                onFailure = { e -> onResult(false, "Backup failed: ${e.localizedMessage}") }
            )
        }
    }

    fun restoreNotesFromCloud(onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            backupRepository.restoreNotes(
                onSuccess = { notes ->
                    viewModelScope.launch {
                        // Clear local DB and insert cloud notes
                        // WARNING: This replaces local data.
                        // In a real app, you might want to merge.
                        notes.forEach { note ->
                            noteDao.insert(note)
                        }
                    }
                    onResult(true, "Notes restored! (${notes.size} notes)")
                },
                onFailure = { e -> onResult(false, "Restore failed: ${e.localizedMessage}") }
            )
        }
    }
}
