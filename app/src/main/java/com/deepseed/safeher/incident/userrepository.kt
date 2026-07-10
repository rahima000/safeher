package com.deepseed.safeher.incident

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object UserRepository {

    private val firestore: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    suspend fun isCurrentUserAdmin(): Boolean {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return false
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            doc.getBoolean("isAdmin") == true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getJournalPin(): String? {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return try {
            // Try cache first for instant loading
            val cacheDoc = firestore.collection("users").document(uid).get(com.google.firebase.firestore.Source.CACHE).await()
            val pin = cacheDoc.getString("journalPin")
            if (pin != null) return pin

            // If not in cache, try network
            val doc = firestore.collection("users").document(uid).get().await()
            doc.getString("journalPin")
        } catch (_: Exception) {
            // If cache fails, fallback to network normally
            try {
                val doc = firestore.collection("users").document(uid).get().await()
                doc.getString("journalPin")
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun saveJournalPin(pin: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            firestore.collection("users").document(uid)
                .set(mapOf("journalPin" to pin), com.google.firebase.firestore.SetOptions.merge()).await()
        } catch (_: Exception) {
            // Error handling
        }
    }
}
