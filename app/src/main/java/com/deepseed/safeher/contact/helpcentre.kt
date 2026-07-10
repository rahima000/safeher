package com.deepseed.safeher.contact

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

enum class HelpType {
    SUPPORT_ORG,
    POLICE,
    HOSPITAL,
}

data class HelpCenter(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val address: String = "",
    val phoneNumber: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
)

object HelpCenterRepository {

    private val firestore get() = FirebaseFirestore.getInstance()

    suspend fun getHelpCenters(): List<HelpCenter> {
        return try {
            val snapshot = withTimeoutOrNull(5000) {
                firestore.collection("help_centers").get(Source.DEFAULT).await()
            } ?: firestore.collection("help_centers").get(Source.CACHE).await()
            
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(HelpCenter::class.java)?.copy(id = doc.id)
            }
        } catch (_: Exception) {
            try {
                val snapshot = firestore.collection("help_centers").get(Source.CACHE).await()
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(HelpCenter::class.java)?.copy(id = doc.id)
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}