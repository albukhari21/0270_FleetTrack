package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO entitas `jadwal_servis` beserta relasi nested `kendaraan`
 * sesuai SRS FleetTrack v0.5 & REST API /api/servis.
 */
data class ServisDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("kendaraan_id")
    val kendaraanId: Int,
    @SerializedName("jenis_servis")
    val jenisServis: String,
    @SerializedName("nama_bengkel")
    val namaBengkel: String,
    @SerializedName("tanggal_servis")
    val tanggalServis: String,
    @SerializedName("estimasi_biaya")
    val estimasiBiaya: String,
    @SerializedName("status_servis")
    val statusServis: String,
    @SerializedName("catatan")
    val catatan: String? = null,
    @SerializedName("kendaraan")
    val kendaraan: KendaraanDto? = null
)

data class CreateServisRequestDto(
    @SerializedName("kendaraan_id")
    val kendaraanId: Int,
    @SerializedName("jenis_servis")
    val jenisServis: String,
    @SerializedName("nama_bengkel")
    val namaBengkel: String,
    @SerializedName("tanggal_servis")
    val tanggalServis: String,
    @SerializedName("estimasi_biaya")
    val estimasiBiaya: Double,
    @SerializedName("catatan")
    val catatan: String? = null
)

data class UpdateServisRequestDto(
    @SerializedName("kendaraan_id")
    val kendaraanId: Int,
    @SerializedName("jenis_servis")
    val jenisServis: String,
    @SerializedName("nama_bengkel")
    val namaBengkel: String,
    @SerializedName("tanggal_servis")
    val tanggalServis: String,
    @SerializedName("estimasi_biaya")
    val estimasiBiaya: Double,
    @SerializedName("status_servis")
    val statusServis: String,
    @SerializedName("catatan")
    val catatan: String? = null
)

data class UpdateStatusServisRequestDto(
    @SerializedName("status_servis")
    val statusServis: String
)
