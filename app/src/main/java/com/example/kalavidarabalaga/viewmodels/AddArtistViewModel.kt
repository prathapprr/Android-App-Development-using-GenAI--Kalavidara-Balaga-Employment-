package com.example.kalavidarabalaga.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kalavidarabalaga.BuildConfig
import com.example.kalavidarabalaga.models.Artist
import com.example.kalavidarabalaga.models.TroupeProfile
import com.example.kalavidarabalaga.repository.ArtistRepository
import com.example.kalavidarabalaga.utils.Constants
import com.example.kalavidarabalaga.utils.Resource
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddArtistViewModel(private val repository: ArtistRepository) : ViewModel() {

    private val _submissionState = MutableStateFlow<Resource<Boolean>?>(null)
    val submissionState: StateFlow<Resource<Boolean>?> = _submissionState

    fun registerTroupe(
        context: Context,
        troupe: TroupeProfile,
        imageUris: List<Uri>
    ) {
        viewModelScope.launch {
            _submissionState.value = Resource.Loading
            
            try {
                var finalImageUrls = listOf("https://firebasestorage.googleapis.com/v0/b/kalavidara-balaga-835c0.appspot.com/o/placeholders%2Fdefault_artist.png?alt=media")
                
                if (imageUris.isNotEmpty()) {
                    when (val imageResult = repository.uploadImages(context, imageUris)) {
                        is Resource.Success -> finalImageUrls = imageResult.data
                        is Resource.Error -> {
                            _submissionState.value = Resource.Error("Upload Failed: ${imageResult.message}")
                            return@launch
                        }
                        is Resource.Loading -> {}
                    }
                }

                val finalTroupe = troupe.copy(
                    imageUrls = finalImageUrls
                )

                val saveResult = repository.saveTroupe(finalTroupe)
                _submissionState.value = saveResult

            } catch (e: Exception) {
                _submissionState.value = Resource.Error(e.localizedMessage ?: "Unknown error occurred")
            }
        }
    }

    fun saveArtist(
        context: Context,
        name: String,
        contact: String,
        equipment: String,
        district: String,
        artType: String,
        imageUris: List<Uri>
    ) {
        viewModelScope.launch {
            _submissionState.value = Resource.Loading
            
            try {
                var finalImageUrls = listOf("https://firebasestorage.googleapis.com/v0/b/kalavidara-balaga.appspot.com/o/placeholders%2Fdefault_artist.png?alt=media")
                
                if (imageUris.isNotEmpty()) {
                    when (val imageResult = repository.uploadImages(context, imageUris)) {
                        is Resource.Success -> finalImageUrls = imageResult.data
                        is Resource.Error -> {
                            _submissionState.value = Resource.Error("Image Upload Failed: ${imageResult.message}")
                            return@launch
                        }
                        is Resource.Loading -> {}
                    }
                }

                val aiDescription = generateAiDescription(name, artType, district)

                val artist = Artist(
                    name = name,
                    contact = contact,
                    district = district,
                    artType = artType,
                    equipment = equipment,
                    imageUrl = finalImageUrls.first(),
                    aiDescription = aiDescription,
                    gallery = finalImageUrls
                )

                val saveResult = repository.saveArtist(artist)
                _submissionState.value = saveResult

            } catch (e: Exception) {
                _submissionState.value = Resource.Error(e.localizedMessage ?: "Unknown error occurred")
            }
        }
    }

    private suspend fun generateAiDescription(name: String, artType: String, district: String): String {
        return try {
            val geminiApiKey = BuildConfig.GEMINI_API_KEY
            if (geminiApiKey.isEmpty() || geminiApiKey.startsWith("YOUR_")) {
                return "A wonderful $artType troupe from $district district, dedicated to Karnataka's folk heritage."
            }

            val generativeModel = GenerativeModel(
                modelName = "gemini-pro",
                apiKey = geminiApiKey
            )

            val prompt = String.format(Constants.GEN_AI_PROMPT, name, artType, district)
            val response = generativeModel.generateContent(prompt)
            response.text ?: "A traditional folk troupe representing the cultural spirit of $district."

        } catch (e: Exception) {
            "A traditional folk troupe representing Karnataka's vibrant heritage."
        }
    }
}

class AddArtistViewModelFactory(
    private val repository: ArtistRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddArtistViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddArtistViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
