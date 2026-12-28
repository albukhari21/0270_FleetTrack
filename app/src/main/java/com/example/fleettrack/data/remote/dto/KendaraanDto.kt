package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO entitas `kendaraan` sesuai SRS FleetTrack v0.5 & REST API /api/kendaraan.
 */
data class KendaraanDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("plat_nomor")
    val platNomor: String,
    @SerializedName("merk_model")
    val merkModel: String,
    @SerializedName("kapasitas_kg")
    val kapasitasKg: Int,
    @SerializedName("tahun_pembuatan")
    val tahunPembuatan: Int,
    @SerializedName("status_armada")
    val statusArmada: String,
    @SerializedName("odometer_km")
    val odometerKm: Int
)

data class KendaraanRequestDto(
    @SerializedName("plat_nomor")
    val platNomor: String,
    @SerializedName("merk_model")
    val merkModel: String,
    @SerializedName("kapasitas_kg")
    val kapasitasKg: Int,
    @SerializedName("tahun_pembuatan")
    val tahunPembuatan: Int,
    @SerializedName("status_armada")
    val statusArmada: String,
    @SerializedName("odometer_km")
    val odometerKm: Int
)

data class DeleteIdDto(
    @SerializedName("id")
    val id: Int
)
