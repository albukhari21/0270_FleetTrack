package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.dto.DeleteIdDto
import com.example.fleettrack.data.remote.dto.KendaraanDto
import com.example.fleettrack.data.remote.dto.KendaraanRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface KendaraanApi {

    @GET("kendaraan")
    suspend fun getAllKendaraan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<KendaraanDto>>>

    @GET("kendaraan/{id}")
    suspend fun getKendaraanById(
        @Path("id") id: Int
    ): Response<ApiResponse<KendaraanDto>>

    @POST("kendaraan")
    suspend fun createKendaraan(
        @Body request: KendaraanRequestDto
    ): Response<ApiResponse<KendaraanDto>>

    @PUT("kendaraan/{id}")
    suspend fun updateKendaraan(
        @Path("id") id: Int,
        @Body request: KendaraanRequestDto
    ): Response<ApiResponse<KendaraanDto>>

    @DELETE("kendaraan/{id}")
    suspend fun deleteKendaraan(
        @Path("id") id: Int
    ): Response<ApiResponse<DeleteIdDto>>
}
