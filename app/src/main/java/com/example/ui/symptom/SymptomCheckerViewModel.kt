package com.example.ui.symptom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiSymptomService
import com.example.data.api.SymptomAnalysisResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SymptomUiState {
    object Idle : SymptomUiState
    object Loading : SymptomUiState
    data class Success(val result: SymptomAnalysisResponse) : SymptomUiState
    data class Error(val message: String) : SymptomUiState
}

class SymptomCheckerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<SymptomUiState>(SymptomUiState.Idle)
    val uiState: StateFlow<SymptomUiState> = _uiState.asStateFlow()

    private val _lastInputSymptoms = MutableStateFlow("")
    val lastInputSymptoms: StateFlow<String> = _lastInputSymptoms.asStateFlow()

    fun analyzeSymptoms(symptoms: String) {
        if (symptoms.trim().isEmpty()) {
            _uiState.value = SymptomUiState.Error("Please describe your symptoms clearly first.")
            return
        }

        _lastInputSymptoms.value = symptoms
        _uiState.value = SymptomUiState.Loading

        viewModelScope.launch {
            try {
                val analysis = GeminiSymptomService.analyzeSymptoms(symptoms)
                _uiState.value = SymptomUiState.Success(analysis)
            } catch (e: Exception) {
                _uiState.value = SymptomUiState.Error(e.message ?: "Diagnosis analysis failed.")
            }
        }
    }

    fun clearResult() {
        _uiState.value = SymptomUiState.Idle
    }
}
