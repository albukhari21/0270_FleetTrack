package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO entitas `pengiriman` sesuai SRS FleetTrack v0.5 & REST API /api/pengiriman.
 */
data class PengirimanDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nomor_resi")
    val nomorResi: String,
    @SerializedName("nama_pengirim")
    val namaPengirim: String,
    @SerializedName("kota_asal")
    val kotaAsal: String,
    @SerializedName("alamat_tujuan")
    val alamatTujuan: String,
    @SerializedName("jenis_muatan")
    val jenisMuatan: String,
    @SerializedName("berat_kg")
    val beratKg: String,
    @SerializedName("status_pengiriman")
    val statusPengiriman: String,
    @SerializedName("tanggal_order")
    val tanggalOrder: String
)

/**
 * Request body pembuatan order baru (Dispatcher).
 * Jika `nomor_resi` bernilai null, backend akan meng-generate nomor resi unik secara otomatis.
 */
data class CreatePengirimanRequestDto(
    @SerializedName("nomor_resi")
    val nomorResi: String? = null,
    @SerializedName("nama_pengirim")
    val namaPengirim: String,
    @SerializedName("kota_asal")
    val kotaAsal: String,
    @SerializedName("alamat_tujuan")
    val alamatTujuan: String,
    @SerializedName("jenis_muatan")
    val jenisMuatan: String,
    @SerializedName("berat_kg")
    val beratKg: Double,
    @SerializedName("tanggal_order")
    val tanggalOrder: String
)

/**
 * Request body pembaruan penuh order pengiriman (Dispatcher).
 */
data class UpdatePengirimanRequestDto(
    @SerializedName("nomor_resi")
    val nomorResi: String,
    @SerializedName("nama_pengirim")
    val namaPengirim: String,
    @SerializedName("kota_asal")
    val kotaAsal: String,
    @SerializedName("alamat_tujuan")
    val alamatTujuan: String,
    @SerializedName("jenis_muatan")
    val jenisMuatan: String,
    @SerializedName("berat_kg")
    val beratKg: Double,
    @SerializedName("status_pengiriman")
    val statusPengiriman: String,
    @SerializedName("tanggal_order")
    val tanggalOrder: String
)

/**
 * Request body khusus Driver: hanya mengirim field `status_pengiriman` sesuai pembatasan RBAC backend.
 */
data class UpdateStatusPengirimanRequestDto(
    @SerializedName("status_pengiriman")
    val statusPengiriman: String
)
