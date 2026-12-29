package com.example.fleettrack.ui.servis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.KendaraanApi
import com.example.fleettrack.data.remote.api.ServisApi
import com.example.fleettrack.data.remote.dto.CreateServisRequestDto
import com.example.fleettrack.data.remote.dto.KendaraanDto
import com.example.fleettrack.data.remote.dto.ServisDto
import com.example.fleettrack.data.remote.dto.UpdateServisRequestDto
import com.example.fleettrack.data.repository.KendaraanRepository
import com.example.fleettrack.data.repository.ServisRepository
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ServisViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)
    private val servisRepository = ServisRepository(
        servisApi = RetrofitClient.createService(application, ServisApi::class.java)
    )
    private val kendaraanRepository = KendaraanRepository(
        kendaraanApi = RetrofitClient.createService(application, KendaraanApi::class.java)
    )

    val sessionState: StateFlow<UserSession> = tokenManager.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSession()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _servisListState = MutableStateFlow<UiState<List<ServisDto>>>(UiState.Loading)
    val servisListState: StateFlow<UiState<List<ServisDto>>> = _servisListState.asStateFlow()

    private val _servisDetailState = MutableStateFlow<UiState<ServisDto>>(UiState.Idle)
    val servisDetailState: StateFlow<UiState<ServisDto>> = _servisDetailState.asStateFlow()

    private val _armadaOptionsState = MutableStateFlow<UiState<List<KendaraanDto>>>(UiState.Idle)
    val armadaOptionsState: StateFlow<UiState<List<KendaraanDto>>> = _armadaOptionsState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<ServisDto>>(UiState.Idle)
    val submitState: StateFlow<UiState<ServisDto>> = _submitState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    private var searchDebounceJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadServisList()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatus.value = status
        searchDebounceJob?.cancel()
        loadServisList()
    }

    fun loadServisList() {
        viewModelScope.launch {
            _servisListState.value = UiState.Loading
            val result = servisRepository.getAllServis(
                search = _searchQuery.value,
                status = _selectedStatus.value
            )
            _servisListState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat daftar jadwal servis") }
            )
        }
    }

    fun loadServisDetail(id: Int) {
        viewModelScope.launch {
            _servisDetailState.value = UiState.Loading
            val result = servisRepository.getServisById(id)
            _servisDetailState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat detail jadwal servis") }
            )
        }
    }

    fun loadArmadaOptions() {
        viewModelScope.launch {
            _armadaOptionsState.value = UiState.Loading
            val result = kendaraanRepository.getAllKendaraan()
            _armadaOptionsState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat daftar armada kendaraan") }
            )
        }
    }

    fun saveServis(
        servisId: Int?,
        kendaraanId: Int?,
        jenisServis: String,
        namaBengkel: String,
        tanggalServis: String,
        estimasiBiayaText: String,
        statusServis: String,
        catatan: String
    ) {
        val cleanJenis = jenisServis.trim()
        val cleanBengkel = namaBengkel.trim()
        val cleanTanggal = tanggalServis.trim()
        val parsedEstimasi = estimasiBiayaText.trim().replace(',', '.').toDoubleOrNull()
        val cleanCatatan = catatan.trim().takeIf { it.isNotEmpty() }

        if (kendaraanId == null) {
            _submitState.value = UiState.Error("Armada kendaraan wajib dipilih")
            return
        }
        if (cleanJenis.isEmpty()) {
            _submitState.value = UiState.Error("Jenis servis wajib diisi")
            return
        }
        if (cleanBengkel.isEmpty()) {
            _submitState.value = UiState.Error("Nama bengkel wajib diisi")
            return
        }
        if (!ISO_DATE_REGEX.matches(cleanTanggal)) {
            _submitState.value = UiState.Error("Format tanggal servis harus YYYY-MM-DD")
            return
        }
        if (parsedEstimasi == null || parsedEstimasi < 0.0) {
            _submitState.value = UiState.Error("Estimasi biaya harus berupa angka >= 0")
            return
        }

        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val result = if (servisId == null) {
                servisRepository.createServis(
                    CreateServisRequestDto(
                        kendaraanId = kendaraanId,
                        jenisServis = cleanJenis,
                        namaBengkel = cleanBengkel,
                        tanggalServis = cleanTanggal,
                        estimasiBiaya = parsedEstimasi,
                        catatan = cleanCatatan
                    )
                )
            } else {
                servisRepository.updateServis(
                    id = servisId,
                    request = UpdateServisRequestDto(
                        kendaraanId = kendaraanId,
                        jenisServis = cleanJenis,
                        namaBengkel = cleanBengkel,
                        tanggalServis = cleanTanggal,
                        estimasiBiaya = parsedEstimasi,
                        statusServis = statusServis,
                        catatan = cleanCatatan
                    )
                )
            }
            _submitState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menyimpan jadwal servis") }
            )
        }
    }

    fun updateStatusServisQuick(id: Int, nextStatus: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = servisRepository.updateStatusServis(id, nextStatus)
            result.fold(
                onSuccess = {
                    _actionState.value = UiState.Success("Status servis berhasil diperbarui")
                    loadServisList()
                },
                onFailure = { err ->
                    _actionState.value = UiState.Error(
                        err.message ?: "Gagal memperbarui status servis"
                    )
                }
            )
        }
    }

    fun deleteServis(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = servisRepository.deleteServis(id)
            result.fold(
                onSuccess = { msg ->
                    _actionState.value = UiState.Success(msg)
                    loadServisList()
                },
                onFailure = { err ->
                    _actionState.value = UiState.Error(
                        err.message ?: "Gagal menghapus jadwal servis"
                    )
                }
            )
        }
    }

    fun resetSubmitState() {
        _submitState.value = UiState.Idle
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }

    companion object {
        private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

        /**
         * Opsi transisi status berurutan sesuai validasi backend (`dijadwalkan -> proses -> selesai`).
         */
        fun allowedStatusOptionsFrom(currentStatus: String?): List<String> {
            return when (currentStatus) {
                "dijadwalkan" -> listOf("dijadwalkan", "proses")
                "proses" -> listOf("proses", "selesai")
                "selesai" -> listOf("selesai")
                else -> listOf("dijadwalkan", "proses", "selesai")
            }
        }
    }
}
