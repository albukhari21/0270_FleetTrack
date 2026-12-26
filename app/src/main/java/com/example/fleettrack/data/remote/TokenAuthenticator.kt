package com.example.fleettrack.data.remote

import com.example.fleettrack.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Endpoint internal khusus refresh token (menggunakan OkHttpClient terpisah tanpa Authenticator
 * untuk mencegah infinite loop 401).
 */
interface TokenRefreshApi {
    @POST("api/auth/refresh")
    fun refreshToken(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshTokenData>>
}

/**
 * OkHttp Authenticator untuk menangani respons HTTP 401 secara otomatis:
 * 1. Menukar `refresh_token` ke `POST /api/auth/refresh` untuk memperoleh `access_token` baru.
 * 2. Menyimpan `access_token` baru ke DataStore lalu mengulang request awal.
 * 3. Jika refresh gagal/kedaluwarsa/dicabut, membersihkan sesi lokal agar pengguna login ulang.
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val tokenRefreshApi: TokenRefreshApi
) : Authenticator {

    companion object {
        private const val MAX_RETRY_COUNT = 2
        private val SKIP_AUTH_PATHS = setOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh"
        )
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        val requestPath = response.request.url.encodedPath
        if (SKIP_AUTH_PATHS.any { requestPath.endsWith(it) }) {
            return null
        }

        if (responseCount(response) >= MAX_RETRY_COUNT) {
            runBlocking { tokenManager.clearSession() }
            return null
        }

        synchronized(this) {
            val failedToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            val currentAccessToken = runBlocking { tokenManager.getAccessToken() }

            // Jika thread lain baru saja memperbarui access_token, langsung ulang dengan token baru
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenManager.getRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.clearSession() }
                return null
            }

            return try {
                val refreshResponse = tokenRefreshApi
                    .refreshToken(RefreshTokenRequest(refreshToken = refreshToken))
                    .execute()

                val newAccessToken = if (refreshResponse.isSuccessful) {
                    refreshResponse.body()?.data?.accessToken
                } else {
                    null
                }

                if (!newAccessToken.isNullOrBlank()) {
                    runBlocking { tokenManager.updateAccessToken(newAccessToken) }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                } else {
                    runBlocking { tokenManager.clearSession() }
                    null
                }
            } catch (_: Exception) {
                runBlocking { tokenManager.clearSession() }
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
