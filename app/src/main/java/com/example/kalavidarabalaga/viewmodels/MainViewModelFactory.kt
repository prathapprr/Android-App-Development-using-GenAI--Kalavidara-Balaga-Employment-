package com.example.kalavidarabalaga.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kalavidarabalaga.repository.ArtistRepository
import com.example.kalavidarabalaga.utils.FavoritesManager

class MainViewModelFactory(
    private val repository: ArtistRepository,
    private val favoritesManager: FavoritesManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository, favoritesManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
