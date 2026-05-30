package com.example.ui.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Doctor
import com.example.data.repository.MediConnectRepository
import com.example.data.repository.MediConnectRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DiscoveryUiState {
    object Loading : DiscoveryUiState
    data class Success(val doctors: List<Doctor>) : DiscoveryUiState
    data class Error(val message: String) : DiscoveryUiState
}

class DoctorDiscoveryViewModel(
    private val repository: MediConnectRepository = MediConnectRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<DiscoveryUiState>(DiscoveryUiState.Loading)
    val uiState: StateFlow<DiscoveryUiState> = _uiState.asStateFlow()

    private val _searchQuerySpecialty = MutableStateFlow("")
    val searchQuerySpecialty: StateFlow<String> = _searchQuerySpecialty.asStateFlow()

    private val _searchQueryLocation = MutableStateFlow("")
    val searchQueryLocation: StateFlow<String> = _searchQueryLocation.asStateFlow()

    private val _selectedRatingFilter = MutableStateFlow(0.0) // 0.0 means any
    val selectedRatingFilter: StateFlow<Double> = _selectedRatingFilter.asStateFlow()

    init {
        loadDoctors()
    }

    fun loadDoctors() {
        _uiState.value = DiscoveryUiState.Loading
        viewModelScope.launch {
            try {
                val results = repository.getDoctors()
                applyFilters(results)
            } catch (e: Exception) {
                _uiState.value = DiscoveryUiState.Error(e.message ?: "Could not retrieve doctor accounts.")
            }
        }
    }

    fun onSearchChanged(specialty: String, location: String) {
        _searchQuerySpecialty.value = specialty
        _searchQueryLocation.value = location
        searchWithFilters()
    }

    fun onRatingFilterChanged(minRating: Double) {
        _selectedRatingFilter.value = minRating
        searchWithFilters()
    }

    private fun searchWithFilters() {
        _uiState.value = DiscoveryUiState.Loading
        viewModelScope.launch {
            try {
                val results = repository.searchDoctors(
                    _searchQuerySpecialty.value,
                    _searchQueryLocation.value
                )
                applyFilters(results)
            } catch (e: Exception) {
                _uiState.value = DiscoveryUiState.Error(e.message ?: "Search failed.")
            }
        }
    }

    private fun applyFilters(doctors: List<Doctor>) {
        val minRating = _selectedRatingFilter.value
        val filtered = if (minRating > 0.0) {
            doctors.filter { it.rating >= minRating }
        } else {
            doctors
        }
        _uiState.value = DiscoveryUiState.Success(filtered)
    }
}
