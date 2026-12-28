package com.example.fleettrack.ui.armada

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.KendaraanApi
import com.example.fleettrack.data.remote.dto.KendaraanDto
import com.example.fleettrack.data.remote.dto.KendaraanRequestDto
import com.example.fleettrack.data.repository.KendaraanRepository
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ArmadaViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)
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

    private val _armadaListState = MutableStateFlow<UiState<List<KendaraanDto>>>(UiState.Loading)
    val armadaListState: StateFlow<UiState<List<KendaraanDto>>> = _armadaListState.asStateFlow()

    private val _armadaDetailState = MutableStateFlow<UiState<KendaraanDto>>(UiState.Idle)
    val armadaDetailState: StateFlow<UiState<KendaraanDto>> = _armadaDetailState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<KendaraanDto>>(UiState.Idle)
    val submitState: StateFlow<UiState<KendaraanDto>> = _submitState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deleteState: StateFlow<UiState<String>> = _deleteState.asStateFlow()

    private var searchDebounceJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadArmadaList()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatus.value = status
        searchDebounceJob?.cancel()
        loadArmadaList()
    }

    fun loadArmadaList() {
        viewModelScope.launch {
            _armadaListState.value = UiState.Loading
            val result = kendaraanRepository.getAllKendaraan(
                search = _searchQuery.value,
                status = _selectedStatus.value
            )
            _armadaListState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat daftar armada") }
            )
        }
    }

    fun loadArmadaDetail(id: Int) {
        viewModelScope.launch {
            _armadaDetailState.value = UiState.Loading
            val result = kendaraanRepository.getKendaraanById(id)
            _armadaDetailState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat detail armada") }
            )
        }
    }

    fun saveArmada(
        armadaId: Int?,
        platNomor: String,
        merkModel: String,
        kapasitasKgText: String,
        tahunPembuatanText: String,
        odometerKmText: String,
        statusArmada: String
    ) {
        val cleanPlat = platNomor.trim().uppercase()
        val cleanMerk = merkModel.trim()
        val parsedKapasitas = kapasitasKgText.trim().toIntOrNull()
        val parsedTahun = tahunPembuatanText.trim().toIntOrNull()
        val parsedOdometer = if (odometerKmText.trim().isEmpty()) 0 else odometerKmText.trim().toIntOrNull()

        if (cleanPlat.isEmpty()) {
            _submitState.value = UiState.Error("Plat nomor wajib diisi")
            return
        }
        if (cleanMerk.isEmpty()) {
            _submitState.value = UiState.Error("Merk/model kendaraan wajib diisi")
            return
        }
        if (parsedKapasitas == null || parsedKapasitas <= 0) {
            _submitState.value = UiState.Error("Kapasitas (kg) harus berupa bilangan bulat positif")
            return
        }
        if (parsedTahun == null || parsedTahun !in 1970..2100) {
            _submitState.value = UiState.Error("Tahun pembuatan harus antara 1970 hingga 2100")
            return
        }
        if (parsedOdometer == null || parsedOdometer < 0) {
            _submitState.value = UiState.Error("Odometer (km) harus berupa bilangan bulat >= 0")
            return
        }
        if (statusArmada !in VALID_STATUS_ARMADA) {
            _submitState.value = UiState.Error("Status armada tidak valid")
            return
        }

        val request = KendaraanRequestDto(
            platNomor = cleanPlat,
            merkModel = cleanMerk,
            kapasitasKg = parsedKapasitas,
            tahunPembuatan = parsedTahun,
            statusArmada = statusArmada,
            odometerKm = parsedOdometer
        )

        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val result = if (armadaId == null) {
                kendaraanRepository.createKendaraan(request)
            } else {
                kendaraanRepository.updateKendaraan(armadaId, request)
            }
            _submitState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menyimpan data armada") }
            )
        }
    }

    fun deleteArmada(id: Int) {
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            val result = kendaraanRepository.deleteKendaraan(id)
            _deleteState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menghapus armada") }
            )
        }
    }

    fun resetSubmitState() {
        _submitState.value = UiState.Idle
    }

    fun resetDeleteState() {
        _deleteState.value = UiState.Idle
    }

    companion object {
        val VALID_STATUS_ARMADA = listOf("tersedia", "beroperasi", "servis")
    }
}
