package com.example.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.MedicalRecord
import com.example.data.repository.MediConnectRepository
import com.example.data.repository.MediConnectRepositoryImpl
import com.example.utils.SecurityUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HistoryUiState {
    object Loading : HistoryUiState
    data class Success(val records: List<MedicalRecord>) : HistoryUiState
    data class Error(val message: String) : HistoryUiState
}

class MedicalHistoryViewModel(
    private val repository: MediConnectRepository = MediConnectRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    // Control decryption visibility state at UI level
    private val _isDecrypted = MutableStateFlow(false)
    val isDecrypted: StateFlow<Boolean> = _isDecrypted.asStateFlow()

    fun loadRecords(patientId: String) {
        _uiState.value = HistoryUiState.Loading
        viewModelScope.launch {
            try {
                val list = repository.getMedicalRecords(patientId)
                _uiState.value = HistoryUiState.Success(list)
            } catch (e: Exception) {
                _uiState.value = HistoryUiState.Error(e.message ?: "Failed to retrieve medical records.")
            }
        }
    }

    fun toggleDecryption() {
        _isDecrypted.value = !_isDecrypted.value
    }

    fun addRecord(
        patientId: String,
        title: String,
        recordType: String,
        doctor: String,
        date: String,
        notes: String
    ) {
        viewModelScope.launch {
            // HIPAA Requirement: Automatically encrypt sensitive notes using AES-256 GCM KeyStore before storage
            val encryptedNotes = SecurityUtils.encrypt(notes)
            val record = MedicalRecord(
                patientId = patientId,
                title = title,
                recordType = recordType,
                doctorName = doctor,
                date = date,
                notes = encryptedNotes,
                fileName = "${title.lowercase().replace(" ", "_")}_doc.pdf"
            )

            val result = repository.addMedicalRecord(record)
            if (result.isSuccess) {
                loadRecords(patientId)
            }
        }
    }

    /**
     * Helper to read decrypted data safely
     */
    fun decryptNotes(encryptedNotes: String): String {
        return SecurityUtils.decrypt(encryptedNotes)
    }
}
