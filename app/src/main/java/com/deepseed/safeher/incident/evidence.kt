package com.deepseed.safeher.incident

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.cloudinary.android.preprocess.ImagePreprocessChain
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val CLOUDINARY_UPLOAD_PRESET = "safeher evidence"

data class EvidenceItem(
    val id: String = "",
    val url: String = "",
    val publicId: String = "",
    val fileName: String = "",
    val uploadedAt: String = ""
)

object EvidenceRepository {
    private val firestore = FirebaseFirestore.getInstance()

    private fun evidenceCollection() = run {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("User must be logged in")
        firestore.collection("users").document(uid).collection("evidence")
    }

    suspend fun saveEvidence(url: String, publicId: String, fileName: String) {
        val newDoc = evidenceCollection().document()
        val dateFormat = SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault())
        val item = EvidenceItem(
            id = newDoc.id,
            url = url,
            publicId = publicId,
            fileName = fileName,
            uploadedAt = dateFormat.format(Date())
        )
        newDoc.set(item).await()
    }

    suspend fun getEvidence(): List<EvidenceItem> {
        val snapshot = evidenceCollection().get().await()
        return snapshot.documents.mapNotNull { it.toObject(EvidenceItem::class.java) }
    }

    suspend fun deleteEvidence(id: String) {
        evidenceCollection().document(id).delete().await()
    }
}

fun getFileName(context: Context, uri: Uri): String {
    var name = ""
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) name = it.getString(nameIndex)
        }
    }
    if (name.isEmpty()) {
        name = uri.lastPathSegment ?: "evidence"
    }
    return name
}

suspend fun uploadWithProgress(
    context: Context,
    uri: Uri,
    onProgress: (Int) -> Unit
): Map<String, Any>? = callbackFlow {
    val mimeType = context.contentResolver.getType(uri) ?: ""
    val resourceType = when {
        mimeType.startsWith("audio/") -> "video"
        else -> "auto"
    }

    Log.d("Cloudinary", "Starting MediaManager upload for URI: $uri (MIME: $mimeType)")

    var uploadRequest = MediaManager.get().upload(uri)
        .option("upload_preset", CLOUDINARY_UPLOAD_PRESET)
        .option("resource_type", resourceType)

    // Optimize photo uploads: Resize large images to max 1200px to make upload much faster
    if (resourceType != "video") {
        uploadRequest = uploadRequest.preprocess(ImagePreprocessChain.limitDimensionsChain(1200, 1200))
    }

    uploadRequest.callback(object : UploadCallback {
            override fun onStart(requestId: String?) {
                Log.d("Cloudinary", "Upload started: $requestId")
            }

            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                val progress = if (totalBytes > 0) (bytes * 100 / totalBytes).toInt() else 0
                onProgress(progress)
            }

            override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                val url = resultData?.get("secure_url") as? String ?: ""
                val publicId = resultData?.get("public_id") as? String ?: ""
                Log.d("Cloudinary", "Upload success: $url")
                trySend(mapOf("url" to url, "publicId" to publicId))
                close()
            }

            override fun onError(requestId: String?, error: ErrorInfo?) {
                val errorMsg = error?.description ?: "Unknown Error"
                Log.e("Cloudinary", "Upload error: $errorMsg")
                trySend(mapOf("url" to "ERROR", "error" to errorMsg))
                close()
            }

            override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                Log.d("Cloudinary", "Upload rescheduled")
            }
        })
        .dispatch(context)

    awaitClose { /* Cleanup */ }
}.first()
