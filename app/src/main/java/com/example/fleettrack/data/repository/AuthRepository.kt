package com.example.fleettrack.data.repository

import com.example.fleettrack.data.local.TokenManager
import com.example.fleettrack.data.local.UserSession
import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.RefreshTokenRequest
import com.example.fleettrack.data.remote.api.AuthApi
import com.example.fleettrack.data.remote.dto.LoginDataDto
import com.example.fleettrack.data.remote.dto.LoginRequest
import com.example.fleettrack.data.remote.dto.RegisterRequest
import com.example.fleettrack.data.remote.dto.UserDto
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) {
    val sessionFlow: Flow<UserSession> = tokenManager.sessionFlow

    suspend fun getSession(): UserSession = tokenManager.getSession()

    /**
     * Memeriksa keberadaan dan validitas sesi lokal saat Splash Screen (REQ-AUTH-6).
     * Jika refresh_token tersedia, lakukan validasi ke `/api/auth/refresh`:
     * - Sukses -> simpan access_token baru dan izinkan masuk ke Dashboard.
     * - Ditolak 401/403 (dicabut/kedaluwarsa) -> hapus sesi lokal dan arahkan ke Login.
     * - Gangguan jaringan sementara -> tetap masuk Dashboard agar pengguna dapat retry.
     */
    suspend fun validateSessionOnStartup(): Boolean {
        val session = tokenManager.getSession()
        if (!session.isLoggedIn || session.refreshToken.isNullOrBlank()) {
            return false
        }

        return try {
            val response = authApi.refresh(RefreshTokenRequest(session.refreshToken))
            if (response.isSuccessful) {
                val newAccessToken = response.body()?.data?.accessToken
                if (!newAccessToken.isNullOrBlank()) {
                    tokenManager.updateAccessToken(newAccessToken)
                }
                true
            } else if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                false
            } else {
                true
            }
        } catch (_: Exception) {
            // Jika offline sementara namun token lokal masih ada, arahkan ke Dashboard
            true
        }
    }

    suspend fun login(email: String, password: String): Result<LoginDataDto> {
        return try {
            val response = authApi.login(
                LoginRequest(
                    email = email.trim().lowercase(),
                    password = password
                )
            )

            if (response.isSuccessful) {
                val body = response.body()
                val loginData = body?.data
                if (body?.status == "success" && loginData != null) {
                    tokenManager.saveSession(
                        accessToken = loginData.accessToken,
                        refreshToken = loginData.refreshToken,
                        role = loginData.user.role,
                        userName = loginData.user.namaLengkap,
                        userEmail = loginData.user.email
                    )
                    Result.success(loginData)
                } else {
                    Result.failure(Exception(body?.message ?: "Data login tidak valid"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Login gagal")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}"))
        }
    }

    suspend fun register(
        namaLengkap: String,
        email: String,
        noTelepon: String,
        password: String,
        role: String,
        nomorSim: String?
    ): Result<UserDto> {
        return try {
            val response = authApi.register(
                RegisterRequest(
                    namaLengkap = namaLengkap.trim(),
                    email = email.trim().lowercase(),
                    noTelepon = noTelepon.trim(),
                    password = password,
                    role = role,
                    nomorSim = nomorSim?.trim()?.takeIf { it.isNotEmpty() }
                )
            )

            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.data
                if (body?.status == "success" && user != null) {
                    Result.success(user)
                } else {
                    Result.failure(Exception(body?.message ?: "Registrasi gagal"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Registrasi gagal")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}"))
        }
    }

    /**
     * Memanggil POST /api/auth/logout untuk mencabut refresh_token di server,
     * lalu selalu membersihkan token lokal pada DataStore (REQ-AUTH-5).
     */
    suspend fun logout(): Result<Unit> {
        return try {
            try {
                authApi.logout()
            } catch (_: Exception) {
                // Tetap bersihkan sesi lokal walau jaringan gagal atau token sudah expired
            }
            tokenManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal keluar dari sesi"))
        }
    }
}
