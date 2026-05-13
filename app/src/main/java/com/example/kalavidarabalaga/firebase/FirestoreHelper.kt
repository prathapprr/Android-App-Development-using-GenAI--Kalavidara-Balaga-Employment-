package com.example.kalavidarabalaga.firebase

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.kalavidarabalaga.models.Artist
import com.example.kalavidarabalaga.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreHelper {
    private val db = FirebaseFirestore.getInstance()
    
    // Uses default bucket from google-services.json (storage_bucket)
    private val storage = FirebaseStorage.getInstance()

    suspend fun uploadImage(context: Context, imageUri: Uri): String {
        val fileName = "artists/${UUID.randomUUID()}.jpg"
        val storageRef = storage.reference.child(fileName)
        val metadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        return try {
            Log.d("FirestoreHelper", "Uploading to bucket: ${storageRef.bucket}")
            Log.d("FirestoreHelper", "File path: ${storageRef.path}")

            val inputStream = context.contentResolver.openInputStream(imageUri)
                ?: throw Exception("Could not read the selected image. Please pick the photo again.")

            inputStream.use { stream ->
                storageRef.putStream(stream, metadata).await()
            }
            Log.d("FirestoreHelper", "Upload successful: ${storageRef.path}")

            val downloadUrl = storageRef.downloadUrl.await().toString()
            Log.d("FirestoreHelper", "Download URL: $downloadUrl")

            downloadUrl
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("FirestoreHelper", "Upload failed error: ${e.message}")

            val message = when {
                e is StorageException && e.errorCode == StorageException.ERROR_OBJECT_NOT_FOUND ->
                    "Storage bucket or object issue. Open Firebase Console → Storage, confirm it is enabled, and check Storage rules allow read/write."
                e is StorageException && e.errorCode == StorageException.ERROR_NOT_AUTHORIZED ->
                    "Permission denied. Check your Firebase Storage Rules."
                else -> e.localizedMessage ?: "Unknown storage error"
            }

            throw Exception("Storage Upload Failed: $message")
        }
    }

    suspend fun saveArtist(artist: Artist): Boolean {
        return try {
            val document = db.collection(Constants.COLLECTION_ARTISTS).document()
            artist.id = document.id
            document.set(artist).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreHelper", "Firestore save error", e)
            false
        }
    }

    suspend fun getArtists(): List<Artist> {
        return try {
            val snapshot = db.collection(Constants.COLLECTION_ARTISTS).get().await()
            snapshot.toObjects(Artist::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreHelper", "Firestore get error", e)
            emptyList()
        }
    }
}
