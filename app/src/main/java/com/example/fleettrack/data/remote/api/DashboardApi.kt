package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.dto.DashboardDataDto
import retrofit2.Response
import retrofit2.http.GET

interface DashboardApi {
    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardDataDto>>
}
