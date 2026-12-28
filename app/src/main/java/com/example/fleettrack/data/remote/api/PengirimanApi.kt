package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.dto.CreatePengirimanRequestDto
import com.example.fleettrack.data.remote.dto.DeleteIdDto
import com.example.fleettrack.data.remote.dto.PengirimanDto
import com.example.fleettrack.data.remote.dto.UpdatePengirimanRequestDto
import com.example.fleettrack.data.remote.dto.UpdateStatusPengirimanRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PengirimanApi {

    @GET("pengiriman")
    suspend fun getAllPengiriman(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<PengirimanDto>>>

    @GET("pengiriman/{id}")
    suspend fun getPengirimanById(
        @Path("id") id: Int
    ): Response<ApiResponse<PengirimanDto>>

    @POST("pengiriman")
    suspend fun createPengiriman(
        @Body request: CreatePengirimanRequestDto
    ): Response<ApiResponse<PengirimanDto>>

    @PUT("pengiriman/{id}")
    suspend fun updatePengiriman(
        @Path("id") id: Int,
        @Body request: UpdatePengirimanRequestDto
    ): Response<ApiResponse<PengirimanDto>>

    @PUT("pengiriman/{id}")
    suspend fun updateStatusPengiriman(
        @Path("id") id: Int,
        @Body request: UpdateStatusPengirimanRequestDto
    ): Response<ApiResponse<PengirimanDto>>

    @DELETE("pengiriman/{id}")
    suspend fun deletePengiriman(
        @Path("id") id: Int
    ): Response<ApiResponse<DeleteIdDto>>
}
