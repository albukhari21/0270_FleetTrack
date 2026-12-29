package com.example.fleettrack.ui.biaya

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.LocalFileManager
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.BiayaApi
import com.example.fleettrack.data.remote.api.PenugasanApi
import com.example.fleettrack.data.remote.dto.BiayaDto
import com.example.fleettrack.data.remote.dto.BiayaListResponseDto
import com.example.fleettrack.data.remote.dto.PenugasanDto
import com.example.fleettrack.data.remote.dto.UpdateBiayaDriverRequestDto
import com.example.fleettrack.data.repository.BiayaRepository
import com.example.fleettrack.data.repository.PenugasanRepository
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BiayaViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)
    private val biayaRepository = BiayaRepository(
        biayaApi = RetrofitClient.createService(application, BiayaApi::class.java)
    )
    private val penugasanRepository = PenugasanRepository(
        penugasanApi = RetrofitClient.createService(application, PenugasanApi::class.java)
    )

    val sessionState: StateFlow<UserSession> = tokenManager.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSession()
    )

    private val _penugasanFilterId = MutableStateFlow<Int?>(null)
    val penugasanFilterId: StateFlow<Int?> = _penugasanFilterId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatus = MutableStateFlow<String?>(null)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _selectedKategori = MutableStateFlow<String?>(null)
    val selectedKategori: StateFlow<String?> = _selectedKategori.asStateFlow()

    private val _biayaListState = MutableStateFlow<UiState<BiayaListResponseDto>>(UiState.Loading)
    val biayaListState: StateFlow<UiState<BiayaListResponseDto>> = _biayaListState.asStateFlow()

    private val _biayaDetailState = MutableStateFlow<UiState<BiayaDto>>(UiState.Idle)
    val biayaDetailState: StateFlow<UiState<BiayaDto>> = _biayaDetailState.asStateFlow()

    private val _penugasanOptionsState = MutableStateFlow<UiState<List<PenugasanDto>>>(UiState.Idle)
    val penugasanOptionsState: StateFlow<UiState<List<PenugasanDto>>> = _penugasanOptionsState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<BiayaDto>>(UiState.Idle)
    val submitState: StateFlow<UiState<BiayaDto>> = _submitState.asStateFlow()

    private val _verifyState = MutableStateFlow<UiState<BiayaDto>>(UiState.Idle)
    val verifyState: StateFlow<UiState<BiayaDto>> = _verifyState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deleteState: StateFlow<UiState<String>> = _deleteState.asStateFlow()

    private var searchDebounceJob: Job? = null

    fun setPenugasanFilter(penugasanId: Int?) {
        if (_penugasanFilterId.value != penugasanId) {
            _penugasanFilterId.value = penugasanId
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadBiayaList()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatus.value = status
        searchDebounceJob?.cancel()
        loadBiayaList()
    }

    fun onKategoriFilterChange(kategori: String?) {
        _selectedKategori.value = kategori
        searchDebounceJob?.cancel()
        loadBiayaList()
    }

    fun loadBiayaList() {
        viewModelScope.launch {
            _biayaListState.value = UiState.Loading
            val result = biayaRepository.getAllBiaya(
                search = _searchQuery.value,
                kategori = _selectedKategori.value,
                status = _selectedStatus.value,
                penugasanId = _penugasanFilterId.value
            )
            _biayaListState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat daftar biaya operasional") }
            )
        }
    }

    fun loadBiayaDetail(id: Int) {
        viewModelScope.launch {
            _biayaDetailState.value = UiState.Loading
            val result = biayaRepository.getBiayaById(id)
            _biayaDetailState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat detail biaya") }
            )
        }
    }

    fun loadDriverPenugasanOptions() {
        viewModelScope.launch {
            _penugasanOptionsState.value = UiState.Loading
            val result = penugasanRepository.getAllPenugasan()
            _penugasanOptionsState.value = result.fold(
                onSuccess = { list ->
                    // Prioritaskan penugasan aktif & dijadwalkan di atas daftar
                    val sorted = list.sortedBy {
                        when (it.statusTugas) {
                            "aktif" -> 0
                            "dijadwalkan" -> 1
                            else -> 2
                        }
                    }
                    UiState.Success(sorted)
                },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat penugasan Anda") }
            )
        }
    }

    fun createBiaya(
        penugasanId: Int?,
        kategoriBiaya: String,
        nominalText: String,
        lokasiTransaksi: String,
        keterangan: String,
        selectedImageUri: Uri?
    ) {
        val parsedNominal = nominalText.trim().replace(',', '.').toDoubleOrNull()
        val cleanLokasi = lokasiTransaksi.trim()

        if (penugasanId == null) {
            _submitState.value = UiState.Error("Penugasan armada wajib dipilih")
            return
        }
        if (kategoriBiaya !in VALID_KATEGORI_BIAYA) {
            _submitState.value = UiState.Error("Kategori biaya tidak valid")
            return
        }
        if (parsedNominal == null || parsedNominal <= 0.0) {
            _submitState.value = UiState.Error("Nominal biaya harus berupa angka positif")
            return
        }
        if (cleanLokasi.isEmpty()) {
            _submitState.value = UiState.Error("Lokasi transaksi wajib diisi")
            return
        }

        viewModelScope.launch {
            _submitState.value = UiState.Loading

            // REQ-FIL-1 & REQ-BYA-1: Kompres & simpan salinan foto struk ke filesDir/struk/ lalu unggah multipart
            val savedStrukFile = if (selectedImageUri != null) {
                try {
                    LocalFileManager.compressAndSaveStruk(getApplication(), selectedImageUri)
                } catch (e: Exception) {
                    _submitState.value = UiState.Error(
                        "Gagal memproses foto struk: ${e.localizedMessage ?: "File gambar tidak valid"}"
                    )
                    return@launch
                }
            } else {
                null
            }

            val result = biayaRepository.createBiayaMultipart(
                penugasanId = penugasanId,
                kategoriBiaya = kategoriBiaya,
                nominal = parsedNominal,
                lokasiTransaksi = cleanLokasi,
                keterangan = keterangan,
                strukFile = savedStrukFile
            )
            _submitState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal mencatat biaya operasional") }
            )
        }
    }

    fun updateBiayaPendingByDriver(
        id: Int,
        kategoriBiaya: String,
        nominalText: String,
        lokasiTransaksi: String,
        keterangan: String
    ) {
        val parsedNominal = nominalText.trim().replace(',', '.').toDoubleOrNull()
        val cleanLokasi = lokasiTransaksi.trim()

        if (kategoriBiaya !in VALID_KATEGORI_BIAYA) {
            _submitState.value = UiState.Error("Kategori biaya tidak valid")
            return
        }
        if (parsedNominal == null || parsedNominal <= 0.0) {
            _submitState.value = UiState.Error("Nominal biaya harus berupa angka positif")
            return
        }
        if (cleanLokasi.isEmpty()) {
            _submitState.value = UiState.Error("Lokasi transaksi wajib diisi")
            return
        }

        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val result = biayaRepository.updateBiayaByDriver(
                id = id,
                request = UpdateBiayaDriverRequestDto(
                    kategoriBiaya = kategoriBiaya,
                    nominal = parsedNominal,
                    lokasiTransaksi = cleanLokasi,
                    keterangan = keterangan.trim().takeIf { it.isNotEmpty() }
                )
            )
            _submitState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memperbarui log biaya") }
            )
        }
    }

    fun verifikasiBiaya(id: Int, statusVerifikasi: String) {
        viewModelScope.launch {
            _verifyState.value = UiState.Loading
            val result = biayaRepository.verifikasiBiayaByDispatcher(id, statusVerifikasi)
            result.fold(
                onSuccess = { updated ->
                    _biayaDetailState.value = UiState.Success(updated)
                    _verifyState.value = UiState.Success(updated)
                    // Muat ulang detail agar objek ringkasan uang jalan ikut tersinkron
                    loadBiayaDetail(id)
                },
                onFailure = { err ->
                    _verifyState.value = UiState.Error(
                        err.message ?: "Gagal memverifikasi biaya operasional"
                    )
                }
            )
        }
    }

    fun deleteBiaya(id: Int) {
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            val result = biayaRepository.deleteBiaya(id)
            _deleteState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menghapus log biaya") }
            )
        }
    }

    fun resetSubmitState() {
        _submitState.value = UiState.Idle
    }

    fun resetVerifyState() {
        _verifyState.value = UiState.Idle
    }

    fun resetDeleteState() {
        _deleteState.value = UiState.Idle
    }

    companion object {
        val VALID_KATEGORI_BIAYA = listOf("bbm", "tol", "parkir_retribusi", "lainnya")
    }
}
