package com.azazanwar.softnotes

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azazanwar.softnotes.ui.theme.SoftNotesTheme

class NoteDetailActivity : ComponentActivity() {

    private val noteViewModel: NoteViewModel by viewModels()
    private var noteId: Int = -1

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get the note ID passed from MainActivity
        noteId = intent.getIntExtra("note_id", -1)

        setContent {
            SoftNotesTheme {
                // Observe the specific note from the ViewModel
                val note by noteViewModel.getNoteById(noteId).collectAsState(initial = null)

                // States for the text fields
                var title by remember { mutableStateOf("") }
                var content by remember { mutableStateOf("") }
                val context = LocalContext.current

                // `LaunchedEffect` will run when 'note' changes.
                // It populates the text fields once the note data is loaded from the database.
                LaunchedEffect(note) {
                    note?.let {
                        title = it.title
                        content = it.content
                    }
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Edit Note") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.primary
                            ),
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            },
                            actions = {
                                // Save button
                                IconButton(onClick = {
                                    if (title.isBlank() || content.isBlank()) {
                                        Toast.makeText(context, "Title and content cannot be empty.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        // Create an updated Note object
                                        val updatedNote = Note(
                                            id = noteId,
                                            title = title,
                                            content = content,
                                            timestamp = System.currentTimeMillis())
                                        // Use the ViewModel to update the note
                                        noteViewModel.update(updatedNote)

                                        Toast.makeText(context, "Note Updated!", Toast.LENGTH_SHORT).show()
                                        finish() // Go back after updating
                                    }
                                }) {
                                    Icon(Icons.Default.Done, contentDescription = "Update Note")
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    // Re-use the same input fields composable from AddNewNotesActivity
                    NoteInputFields(
                        modifier = Modifier.padding(innerPadding),
                        title = title,
                        onTitleChange = { title = it },
                        content = content,
                        onContentChange = { content = it }
                    )
                }
            }
        }
    }
}
