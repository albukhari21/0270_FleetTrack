package com.example.fleettrack.data.remote

import com.example.fleettrack.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header `Authorization: Bearer <access_token>` secara otomatis pada setiap request API
 * yang membutuhkan autentikasi JWT.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private val PUBLIC_PATHS = setOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestPath = originalRequest.url.encodedPath

        if (PUBLIC_PATHS.any { requestPath.endsWith(it) } ||
            originalRequest.header("Authorization") != null
        ) {
            return chain.proceed(originalRequest)
        }

        val accessToken = runBlocking { tokenManager.getAccessToken() }
        if (accessToken.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
