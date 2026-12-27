package com.example.fleettrack.data.repository

import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.api.DashboardApi
import com.example.fleettrack.data.remote.dto.DashboardDataDto

class DashboardRepository(
    private val dashboardApi: DashboardApi
) {
    suspend fun getDashboard(): Result<DashboardDataDto> {
        return try {
            val response = dashboardApi.getDashboard()
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Data dashboard kosong"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat dashboard")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}"))
        }
    }
}
