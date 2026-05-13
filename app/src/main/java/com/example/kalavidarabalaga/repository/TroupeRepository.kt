package com.example.kalavidarabalaga.repository

import com.example.kalavidarabalaga.models.TroupeProfile
import com.example.kalavidarabalaga.utils.Constants
import com.example.kalavidarabalaga.utils.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestoreSettings
import kotlinx.coroutines.tasks.await

class TroupeRepository {
    private val db = FirebaseFirestore.getInstance().apply {
        // Explicitly enabling offline persistence
        firestoreSettings = firestoreSettings {
            isPersistenceEnabled = true
        }
    }
    private val collectionRef = db.collection(Constants.COLLECTION_TROUPES)

    suspend fun getAllTroupes(): Resource<List<TroupeProfile>> {
        return try {
            val snapshot = collectionRef.get().await()
            val troupes = snapshot.toObjects(TroupeProfile::class.java)
            Resource.Success(troupes)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch troupes", e)
        }
    }

    suspend fun getTroupesFiltered(district: String?, artForm: String?): Resource<List<TroupeProfile>> {
        return try {
            var query: Query = collectionRef
            
            if (!district.isNullOrEmpty()) {
                query = query.whereEqualTo("district", district)
            }
            if (!artForm.isNullOrEmpty()) {
                query = query.whereEqualTo("artForm", artForm)
            }
            
            val snapshot = query.get().await()
            val troupes = snapshot.toObjects(TroupeProfile::class.java)
            Resource.Success(troupes)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch filtered troupes", e)
        }
    }

    suspend fun saveTroupe(troupe: TroupeProfile): Resource<Boolean> {
        return try {
            val document = collectionRef.document()
            val finalTroupe = troupe.copy(id = document.id)
            document.set(finalTroupe).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to save troupe", e)
        }
    }

    suspend fun deleteTroupe(id: String): Resource<Boolean> {
        return try {
            collectionRef.document(id).delete().await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete troupe", e)
        }
    }
}
