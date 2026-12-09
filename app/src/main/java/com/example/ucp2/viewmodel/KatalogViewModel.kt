package com.example.ucp2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.KatalogRepository
import com.example.ucp2.data.repository.UnauthorizedException
import com.example.ucp2.model.Katalog
import com.example.ucp2.model.KatalogRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KatalogViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = KatalogRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    private val _allItems = MutableStateFlow<List<Katalog>>(emptyList())

    private val _katalogListState = MutableStateFlow<UiState<List<Katalog>>>(UiState.Loading)
    val katalogListState: StateFlow<UiState<List<Katalog>>> = _katalogListState.asStateFlow()

    private val _detailState = MutableStateFlow<UiState<Katalog>>(UiState.Idle)
    val detailState: StateFlow<UiState<Katalog>> = _detailState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    fun loadKatalog(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _katalogListState.value = UiState.Loading
            val result = repository.getAllKatalog(query)
            result.fold(
                onSuccess = { items ->
                    _allItems.value = items
                    applySearchFilter(query, items)
                },
                onFailure = { error ->
                    handleAuthExpiration(error)
                    _katalogListState.value = UiState.Error(error.message ?: "Gagal memuat data")
                }
            )
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        if (_allItems.value.isNotEmpty()) {
            applySearchFilter(newQuery, _allItems.value)
        }
        loadKatalog(newQuery)
    }

    private fun applySearchFilter(query: String, source: List<Katalog>) {
        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            source
        } else {
            source.filter { item ->
                item.namaHewan.contains(trimmed, ignoreCase = true) ||
                    item.jenisHewan.contains(trimmed, ignoreCase = true) ||
                    item.status.contains(trimmed, ignoreCase = true)
            }
        }
        _katalogListState.value = UiState.Success(filtered)
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            val result = repository.getKatalogById(id)
            _detailState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = {
                    handleAuthExpiration(it)
                    UiState.Error(it.message ?: "Gagal memuat detail")
                }
            )
        }
    }

    fun createKatalog(
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val request = validateAndBuildRequest(
            namaHewan, jenisHewan, tanggalLahir, hargaText, status
        ) ?: return

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.createKatalog(request)
            _actionState.value = result.fold(
                onSuccess = {
                    loadKatalog()
                    UiState.Success(it)
                },
                onFailure = {
                    handleAuthExpiration(it)
                    UiState.Error(it.message ?: "Gagal menambah data")
                }
            )
        }
    }

    fun updateKatalog(
        id: Int,
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val request = validateAndBuildRequest(
            namaHewan, jenisHewan, tanggalLahir, hargaText, status
        ) ?: return

        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.updateKatalog(id, request)
            _actionState.value = result.fold(
                onSuccess = {
                    loadKatalog()
                    UiState.Success(it)
                },
                onFailure = {
                    handleAuthExpiration(it)
                    UiState.Error(it.message ?: "Gagal memperbarui data")
                }
            )
        }
    }

    fun deleteKatalog(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.deleteKatalog(id)
            _actionState.value = result.fold(
                onSuccess = {
                    loadKatalog()
                    UiState.Success(it)
                },
                onFailure = {
                    handleAuthExpiration(it)
                    UiState.Error(it.message ?: "Gagal menghapus data")
                }
            )
        }
    }

    private fun validateAndBuildRequest(
        namaHewan: String,
        jenisHewan: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): KatalogRequest? {
        if (namaHewan.isBlank() || jenisHewan.isBlank() || tanggalLahir.isBlank()) {
            _actionState.value = UiState.Error("Nama hewan, jenis hewan, dan tanggal lahir wajib diisi.")
            return null
        }

        // Hapus karakter titik dari input harga untuk mem-parsing angka aslinya
        val hargaClean = hargaText.replace(".", "")
        val harga = hargaClean.toDoubleOrNull()

        if (harga == null || harga < 0) {
            _actionState.value = UiState.Error("Harga hewan tidak valid.")
            return null
        }

        return KatalogRequest(
            namaHewan = namaHewan.trim(),
            jenisHewan = jenisHewan.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = harga,
            status = status.trim()
        )
    }

    private fun handleAuthExpiration(error: Throwable) {
        if (error is UnauthorizedException) {
            tokenManager.clearSession()
            _sessionExpired.value = true
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    fun acknowledgeSessionExpired() {
        _sessionExpired.value = false
    }
}
