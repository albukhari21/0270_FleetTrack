package com.example.fleettrack.ui.auth

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.data.remote.api.AuthApi
import com.example.fleettrack.data.remote.dto.LoginDataDto
import com.example.fleettrack.data.remote.dto.UserDto
import com.example.fleettrack.data.repository.AuthRepository
import com.example.fleettrack.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(
        authApi = RetrofitClient.createService(application, AuthApi::class.java),
        tokenManager = RetrofitClient.getTokenManager(application)
    )

    val sessionState: StateFlow<UserSession> = authRepository.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSession()
    )

    private val _splashState = MutableStateFlow<UiState<Boolean>>(UiState.Loading)
    val splashState: StateFlow<UiState<Boolean>> = _splashState.asStateFlow()

    private val _loginState = MutableStateFlow<UiState<LoginDataDto>>(UiState.Idle)
    val loginState: StateFlow<UiState<LoginDataDto>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val registerState: StateFlow<UiState<UserDto>> = _registerState.asStateFlow()

    private val _logoutState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val logoutState: StateFlow<UiState<Unit>> = _logoutState.asStateFlow()

    fun checkSessionOnStartup() {
        viewModelScope.launch {
            _splashState.value = UiState.Loading
            val isValid = authRepository.validateSessionOnStartup()
            _splashState.value = UiState.Success(isValid)
        }
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _loginState.value = UiState.Error("Format alamat email tidak valid")
            return
        }
        if (password.length < 6) {
            _loginState.value = UiState.Error("Password minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            val result = authRepository.login(cleanEmail, password)
            _loginState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Login gagal") }
            )
        }
    }

    fun register(
        namaLengkap: String,
        email: String,
        noTelepon: String,
        password: String,
        role: String,
        nomorSim: String?
    ) {
        val cleanName = namaLengkap.trim()
        val cleanEmail = email.trim()
        val cleanPhone = noTelepon.trim()

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || cleanPhone.isEmpty() || password.isEmpty()) {
            _registerState.value = UiState.Error("Nama lengkap, email, nomor telepon, dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _registerState.value = UiState.Error("Format alamat email tidak valid")
            return
        }
        if (password.length < 6) {
            _registerState.value = UiState.Error("Password minimal 6 karakter")
            return
        }
        if (role != "dispatcher" && role != "driver") {
            _registerState.value = UiState.Error("Pilih peran akun: Dispatcher atau Driver")
            return
        }

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            val result = authRepository.register(
                namaLengkap = cleanName,
                email = cleanEmail,
                noTelepon = cleanPhone,
                password = password,
                role = role,
                nomorSim = if (role == "driver") nomorSim else null
            )
            _registerState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Registrasi gagal") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            _logoutState.value = UiState.Loading
            val result = authRepository.logout()
            _logoutState.value = result.fold(
                onSuccess = { UiState.Success(Unit) },
                onFailure = { UiState.Error(it.message ?: "Gagal logout") }
            )
        }
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }

    fun resetLogoutState() {
        _logoutState.value = UiState.Idle
    }
}
