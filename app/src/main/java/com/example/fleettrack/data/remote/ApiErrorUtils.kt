package com.example.fleettrack.data.remote

import com.google.gson.Gson
import retrofit2.Response

/**
 * Mengekstrak pesan error terstandar `{ status, message, data }` dari errorBody Retrofit.
 */
object ApiErrorUtils {
    private val gson = Gson()

    fun <T> parseErrorMessage(response: Response<T>, fallback: String = "Terjadi kesalahan pada server"): String {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        if (!rawBody.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawBody, ApiResponse::class.java)
                if (!parsed?.message.isNullOrBlank()) {
                    return parsed.message
                }
            } catch (_: Exception) {
                // Abaikan jika bukan JSON
            }
        }

        return "$fallback (HTTP ${response.code()})"
    }
}
