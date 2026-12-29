package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.dto.CreatePenugasanRequestDto
import com.example.fleettrack.data.remote.dto.DeleteIdDto
import com.example.fleettrack.data.remote.dto.DriverOptionDto
import com.example.fleettrack.data.remote.dto.PenugasanDto
import com.example.fleettrack.data.remote.dto.UpdatePenugasanRequestDto
import com.example.fleettrack.data.remote.dto.UpdateStatusTugasRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PenugasanApi {

    @GET("penugasan")
    suspend fun getAllPenugasan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<PenugasanDto>>>

    @GET("penugasan/{id}")
    suspend fun getPenugasanById(
        @Path("id") id: Int
    ): Response<ApiResponse<PenugasanDto>>

    @POST("penugasan")
    suspend fun createPenugasan(
        @Body request: CreatePenugasanRequestDto
    ): Response<ApiResponse<PenugasanDto>>

    @PUT("penugasan/{id}")
    suspend fun updatePenugasan(
        @Path("id") id: Int,
        @Body request: UpdatePenugasanRequestDto
    ): Response<ApiResponse<PenugasanDto>>

    @PUT("penugasan/{id}")
    suspend fun updateStatusTugas(
        @Path("id") id: Int,
        @Body request: UpdateStatusTugasRequestDto
    ): Response<ApiResponse<PenugasanDto>>

    @DELETE("penugasan/{id}")
    suspend fun deletePenugasan(
        @Path("id") id: Int
    ): Response<ApiResponse<DeleteIdDto>>

    @GET("auth/drivers")
    suspend fun getDrivers(): Response<ApiResponse<List<DriverOptionDto>>>
}
