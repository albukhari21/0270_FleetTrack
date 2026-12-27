package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("no_telepon")
    val noTelepon: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("role")
    val role: String,
    @SerializedName("nomor_sim")
    val nomorSim: String? = null
)

data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class UserDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("no_telepon")
    val noTelepon: String,
    @SerializedName("nomor_sim")
    val nomorSim: String? = null,
    @SerializedName("role")
    val role: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class LoginDataDto(
    @SerializedName("user")
    val user: UserDto,
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String
)
