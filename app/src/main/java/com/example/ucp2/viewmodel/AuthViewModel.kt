package com.example.ucp2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = AuthRepository(
        apiService = RetrofitClient.getApiService(application),
        tokenManager = tokenManager
    )

    private val _authState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val authState: StateFlow<UiState<String>> = _authState.asStateFlow()

    fun isUserLoggedIn(): Boolean = repository.isLoggedIn()

    fun getCurrentUserName(): String = repository.getUserName()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("Email dan password wajib diisi.")
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            val result = repository.login(email, password)
            _authState.value = result.fold(
                onSuccess = { UiState.Success("Login berhasil") },
                onFailure = { UiState.Error(it.message ?: "Login gagal") }
            )
        }
    }

    fun register(nama: String, email: String, password: String) {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("Semua field registrasi wajib diisi.")
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading
            val result = repository.register(nama, email, password)
            _authState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Registrasi gagal") }
            )
        }
    }

    fun resetState() {
        _authState.value = UiState.Idle
    }

    fun logout() {
        repository.logout()
        _authState.value = UiState.Idle
    }
}
