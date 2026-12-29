package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.dto.CreateServisRequestDto
import com.example.fleettrack.data.remote.dto.DeleteIdDto
import com.example.fleettrack.data.remote.dto.ServisDto
import com.example.fleettrack.data.remote.dto.UpdateServisRequestDto
import com.example.fleettrack.data.remote.dto.UpdateStatusServisRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServisApi {

    @GET("servis")
    suspend fun getAllServis(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<ServisDto>>>

    @GET("servis/{id}")
    suspend fun getServisById(
        @Path("id") id: Int
    ): Response<ApiResponse<ServisDto>>

    @POST("servis")
    suspend fun createServis(
        @Body request: CreateServisRequestDto
    ): Response<ApiResponse<ServisDto>>

    @PUT("servis/{id}")
    suspend fun updateServis(
        @Path("id") id: Int,
        @Body request: UpdateServisRequestDto
    ): Response<ApiResponse<ServisDto>>

    @PUT("servis/{id}")
    suspend fun updateStatusServis(
        @Path("id") id: Int,
        @Body request: UpdateStatusServisRequestDto
    ): Response<ApiResponse<ServisDto>>

    @DELETE("servis/{id}")
    suspend fun deleteServis(
        @Path("id") id: Int
    ): Response<ApiResponse<DeleteIdDto>>
}
