package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO entitas `penugasan_armada` beserta relasi nested (`pengiriman`, `kendaraan`, `driver`)
 * sesuai SRS FleetTrack v0.5 & REST API /api/penugasan.
 */
data class PenugasanDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("pengiriman_id")
    val pengirimanId: Int,
    @SerializedName("kendaraan_id")
    val kendaraanId: Int,
    @SerializedName("driver_id")
    val driverId: Int,
    @SerializedName("uang_jalan_awal")
    val uangJalanAwal: String,
    @SerializedName("tanggal_berangkat")
    val tanggalBerangkat: String,
    @SerializedName("tanggal_selesai")
    val tanggalSelesai: String? = null,
    @SerializedName("status_tugas")
    val statusTugas: String,
    @SerializedName("pengiriman")
    val pengiriman: PengirimanDto? = null,
    @SerializedName("kendaraan")
    val kendaraan: KendaraanDto? = null,
    @SerializedName("driver")
    val driver: DriverOptionDto? = null
)

/**
 * DTO akun driver dari `GET /api/auth/drivers` dan relasi nested `driver` pada penugasan.
 */
data class DriverOptionDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("no_telepon")
    val noTelepon: String? = null,
    @SerializedName("nomor_sim")
    val nomorSim: String? = null,
    @SerializedName("role")
    val role: String? = null
)

/**
 * Request body pembuatan penugasan baru oleh Dispatcher (`POST /api/penugasan`).
 */
data class CreatePenugasanRequestDto(
    @SerializedName("pengiriman_id")
    val pengirimanId: Int,
    @SerializedName("kendaraan_id")
    val kendaraanId: Int,
    @SerializedName("driver_id")
    val driverId: Int,
    @SerializedName("uang_jalan_awal")
    val uangJalanAwal: Double,
    @SerializedName("tanggal_berangkat")
    val tanggalBerangkat: String
)

/**
 * Request body pembaruan penugasan oleh Dispatcher (`PUT /api/penugasan/:id`).
 * Field target (`pengiriman_id`, `kendaraan_id`, `driver_id`) diset `null` jika status sudah bukan
 * `dijadwalkan` agar tidak melanggar validasi backend sebelum keberangkatan.
 */
data class UpdatePenugasanRequestDto(
    @SerializedName("pengiriman_id")
    val pengirimanId: Int? = null,
    @SerializedName("kendaraan_id")
    val kendaraanId: Int? = null,
    @SerializedName("driver_id")
    val driverId: Int? = null,
    @SerializedName("uang_jalan_awal")
    val uangJalanAwal: Double? = null,
    @SerializedName("tanggal_berangkat")
    val tanggalBerangkat: String? = null,
    @SerializedName("status_tugas")
    val statusTugas: String? = null
)

/**
 * Request body khusus Driver: hanya mengirim field `status_tugas` sesuai field-level RBAC backend.
 */
data class UpdateStatusTugasRequestDto(
    @SerializedName("status_tugas")
    val statusTugas: String
)
