package com.example.fleettrack.ui.pengiriman

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.PengirimanApi
import com.example.fleettrack.data.remote.dto.CreatePengirimanRequestDto
import com.example.fleettrack.data.remote.dto.PengirimanDto
import com.example.fleettrack.data.remote.dto.UpdatePengirimanRequestDto
import com.example.fleettrack.data.repository.PengirimanRepository
import com.example.fleettrack.ui.common.FormatUtils
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PengirimanViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)
    private val pengirimanRepository = PengirimanRepository(
        pengirimanApi = RetrofitClient.createService(application, PengirimanApi::class.java)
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

    private val _pengirimanListState = MutableStateFlow<UiState<List<PengirimanDto>>>(UiState.Loading)
    val pengirimanListState: StateFlow<UiState<List<PengirimanDto>>> = _pengirimanListState.asStateFlow()

    private val _pengirimanDetailState = MutableStateFlow<UiState<PengirimanDto>>(UiState.Idle)
    val pengirimanDetailState: StateFlow<UiState<PengirimanDto>> = _pengirimanDetailState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<PengirimanDto>>(UiState.Idle)
    val submitState: StateFlow<UiState<PengirimanDto>> = _submitState.asStateFlow()

    private val _statusUpdateState = MutableStateFlow<UiState<PengirimanDto>>(UiState.Idle)
    val statusUpdateState: StateFlow<UiState<PengirimanDto>> = _statusUpdateState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deleteState: StateFlow<UiState<String>> = _deleteState.asStateFlow()

    private var searchDebounceJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadPengirimanList()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatus.value = status
        searchDebounceJob?.cancel()
        loadPengirimanList()
    }

    fun loadPengirimanList() {
        viewModelScope.launch {
            _pengirimanListState.value = UiState.Loading
            val result = pengirimanRepository.getAllPengiriman(
                search = _searchQuery.value,
                status = _selectedStatus.value
            )
            _pengirimanListState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat daftar order pengiriman") }
            )
        }
    }

    fun loadPengirimanDetail(id: Int) {
        viewModelScope.launch {
            _pengirimanDetailState.value = UiState.Loading
            val result = pengirimanRepository.getPengirimanById(id)
            _pengirimanDetailState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat detail order pengiriman") }
            )
        }
    }

    fun savePengiriman(
        pengirimanId: Int?,
        nomorResi: String,
        namaPengirim: String,
        kotaAsal: String,
        alamatTujuan: String,
        jenisMuatan: String,
        beratKgText: String,
        tanggalOrder: String,
        statusPengiriman: String
    ) {
        val cleanResi = nomorResi.trim().uppercase()
        val cleanPengirim = namaPengirim.trim()
        val cleanKotaAsal = kotaAsal.trim()
        val cleanAlamatTujuan = alamatTujuan.trim()
        val cleanJenisMuatan = jenisMuatan.trim()
        val parsedBerat = beratKgText.trim().replace(',', '.').toDoubleOrNull()
        val cleanTanggal = tanggalOrder.trim().ifEmpty { FormatUtils.todayIsoDate() }

        if (pengirimanId != null && cleanResi.isEmpty()) {
            _submitState.value = UiState.Error("Nomor resi tidak boleh kosong saat mengubah order")
            return
        }
        if (cleanPengirim.isEmpty()) {
            _submitState.value = UiState.Error("Nama pengirim wajib diisi")
            return
        }
        if (cleanKotaAsal.isEmpty()) {
            _submitState.value = UiState.Error("Kota asal wajib diisi")
            return
        }
        if (cleanAlamatTujuan.isEmpty()) {
            _submitState.value = UiState.Error("Alamat tujuan wajib diisi")
            return
        }
        if (cleanJenisMuatan.isEmpty()) {
            _submitState.value = UiState.Error("Jenis muatan wajib diisi")
            return
        }
        if (parsedBerat == null || parsedBerat <= 0.0) {
            _submitState.value = UiState.Error("Berat muatan (kg) harus berupa angka positif")
            return
        }
        if (!ISO_DATE_REGEX.matches(cleanTanggal)) {
            _submitState.value = UiState.Error("Format tanggal order harus YYYY-MM-DD")
            return
        }
        if (pengirimanId != null && statusPengiriman !in VALID_STATUS_PENGIRIMAN) {
            _submitState.value = UiState.Error("Status pengiriman tidak valid")
            return
        }

        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val result = if (pengirimanId == null) {
                pengirimanRepository.createPengiriman(
                    CreatePengirimanRequestDto(
                        nomorResi = cleanResi.takeIf { it.isNotEmpty() },
                        namaPengirim = cleanPengirim,
                        kotaAsal = cleanKotaAsal,
                        alamatTujuan = cleanAlamatTujuan,
                        jenisMuatan = cleanJenisMuatan,
                        beratKg = parsedBerat,
                        tanggalOrder = cleanTanggal
                    )
                )
            } else {
                pengirimanRepository.updatePengiriman(
                    id = pengirimanId,
                    request = UpdatePengirimanRequestDto(
                        nomorResi = cleanResi,
                        namaPengirim = cleanPengirim,
                        kotaAsal = cleanKotaAsal,
                        alamatTujuan = cleanAlamatTujuan,
                        jenisMuatan = cleanJenisMuatan,
                        beratKg = parsedBerat,
                        statusPengiriman = statusPengiriman,
                        tanggalOrder = cleanTanggal
                    )
                )
            }
            _submitState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menyimpan order pengiriman") }
            )
        }
    }

    fun updateStatusPengirimanByDriver(id: Int, nextStatus: String) {
        viewModelScope.launch {
            _statusUpdateState.value = UiState.Loading
            val result = pengirimanRepository.updateStatusPengiriman(id, nextStatus)
            result.fold(
                onSuccess = { updated ->
                    _pengirimanDetailState.value = UiState.Success(updated)
                    _statusUpdateState.value = UiState.Success(updated)
                },
                onFailure = { err ->
                    _statusUpdateState.value = UiState.Error(
                        err.message ?: "Gagal memperbarui status pengiriman"
                    )
                }
            )
        }
    }

    fun deletePengiriman(id: Int) {
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            val result = pengirimanRepository.deletePengiriman(id)
            _deleteState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menghapus order pengiriman") }
            )
        }
    }

    fun resetSubmitState() {
        _submitState.value = UiState.Idle
    }

    fun resetStatusUpdateState() {
        _statusUpdateState.value = UiState.Idle
    }

    fun resetDeleteState() {
        _deleteState.value = UiState.Idle
    }

    companion object {
        val VALID_STATUS_PENGIRIMAN = listOf("menunggu", "dalam_perjalanan", "terkirim", "dibatalkan")
        private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
