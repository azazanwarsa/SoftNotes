package com.azazanwar.softnotes

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.azazanwar.softnotes.ui.theme.SoftNotesTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat


class MainActivity : ComponentActivity() {
    // Get a reference to the same ViewModel used by AddNewNotesActivity
    private val noteViewModel: NoteViewModel by viewModels()
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoftNotesTheme {
                // Collect the notes from the ViewModel as a Compose state
                val notes by noteViewModel.allNotes.collectAsState()

                // State to manage the delete confirmation dialog
                var showDeleteDialog by remember { mutableStateOf(false) }
                var noteToDelete by remember { mutableStateOf<Note?>(null) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        val context = LocalContext.current
                        val auth: FirebaseAuth = Firebase.auth
                        TopAppBar(
                            title = { Text("SoftNotes") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.primary
                            ),
                            actions = {
                                // Backup Button
                                IconButton(onClick = {
                                    noteViewModel.backupNotesToCloud { success, message ->
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        Log.d("ONBACKUP", "Backup success: $message")
                                    }
                                }) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = "Backup Notes")
                                }

                                // Restore Button
                                IconButton(onClick = {
                                    noteViewModel.restoreNotesFromCloud { success, message ->
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = "Restore Notes")
                                }

                                // Logout Button
                                IconButton(onClick = {
                                    // Sign the user out of Firebase
                                    auth.signOut()
                                    // Show a confirmation message
                                    Toast.makeText(context, "You have been logged out.", Toast.LENGTH_SHORT).show()
                                    // Navigate back to the LogInActivity
                                    val intent = Intent(context, LogInActivity::class.java).apply {
                                        // Clear the activity stack
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                    context.startActivity(intent)
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Logout,
                                        contentDescription = "Logout"
                                    )
                                }
                            }

                        )
                    },
                    floatingActionButton = {
                        val context = LocalContext.current
                        FloatingActionButton(onClick = {
                            val intent = Intent(context, AddNewNotesActivity::class.java)
                            context.startActivity(intent)

                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Note")
                        }
                    }
                ) { innerPadding ->
                    HomeScreen(
                        modifier = Modifier.padding(innerPadding),
                        notes = notes,
                        onNoteClick = { note ->
                            // Create an Intent to start NoteDetailActivity
                            val intent = Intent(this, NoteDetailActivity::class.java).apply {
                                // Pass the ID of the clicked note
                                putExtra("note_id", note.id)
                            }
                            startActivity(intent)
                        },
                        onNoteLongClick = { note ->
                            // Set the note to be deleted and show the confirmation dialog
                            noteToDelete = note
                            showDeleteDialog = true
                        }
                    )
                    // Display Alert Dialog if showDeleteDialog is true
                    if (showDeleteDialog) {
                        AlertDialog(
                            onDismissRequest = { showDeleteDialog = false },
                            title = { Text(text = "Delete Note") },
                            text = { Text(text = "Are you sure you want to delete this note?") },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        noteToDelete?.let { noteViewModel.delete(it) }
                                        showDeleteDialog = false
                                        Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text("Delete")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    notes: List<Note>,
    onNoteClick: (Note) -> Unit,
    onNoteLongClick: (Note) -> Unit
){
    if (notes.isEmpty()) {
        // Show a message if there are no notes
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "No notes yet!", style = MaterialTheme.typography.titleMedium)
            Text(text = "Tap the '+' button to add a new note.", style = MaterialTheme.typography.bodySmall)
        }
    } else {
        // Display the list of notes using LazyColumn
        LazyColumn(
            modifier = modifier.padding(8.dp)
        ) {
            items(notes) { note ->
                NoteItem(
                    note = note,
                    onClick = { onNoteClick(note) },
                    onLongClick = { onNoteLongClick(note) }
                )
            }
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteItem(
    note: Note,
    onClick: () -> Unit,
    onLongClick: () -> Unit
){
    val haptic = LocalHapticFeedback.current
    // Format the date here
    val formattedDate = remember(note.timestamp) {
        val date = java.util.Date(note.timestamp)
        val format = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        format.format(date)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress) // Add vibration
                    onLongClick()
                }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = note.title,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = note.content,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Add the Date Text here
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
            Log.d("NoteItem", "Timestamp: ${note.timestamp}")

        }
    }
}
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SoftNotesTheme {
        val sampleNotes = listOf(
            Note(id = 1, title = "Sample Note", content = "This is the content of a sample note."),
            Note(id = 2, title = "Another Note", content = "This is more content for another sample note.")
        )
        HomeScreen(notes = sampleNotes, onNoteClick = {},onNoteLongClick = {})
    }
}
