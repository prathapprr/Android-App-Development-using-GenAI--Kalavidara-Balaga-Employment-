package com.example.kalavidarabalaga.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kalavidarabalaga.models.TroupeProfile
import com.example.kalavidarabalaga.repository.TroupeRepository
import com.example.kalavidarabalaga.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TroupeViewModel(
    private val repository: TroupeRepository = TroupeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<Resource<List<TroupeProfile>>>(Resource.Loading)
    val uiState: StateFlow<Resource<List<TroupeProfile>>> = _uiState.asStateFlow()

    init {
        fetchAllTroupes()
    }

    fun fetchAllTroupes() {
        viewModelScope.launch {
            _uiState.value = Resource.Loading
            val result = repository.getAllTroupes()
            _uiState.value = result
        }
    }

    fun addSampleData() {
        // Sample data logic removed to allow user to manage their own records.
    }

    fun searchTroupes(query: String) {
        viewModelScope.launch {
            _uiState.value = Resource.Loading
            // For now, we fetch all and filter locally for a snappy search experience
            val all = repository.getAllTroupes()
            if (all is Resource.Success) {
                val filtered = all.data.filter { 
                    it.name.contains(query, ignoreCase = true) || 
                    it.artForm.contains(query, ignoreCase = true) 
                }
                _uiState.value = Resource.Success(filtered)
            } else {
                _uiState.value = all
            }
        }
    }

    fun fetchFilteredTroupes(district: String?, artForm: String?) {
        viewModelScope.launch {
            _uiState.value = Resource.Loading
            val result = repository.getTroupesFiltered(district, artForm)
            _uiState.value = result
        }
    }

    fun deleteTroupe(id: String) {
        viewModelScope.launch {
            repository.deleteTroupe(id)
            fetchAllTroupes()
        }
    }
}
