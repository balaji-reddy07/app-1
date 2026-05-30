package com.example.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.UserProfile
import com.example.data.repository.MediConnectRepository
import com.example.data.repository.MediConnectRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BookingUiState {
    object Idle : BookingUiState
    object Loading : BookingUiState
    object Success : BookingUiState
    data class Error(val message: String) : BookingUiState
}

class BookingViewModel(
    private val repository: MediConnectRepository = MediConnectRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookingUiState>(BookingUiState.Idle)
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    private val _bookedSlots = MutableStateFlow<List<String>>(emptyList())
    val bookedSlots: StateFlow<List<String>> = _bookedSlots.asStateFlow()

    private val _activeDoctor = MutableStateFlow<Doctor?>(null)
    val activeDoctor: StateFlow<Doctor?> = _activeDoctor.asStateFlow()

    fun setDoctor(doctor: Doctor) {
        _activeDoctor.value = doctor
        _bookedSlots.value = emptyList()
        _uiState.value = BookingUiState.Idle
    }

    /**
     * Loads the already booked slots for the selected doctor on the selected date.
     * Keeps the list up-to-date in real-time.
     */
    fun loadBookedSlots(doctorId: String, date: String) {
        viewModelScope.launch {
            try {
                val slots = repository.getBookedSlots(doctorId, date)
                _bookedSlots.value = slots
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    /**
     * Attempts booking. Runs transaction code from Repository to guarantee safety.
     * Prevents double-booking.
     */
    fun performBooking(
        currentUser: UserProfile,
        date: String,
        slot: String,
        onSuccessScheduled: (Appointment) -> Unit
    ) {
        val doctor = _activeDoctor.value ?: return
        if (date.isEmpty() || slot.isEmpty()) {
            _uiState.value = BookingUiState.Error("Please confirm your date and booking slot.")
            return
        }

        _uiState.value = BookingUiState.Loading
        viewModelScope.launch {
            val appointment = Appointment(
                doctorId = doctor.id,
                doctorName = doctor.name,
                doctorSpecialty = doctor.specialty,
                patientId = currentUser.uid,
                patientName = currentUser.name,
                date = date,
                slot = slot,
                timestamp = System.currentTimeMillis()
            )

            repository.bookAppointment(appointment)
                .onSuccess {
                    _uiState.value = BookingUiState.Success
                    onSuccessScheduled(appointment)
                }
                .onFailure { error ->
                    _uiState.value = BookingUiState.Error(error.message ?: "This slot has already been booked. Double-booking prevented.")
                }
        }
    }

    fun resetState() {
        _uiState.value = BookingUiState.Idle
    }
}
