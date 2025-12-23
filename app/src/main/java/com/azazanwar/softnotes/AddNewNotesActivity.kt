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
import androidx.compose.runtime.Composable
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

class AddNewNotesActivity : ComponentActivity() {

    // Get a reference to the ViewModel
    private val noteViewModel: NoteViewModel by viewModels()
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge is not needed here as Scaffold handles insets
        setContent {
            SoftNotesTheme {
                // A state for the note title
                var title by remember { mutableStateOf("") }
                // A state for the note content
                var content by remember { mutableStateOf("") }
                val context = LocalContext.current

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Add New Note") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.primary
                            ),
                            // Navigation icon to go back
                            navigationIcon = {
                                IconButton(onClick = {
                                    // Finish the activity to go back to the previous screen
                                    finish()
                                }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            },
                            actions = {
                                // Save button
                                IconButton(onClick = {
                                    if (title.isBlank() || content.isBlank()) {
                                        Toast.makeText(context, "Title and content cannot be empty.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        // Create a Note object from the input fields
                                        val newNote = Note(title = title, content = content)

                                        // Use the ViewModel to insert the note
                                        noteViewModel.insert(newNote)
                                        Toast.makeText(context, "Note Saved!", Toast.LENGTH_SHORT).show()
                                        finish() // Go back after saving
                                    }
                                }) {
                                    Icon(Icons.Default.Done, contentDescription = "Save Note")
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    // The main content of the screen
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

@Composable
fun NoteInputFields(
    modifier: Modifier = Modifier,
    title: String,
    onTitleChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit
) {
    Column(modifier = modifier.padding(16.dp)) {
        // Text field for the note title
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 24.sp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary
            )
        )

        // Text field for the note content
        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            label = { Text("Content") },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp),
            textStyle = TextStyle(fontSize = 18.sp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}
