package com.example.fleettrack.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.DashboardApi
import com.example.fleettrack.data.remote.dto.DashboardDataDto
import com.example.fleettrack.data.repository.DashboardRepository
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = RetrofitClient.getTokenManager(application)
    private val dashboardRepository = DashboardRepository(
        dashboardApi = RetrofitClient.createService(application, DashboardApi::class.java)
    )

    val sessionState: StateFlow<UserSession> = tokenManager.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSession()
    )

    private val _dashboardState = MutableStateFlow<UiState<DashboardDataDto>>(UiState.Loading)
    val dashboardState: StateFlow<UiState<DashboardDataDto>> = _dashboardState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            _dashboardState.value = UiState.Loading
            val result = dashboardRepository.getDashboard()
            _dashboardState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat data dashboard") }
            )
        }
    }
}
