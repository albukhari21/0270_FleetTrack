package com.example.fleettrack.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Pembungkus respons JSON standar sesuai SRS FleetTrack:
 * { "status": "success | error", "message": "...", "data": ... }
 */
data class ApiResponse<T>(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: T? = null
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class RefreshTokenData(
    @SerializedName("access_token")
    val accessToken: String
)
