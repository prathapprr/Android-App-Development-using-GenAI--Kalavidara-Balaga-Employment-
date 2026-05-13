package com.example.kalavidarabalaga.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.kalavidarabalaga.models.Artist
import com.example.kalavidarabalaga.models.TroupeProfile
import com.example.kalavidarabalaga.utils.Constants
import com.example.kalavidarabalaga.utils.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ArtistRepository {
    private val db = FirebaseFirestore.getInstance()
    private val client = OkHttpClient()

    suspend fun uploadImages(context: Context, imageUris: List<Uri>): Resource<List<String>> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val uploadedUrls = mutableListOf<String>()
        try {
            for (uri in imageUris) {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: continue
                
                val bytes = inputStream.readBytes()
                inputStream.close()

                val mediaType = "image/jpeg".toMediaTypeOrNull()
                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("image", "upload_${UUID.randomUUID()}.jpg", 
                        bytes.toRequestBody(mediaType))
                    .build()

                val request = Request.Builder()
                    .url("https://api.imgbb.com/1/upload?key=${Constants.IMGBB_API_KEY}")
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && responseBody != null) {
                    val json = org.json.JSONObject(responseBody)
                    val directUrl = json.getJSONObject("data").getString("url")
                    uploadedUrls.add(directUrl)
                }
            }
            
            if (uploadedUrls.isEmpty() && imageUris.isNotEmpty()) {
                Resource.Error("Failed to upload any images", null)
            } else {
                Resource.Success(uploadedUrls)
            }
        } catch (e: Exception) {
            Resource.Error("Image Upload Error: ${e.localizedMessage}", e)
        }
    }

    suspend fun saveArtist(artist: Artist): Resource<Boolean> {
        return try {
            val document = db.collection(Constants.COLLECTION_ARTISTS).document()
            artist.id = document.id
            document.set(artist).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error("Failed to save artist: ${e.localizedMessage}", e)
        }
    }

    suspend fun saveTroupe(troupe: TroupeProfile): Resource<Boolean> {
        return try {
            val document = db.collection(Constants.COLLECTION_TROUPES).document()
            val finalTroupe = troupe.copy(id = document.id)
            document.set(finalTroupe).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error("Failed to save troupe: ${e.localizedMessage}", e)
        }
    }

    fun getArtistsFlow(): Flow<Resource<List<Artist>>> = callbackFlow {
        trySend(Resource.Loading)
        
        val listener = db.collection(Constants.COLLECTION_ARTISTS)
            // .orderBy("name", Query.Direction.ASCENDING) // Can add ordering if needed
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.localizedMessage ?: "Unknown error", error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val artists = snapshot.toObjects(Artist::class.java)
                    trySend(Resource.Success(artists))
                } else {
                    trySend(Resource.Success(emptyList()))
                }
            }

        awaitClose {
            listener.remove()
        }
    }
}
