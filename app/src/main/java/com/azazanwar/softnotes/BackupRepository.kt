package com.azazanwar.softnotes

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class BackupRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun backupNotes(notes: List<Note>, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            onFailure(Exception("User not logged in"))
            return
        }

        val batch = firestore.batch()
        val userNotesRef = firestore.collection("users").document(userId).collection("notes")

        // 1. First, delete existing backup to ensure full sync (simple approach)
        // ideally, you would diff the lists, but for simplicity, we overwrite.
        try {
            val snapshot = userNotesRef.get().await()
            for (document in snapshot) {
                batch.delete(document.reference)
            }

            // 2. Add all local notes to the batch
            notes.forEach { note ->
                // We use the local ID as the document ID to keep them consistent
                val docRef = userNotesRef.document(note.id.toString())
                batch.set(docRef, note)
            }

            // 3. Commit the batch
            batch.commit().await()
            onSuccess()
        } catch (e: Exception) {
            Log.e("BackupRepository", "Error backing up notes", e)
            onFailure(e)
        }
    }

    suspend fun restoreNotes(onSuccess: (List<Note>) -> Unit, onFailure: (Exception) -> Unit) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            onFailure(Exception("User not logged in"))
            return
        }

        try {
            val result = firestore.collection("users")
                .document(userId)
                .collection("notes")
                .get()
                .await()

            val notes = result.toObjects(Note::class.java)
            onSuccess(notes)
        } catch (e: Exception) {
            onFailure(e)
        }
    }
}
