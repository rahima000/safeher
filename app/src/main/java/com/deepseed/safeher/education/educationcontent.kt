package com.deepseed.safeher.education

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PropertyName
import kotlinx.coroutines.tasks.await

data class EducationItem(
    val id: String = "",
    val category: String = "",
    val myth: String = "",
    val fact: String = "",
    val title: String = "",
    val text: String = "",
    @get:PropertyName("isHealthy")
    @set:PropertyName("isHealthy")
    @PropertyName("isHealthy")
    var isHealthy: Boolean = false
)

object EducationRepository {

    private val firestore get() = FirebaseFirestore.getInstance()

    suspend fun getByCategory(category: String): List<EducationItem> {
        val snapshot = firestore.collection("education_content")
            .whereEqualTo("category", category)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(EducationItem::class.java)?.copy(id = doc.id)
        }
    }
}