package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.MediConnectRepository
import com.example.data.repository.MediConnectRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val profile: UserProfile) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val repository: MediConnectRepository = MediConnectRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    init {
        checkCurrentSession()
    }

    private fun checkCurrentSession() {
        viewModelScope.launch {
            val user = repository.getCurrentUser()
            _currentUser.value = user
            if (user != null) {
                _uiState.value = AuthUiState.Success(user)
            }
        }
    }

    fun login(email: String, pin: String) {
        if (email.isEmpty() || pin.isEmpty()) {
            _uiState.value = AuthUiState.Error("Please enter email and security PIN.")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signIn(email, pin)
                .onSuccess { profile ->
                    _currentUser.value = profile
                    _uiState.value = AuthUiState.Success(profile)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Authentication failed.")
                }
        }
    }

    fun register(name: String, email: String, phone: String, role: UserRole, pin: String) {
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pin.isEmpty()) {
            _uiState.value = AuthUiState.Error("All fields are mandatory.")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            repository.signUp(name, email, phone, role, pin)
                .onSuccess { profile ->
                    _currentUser.value = profile
                    _uiState.value = AuthUiState.Success(profile)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Registration failed.")
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _currentUser.value = null
            _uiState.value = AuthUiState.Idle
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = AuthUiState.Idle
        }
    }
}
