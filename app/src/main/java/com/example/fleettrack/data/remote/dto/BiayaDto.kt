package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Pembungkus respons `GET /api/biaya`: berisi daftar `items` dan `ringkasan` uang jalan.
 */
data class BiayaListResponseDto(
    @SerializedName("items")
    val items: List<BiayaDto> = emptyList(),
    @SerializedName("ringkasan")
    val ringkasan: BiayaRingkasanDto? = null
)

data class BiayaRingkasanDto(
    @SerializedName("penugasan_id")
    val penugasanId: Int? = null,
    @SerializedName("uang_jalan_awal")
    val uangJalanAwal: Double? = null,
    @SerializedName("total_biaya")
    val totalBiaya: Double = 0.0,
    @SerializedName("total_semua_log")
    val totalSemuaLog: Double = 0.0,
    @SerializedName("total_disetujui")
    val totalDisetujui: Double = 0.0,
    @SerializedName("total_pending")
    val totalPending: Double = 0.0,
    @SerializedName("total_ditolak")
    val totalDitolak: Double = 0.0,
    @SerializedName("selisih")
    val selisih: Double? = null
)

/**
 * DTO entitas `log_biaya_operasional` sesuai SRS FleetTrack v0.5 & REST API /api/biaya.
 */
data class BiayaDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("penugasan_id")
    val penugasanId: Int,
    @SerializedName("driver_id")
    val driverId: Int,
    @SerializedName("kategori_biaya")
    val kategoriBiaya: String,
    @SerializedName("nominal")
    val nominal: String,
    @SerializedName("lokasi_transaksi")
    val lokasiTransaksi: String,
    @SerializedName("tanggal_transaksi")
    val tanggalTransaksi: String,
    @SerializedName("keterangan")
    val keterangan: String? = null,
    @SerializedName("path_foto_struk")
    val pathFotoStruk: String? = null,
    @SerializedName("status_verifikasi")
    val statusVerifikasi: String,
    @SerializedName("penugasan")
    val penugasan: BiayaPenugasanRingkasDto? = null,
    @SerializedName("driver")
    val driver: DriverOptionDto? = null,
    @SerializedName("ringkasan")
    val ringkasan: BiayaRingkasanDto? = null
)

data class BiayaPenugasanRingkasDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("uang_jalan_awal")
    val uangJalanAwal: String? = null,
    @SerializedName("status_tugas")
    val statusTugas: String? = null,
    @SerializedName("pengiriman")
    val pengiriman: DashboardOrderDto? = null,
    @SerializedName("kendaraan")
    val kendaraan: DashboardKendaraanRingkasDto? = null
)

/**
 * Request body edit log biaya oleh Driver selama status masih `pending`.
 * Hanya memuat 4 field yang diizinkan oleh RBAC backend.
 */
data class UpdateBiayaDriverRequestDto(
    @SerializedName("kategori_biaya")
    val kategoriBiaya: String,
    @SerializedName("nominal")
    val nominal: Double,
    @SerializedName("lokasi_transaksi")
    val lokasiTransaksi: String,
    @SerializedName("keterangan")
    val keterangan: String? = null
)

/**
 * Request body verifikasi log biaya oleh Dispatcher (`disetujui` | `ditolak`).
 */
data class VerifikasiBiayaRequestDto(
    @SerializedName("status_verifikasi")
    val statusVerifikasi: String
)
