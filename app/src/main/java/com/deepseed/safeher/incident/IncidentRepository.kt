package com.deepseed.safeher.incident

import com.deepseed.safeher.location.SosLocation
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class Incident(
    val id: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val smsSent: Boolean = false,
    val title: String = "", // Added title field
    val note: String = "",
    val source: String = "sos",
    val timestamp: Timestamp = Timestamp.now(),
)

object IncidentRepository {

    private val firestore get() = FirebaseFirestore.getInstance()

    private fun incidentsCollection(): com.google.firebase.firestore.CollectionReference {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("User must be logged in")
        return firestore.collection("users").document(uid).collection("incidents")
    }

    private fun DocumentSnapshot.toIncident(): Incident? {
        return try {
            val id = getString("id") ?: ""
            val latitude = getDouble("latitude")
            val longitude = getDouble("longitude")
            val smsSent = getBoolean("smsSent") ?: false
            val title = getString("title") ?: "" // Read title
            val note = getString("note") ?: ""
            val source = getString("source") ?: "sos"

            // Handle timestamp flexibly (could be Timestamp or Long)
            val timestamp = when (val rawTimestamp = get("timestamp")) {
                is Timestamp -> rawTimestamp
                is Long -> Timestamp(rawTimestamp / 1000, ((rawTimestamp % 1000) * 1000000).toInt())
                else -> Timestamp.now()
            }

            Incident(id, latitude, longitude, smsSent, title, note, source, timestamp)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun logIncident(location: SosLocation?, smsSent: Boolean) {
        val newDoc = incidentsCollection().document()
        val incident = Incident(
            id = newDoc.id,
            latitude = location?.latitude,
            longitude = location?.longitude,
            smsSent = smsSent,
            source = "sos",
            timestamp = Timestamp.now(),
        )
        newDoc.set(incident).await()
    }

    suspend fun addJournalEntry(title: String, note: String) {
        val newDoc = incidentsCollection().document()
        val incident = Incident(
            id = newDoc.id,
            title = title,
            note = note,
            source = "journal",
            timestamp = Timestamp.now(),
        )
        newDoc.set(incident).await()
    }

    suspend fun updateJournalEntry(id: String, title: String, note: String) {
        incidentsCollection().document(id).update(
            mapOf(
                "title" to title,
                "note" to note
            )
        ).await()
    }

    fun getIncidentsFlow(): Flow<List<Incident>> = callbackFlow {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            close(IllegalStateException("User must be logged in"))
            return@callbackFlow
        }

        val subscription = firestore.collection("users").document(uid).collection("incidents")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toIncident() }
                    trySend(list)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun deleteIncident(incidentId: String) {
        incidentsCollection().document(incidentId).delete().await()
    }
}
