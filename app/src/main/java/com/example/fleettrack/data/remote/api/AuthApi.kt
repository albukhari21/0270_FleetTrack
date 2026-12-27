package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.RefreshTokenData
import com.example.fleettrack.data.remote.RefreshTokenRequest
import com.example.fleettrack.data.remote.dto.LoginDataDto
import com.example.fleettrack.data.remote.dto.LoginRequest
import com.example.fleettrack.data.remote.dto.RegisterRequest
import com.example.fleettrack.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): Response<ApiResponse<RefreshTokenData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Any?>>

    @GET("auth/drivers")
    suspend fun getDrivers(): Response<ApiResponse<List<UserDto>>>
}
