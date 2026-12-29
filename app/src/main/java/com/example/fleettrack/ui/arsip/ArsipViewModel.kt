package com.example.fleettrack.ui.arsip

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.LocalFileItem
import com.example.fleettrack.data.local.LocalFileManager
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class OpenedRekapFile(
    val fileName: String,
    val content: String
)

class ArsipViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)

    val sessionState: StateFlow<UserSession> = tokenManager.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSession()
    )

    private val _rekapFilesState = MutableStateFlow<UiState<List<LocalFileItem>>>(UiState.Loading)
    val rekapFilesState: StateFlow<UiState<List<LocalFileItem>>> = _rekapFilesState.asStateFlow()

    private val _strukFilesState = MutableStateFlow<UiState<List<LocalFileItem>>>(UiState.Loading)
    val strukFilesState: StateFlow<UiState<List<LocalFileItem>>> = _strukFilesState.asStateFlow()

    private val _openedRekapState = MutableStateFlow<UiState<OpenedRekapFile>>(UiState.Idle)
    val openedRekapState: StateFlow<UiState<OpenedRekapFile>> = _openedRekapState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun loadAllLocalFiles() {
        viewModelScope.launch {
            _rekapFilesState.value = UiState.Loading
            _strukFilesState.value = UiState.Loading
            try {
                val (rekapList, strukList) = withContext(Dispatchers.IO) {
                    LocalFileManager.listRekapFiles(getApplication()) to
                        LocalFileManager.listStrukFiles(getApplication())
                }
                _rekapFilesState.value = UiState.Success(rekapList)
                _strukFilesState.value = UiState.Success(strukList)
            } catch (e: Exception) {
                val errMsg = "Gagal membaca penyimpanan lokal: ${e.localizedMessage ?: "Terjadi kesalahan"}"
                _rekapFilesState.value = UiState.Error(errMsg)
                _strukFilesState.value = UiState.Error(errMsg)
            }
        }
    }

    fun openRekapFile(file: File) {
        viewModelScope.launch {
            _openedRekapState.value = UiState.Loading
            try {
                val content = LocalFileManager.readTextFile(file)
                _openedRekapState.value = UiState.Success(
                    OpenedRekapFile(fileName = file.name, content = content)
                )
            } catch (e: Exception) {
                _openedRekapState.value = UiState.Error(
                    e.localizedMessage ?: "Gagal membuka isi file rekap"
                )
            }
        }
    }

    fun closeOpenedRekap() {
        _openedRekapState.value = UiState.Idle
    }

    fun deleteFile(file: File) {
        viewModelScope.launch {
            val deleted = LocalFileManager.deleteLocalFile(file)
            _feedbackMessage.value = if (deleted) {
                "File \"${file.name}\" berhasil dihapus dari perangkat"
            } else {
                "Gagal menghapus file \"${file.name}\""
            }
            loadAllLocalFiles()
        }
    }

    fun clearFeedbackMessage() {
        _feedbackMessage.value = null
    }
}
