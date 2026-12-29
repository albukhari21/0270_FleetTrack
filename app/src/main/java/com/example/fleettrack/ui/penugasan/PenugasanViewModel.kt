package com.example.fleettrack.ui.penugasan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.LocalFileManager
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.BiayaApi
import com.example.fleettrack.data.remote.api.KendaraanApi
import com.example.fleettrack.data.remote.api.PengirimanApi
import com.example.fleettrack.data.remote.api.PenugasanApi
import com.example.fleettrack.data.remote.dto.CreatePenugasanRequestDto
import com.example.fleettrack.data.remote.dto.DriverOptionDto
import com.example.fleettrack.data.remote.dto.KendaraanDto
import com.example.fleettrack.data.remote.dto.PengirimanDto
import com.example.fleettrack.data.remote.dto.PenugasanDto
import com.example.fleettrack.data.remote.dto.UpdatePenugasanRequestDto
import com.example.fleettrack.data.repository.BiayaRepository
import com.example.fleettrack.data.repository.KendaraanRepository
import com.example.fleettrack.data.repository.PengirimanRepository
import com.example.fleettrack.data.repository.PenugasanRepository
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PenugasanFormOptions(
    val orders: List<PengirimanDto> = emptyList(),
    val armadaList: List<KendaraanDto> = emptyList(),
    val drivers: List<DriverOptionDto> = emptyList()
)

class PenugasanViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)
    private val penugasanRepository = PenugasanRepository(
        penugasanApi = RetrofitClient.createService(application, PenugasanApi::class.java)
    )
    private val kendaraanRepository = KendaraanRepository(
        kendaraanApi = RetrofitClient.createService(application, KendaraanApi::class.java)
    )
    private val pengirimanRepository = PengirimanRepository(
        pengirimanApi = RetrofitClient.createService(application, PengirimanApi::class.java)
    )
    private val biayaRepository = BiayaRepository(
        biayaApi = RetrofitClient.createService(application, BiayaApi::class.java)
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

    private val _penugasanListState = MutableStateFlow<UiState<List<PenugasanDto>>>(UiState.Loading)
    val penugasanListState: StateFlow<UiState<List<PenugasanDto>>> = _penugasanListState.asStateFlow()

    private val _penugasanDetailState = MutableStateFlow<UiState<PenugasanDto>>(UiState.Idle)
    val penugasanDetailState: StateFlow<UiState<PenugasanDto>> = _penugasanDetailState.asStateFlow()

    private val _formOptionsState = MutableStateFlow<UiState<PenugasanFormOptions>>(UiState.Idle)
    val formOptionsState: StateFlow<UiState<PenugasanFormOptions>> = _formOptionsState.asStateFlow()

    private val _submitState = MutableStateFlow<UiState<PenugasanDto>>(UiState.Idle)
    val submitState: StateFlow<UiState<PenugasanDto>> = _submitState.asStateFlow()

    private val _statusUpdateState = MutableStateFlow<UiState<PenugasanDto>>(UiState.Idle)
    val statusUpdateState: StateFlow<UiState<PenugasanDto>> = _statusUpdateState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deleteState: StateFlow<UiState<String>> = _deleteState.asStateFlow()

    private val _exportRekapState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val exportRekapState: StateFlow<UiState<String>> = _exportRekapState.asStateFlow()

    private var searchDebounceJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadPenugasanList()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatus.value = status
        searchDebounceJob?.cancel()
        loadPenugasanList()
    }

    fun loadPenugasanList() {
        viewModelScope.launch {
            _penugasanListState.value = UiState.Loading
            val result = penugasanRepository.getAllPenugasan(
                search = _searchQuery.value,
                status = _selectedStatus.value
            )
            _penugasanListState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat daftar penugasan") }
            )
        }
    }

    fun loadPenugasanDetail(id: Int) {
        viewModelScope.launch {
            _penugasanDetailState.value = UiState.Loading
            val result = penugasanRepository.getPenugasanById(id)
            _penugasanDetailState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat detail penugasan") }
            )
        }
    }

    /**
     * Memuat opsi dropdown Form Penugasan secara paralel:
     * - Order pengiriman (filter selain terkirim/dibatalkan saat buat baru)
     * - Armada kendaraan (hanya status `tersedia` saat buat baru; semua saat edit agar unit lama tampil)
     * - Daftar akun ber-role `driver` dari `GET /api/auth/drivers`
     */
    fun loadFormOptions(isEditMode: Boolean) {
        viewModelScope.launch {
            _formOptionsState.value = UiState.Loading
            val ordersDeferred = async { pengirimanRepository.getAllPengiriman() }
            val armadaDeferred = async {
                kendaraanRepository.getAllKendaraan(
                    status = if (isEditMode) null else "tersedia"
                )
            }
            val driversDeferred = async { penugasanRepository.getDrivers() }

            val ordersRes = ordersDeferred.await()
            val armadaRes = armadaDeferred.await()
            val driversRes = driversDeferred.await()

            val firstError = ordersRes.exceptionOrNull()
                ?: armadaRes.exceptionOrNull()
                ?: driversRes.exceptionOrNull()

            if (firstError != null) {
                _formOptionsState.value = UiState.Error(
                    firstError.message ?: "Gagal memuat opsi pilihan penugasan"
                )
            } else {
                val allOrders = ordersRes.getOrDefault(emptyList())
                val filteredOrders = if (isEditMode) {
                    allOrders
                } else {
                    allOrders.filter { it.statusPengiriman != "terkirim" && it.statusPengiriman != "dibatalkan" }
                }
                _formOptionsState.value = UiState.Success(
                    PenugasanFormOptions(
                        orders = filteredOrders,
                        armadaList = armadaRes.getOrDefault(emptyList()),
                        drivers = driversRes.getOrDefault(emptyList())
                    )
                )
            }
        }
    }

    fun savePenugasan(
        penugasanId: Int?,
        originalStatus: String?,
        pengirimanId: Int?,
        kendaraanId: Int?,
        driverId: Int?,
        uangJalanAwalText: String,
        tanggalBerangkat: String,
        statusTugas: String
    ) {
        val parsedUangJalan = uangJalanAwalText.trim().replace(',', '.').toDoubleOrNull()
        val cleanTanggal = tanggalBerangkat.trim()

        if (pengirimanId == null) {
            _submitState.value = UiState.Error("Order pengiriman wajib dipilih")
            return
        }
        if (kendaraanId == null) {
            _submitState.value = UiState.Error("Armada kendaraan wajib dipilih")
            return
        }
        if (driverId == null) {
            _submitState.value = UiState.Error("Driver wajib dipilih")
            return
        }
        if (parsedUangJalan == null || parsedUangJalan < 0.0) {
            _submitState.value = UiState.Error("Uang jalan awal harus berupa angka >= 0")
            return
        }
        if (!ISO_DATE_REGEX.matches(cleanTanggal)) {
            _submitState.value = UiState.Error("Format tanggal berangkat harus YYYY-MM-DD")
            return
        }

        // Backend menyimpan kolom DATETIME; tambahkan jam standar agar konsisten lintas zona waktu
        val isoTimestamp = "${cleanTanggal}T08:00:00"

        viewModelScope.launch {
            _submitState.value = UiState.Loading
            val result = if (penugasanId == null) {
                penugasanRepository.createPenugasan(
                    CreatePenugasanRequestDto(
                        pengirimanId = pengirimanId,
                        kendaraanId = kendaraanId,
                        driverId = driverId,
                        uangJalanAwal = parsedUangJalan,
                        tanggalBerangkat = isoTimestamp
                    )
                )
            } else {
                val canEditTarget = originalStatus == null || originalStatus == "dijadwalkan"
                penugasanRepository.updatePenugasan(
                    id = penugasanId,
                    request = UpdatePenugasanRequestDto(
                        pengirimanId = if (canEditTarget) pengirimanId else null,
                        kendaraanId = if (canEditTarget) kendaraanId else null,
                        driverId = if (canEditTarget) driverId else null,
                        uangJalanAwal = parsedUangJalan,
                        tanggalBerangkat = isoTimestamp,
                        statusTugas = statusTugas.takeIf { it in VALID_STATUS_TUGAS }
                    )
                )
            }
            _submitState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menyimpan penugasan") }
            )
        }
    }

    fun updateStatusTugasByDriver(id: Int, nextStatus: String) {
        viewModelScope.launch {
            _statusUpdateState.value = UiState.Loading
            val result = penugasanRepository.updateStatusTugas(id, nextStatus)
            result.fold(
                onSuccess = { updated ->
                    _penugasanDetailState.value = UiState.Success(updated)
                    _statusUpdateState.value = UiState.Success(updated)
                },
                onFailure = { err ->
                    _statusUpdateState.value = UiState.Error(
                        err.message ?: "Gagal memperbarui status tugas"
                    )
                }
            )
        }
    }

    fun deletePenugasan(id: Int) {
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            val result = penugasanRepository.deletePenugasan(id)
            _deleteState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal menghapus penugasan") }
            )
        }
    }

    fun exportRekapToLocal(penugasan: PenugasanDto, format: String) {
        viewModelScope.launch {
            _exportRekapState.value = UiState.Loading
            val biayaResult = biayaRepository.getAllBiaya(penugasanId = penugasan.id)
            val listBiaya = biayaResult.getOrElse { err ->
                _exportRekapState.value = UiState.Error(
                    err.message ?: "Gagal mengambil data biaya untuk ekspor rekap"
                )
                return@launch
            }.items

            try {
                val exportedFile = LocalFileManager.exportRekapManifes(
                    context = getApplication(),
                    penugasan = penugasan,
                    listBiaya = listBiaya,
                    format = format
                )
                _exportRekapState.value = UiState.Success("Rekap disimpan: ${exportedFile.name}")
            } catch (e: Exception) {
                _exportRekapState.value = UiState.Error(
                    "Gagal menyimpan file lokal: ${e.localizedMessage ?: "Kesalahan penyimpanan"}"
                )
            }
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

    fun resetExportRekapState() {
        _exportRekapState.value = UiState.Idle
    }

    companion object {
        val VALID_STATUS_TUGAS = listOf("dijadwalkan", "aktif", "selesai")
        private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    }
}
