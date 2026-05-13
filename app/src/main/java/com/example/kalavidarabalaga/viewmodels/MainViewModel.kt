package com.example.kalavidarabalaga.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kalavidarabalaga.models.Artist
import com.example.kalavidarabalaga.repository.ArtistRepository
import com.example.kalavidarabalaga.utils.FavoritesManager
import com.example.kalavidarabalaga.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MainViewModel(
    private val repository: ArtistRepository,
    private val favoritesManager: FavoritesManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _artFilter = MutableStateFlow("All Art Types")
    private val _showingFavorites = MutableStateFlow(false)
    private val _favoritesTrigger = MutableStateFlow(0)
    
    private val _isAscending = MutableStateFlow(true)

    private val artistsFlow = repository.getArtistsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Resource.Loading)

    // Using a data class to group filters and avoid more than 5 parameters in combine
    private data class FilterParams(
        val query: String,
        val filter: String,
        val showFavorites: Boolean,
        val isAscending: Boolean,
        val trigger: Int
    )

    private val filterParamsFlow = combine(
        _searchQuery,
        _artFilter,
        _showingFavorites,
        _isAscending,
        _favoritesTrigger
    ) { query, filter, fav, asc, trigger ->
        FilterParams(query, filter, fav, asc, trigger)
    }

    val uiState: StateFlow<Resource<List<Artist>>> = combine(
        artistsFlow,
        filterParamsFlow
    ) { resource, filters ->
        when (resource) {
            is Resource.Success<List<Artist>> -> {
                val allArtists = resource.data
                val favIds = favoritesManager.getFavorites()
                
                val filteredList = allArtists.filter { artist ->
                    val matchesSearch = artist.name.lowercase().contains(filters.query.lowercase()) || 
                                        artist.artType.lowercase().contains(filters.query.lowercase())
                    val matchesArtType = if (filters.filter == "All Art Types") true else artist.artType == filters.filter
                    val matchesFav = if (filters.showFavorites) favIds.contains(artist.id) else true

                    matchesSearch && matchesArtType && matchesFav
                }
                
                val sortedList = if (filters.isAscending) {
                    filteredList.sortedBy { it.name.lowercase() }
                } else {
                    filteredList.sortedByDescending { it.name.lowercase() }
                }
                
                Resource.Success(sortedList)
            }
            is Resource.Error -> Resource.Error(resource.message, resource.exception)
            is Resource.Loading -> Resource.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Resource.Loading
    )


    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateArtFilter(filter: String) {
        _artFilter.value = filter
    }

    fun toggleFavoritesFilter(show: Boolean) {
        _showingFavorites.value = show
    }

    fun refreshFavorites() {
        _favoritesTrigger.value += 1
    }

    fun toggleSortOrder() {
        _isAscending.value = !_isAscending.value
    }
}
