package com.deepseed.safeher.incident

import com.deepseed.safeher.location.SosLocation
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

enum class IncidentType {
    PHYSICAL_ABUSE,
    SEXUAL_ABUSE,
    EMOTIONAL_ABUSE,
    HARASSMENT,
    STALKING,
    OTHER,
}

data class Report(
    val id: String = "",
    val incidentType: String = "",
    val description: String = "",
    val locationDescription: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isAnonymous: Boolean = false,
    val reporterEmail: String = "",
    val photoUrl: String = "",
    val timestamp: Timestamp = Timestamp.now(),
)

object ReportRepository {

    private val firestore get() = FirebaseFirestore.getInstance()

    private fun reportsCollection(): com.google.firebase.firestore.CollectionReference {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("User must be logged in")
        return firestore.collection("users").document(uid).collection("reports")
    }

    private fun DocumentSnapshot.toReport(): Report? {
        return try {
            val id = getString("id") ?: ""
            val incidentType = getString("incidentType") ?: ""
            val description = getString("description") ?: ""
            val locationDescription = getString("locationDescription") ?: ""
            val latitude = getDouble("latitude")
            val longitude = getDouble("longitude")
            val isAnonymous = getBoolean("isAnonymous") ?: false
            val photoUrl = getString("photoUrl") ?: ""
            
            val timestamp = when (val rawTimestamp = get("timestamp")) {
                is Timestamp -> rawTimestamp
                is Long -> Timestamp(rawTimestamp / 1000, ((rawTimestamp % 1000) * 1000000).toInt())
                else -> Timestamp.now()
            }

            Report(
                id, incidentType, description, locationDescription,
                latitude, longitude, isAnonymous, "", photoUrl, timestamp,
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun submitReport(
        incidentType: IncidentType,
        description: String,
        locationDescription: String,
        location: SosLocation?,
        isAnonymous: Boolean,
        photoUrl: String = "",
    ) {
        val newDoc = reportsCollection().document()
        val currentEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
        val report = Report(
            id = newDoc.id,
            incidentType = incidentType.name,
            description = description,
            locationDescription = locationDescription,
            latitude = location?.latitude,
            longitude = location?.longitude,
            isAnonymous = isAnonymous,
            reporterEmail = if (isAnonymous) "" else currentEmail,
            photoUrl = photoUrl,
            timestamp = Timestamp.now(),
        )
        newDoc.set(report).await()
    }

    suspend fun getReports(): List<Report> {
        val snapshot = reportsCollection()
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toReport() }
    }
}
