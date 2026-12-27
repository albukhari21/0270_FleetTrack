package com.example.fleettrack.data.remote

import android.content.Context
import com.example.fleettrack.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Factory singleton Retrofit2 + OkHttp untuk komunikasi dengan REST API FleetTrack.
 *
 * Ganti nilai [BASE_URL] ke URL deployment Vercel saat beralih dari server lokal ke produksi
 * (wajib diakhiri garis miring `/`).
 */
object RetrofitClient {

    // URL produksi backend FleetTrack di Vercel (wajib diakhiri garis miring `/`)
    const val BASE_URL: String = "https://fleettrack-api-rho.vercel.app/api/"

    @Volatile
    private var tokenManagerInstance: TokenManager? = null

    @Volatile
    private var retrofitInstance: Retrofit? = null

    fun getTokenManager(context: Context): TokenManager {
        return tokenManagerInstance ?: synchronized(this) {
            tokenManagerInstance ?: TokenManager(context.applicationContext).also {
                tokenManagerInstance = it
            }
        }
    }

    fun getInstance(context: Context): Retrofit {
        return retrofitInstance ?: synchronized(this) {
            retrofitInstance ?: buildRetrofit(getTokenManager(context)).also {
                retrofitInstance = it
            }
        }
    }

    fun <T> createService(context: Context, serviceClass: Class<T>): T {
        return getInstance(context).create(serviceClass)
    }

    private fun buildRetrofit(tokenManager: TokenManager): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Client khusus refresh token (tanpa AuthInterceptor & TokenAuthenticator)
        val refreshOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val tokenRefreshApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TokenRefreshApi::class.java)

        val mainOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager, tokenRefreshApi))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(mainOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
