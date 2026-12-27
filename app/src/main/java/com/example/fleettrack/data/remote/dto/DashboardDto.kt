package com.example.fleettrack.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DashboardDataDto(
    @SerializedName("role")
    val role: String,
    // Field khusus Dispatcher
    @SerializedName("rekap_armada")
    val rekapArmada: RekapArmadaDto? = null,
    @SerializedName("order_aktif")
    val orderAktif: Int? = null,
    @SerializedName("rekap_pengiriman")
    val rekapPengiriman: RekapPengirimanDto? = null,
    @SerializedName("total_biaya_operasional")
    val totalBiayaOperasional: Double? = null,
    @SerializedName("ringkasan_biaya")
    val ringkasanBiaya: RingkasanBiayaDispatcherDto? = null,
    @SerializedName("order_terbaru")
    val orderTerbaru: List<DashboardOrderDto>? = null,
    // Field bersama (Dispatcher & Driver)
    @SerializedName("penugasan_aktif")
    val penugasanAktif: List<DashboardPenugasanDto>? = null,
    // Field khusus Driver
    @SerializedName("ringkasan_klaim_biaya")
    val ringkasanKlaimBiaya: RingkasanKlaimBiayaDriverDto? = null
)

data class RekapArmadaDto(
    @SerializedName("total")
    val total: Int = 0,
    @SerializedName("tersedia")
    val tersedia: Int = 0,
    @SerializedName("beroperasi")
    val beroperasi: Int = 0,
    @SerializedName("servis")
    val servis: Int = 0
)

data class RekapPengirimanDto(
    @SerializedName("total")
    val total: Int = 0,
    @SerializedName("menunggu")
    val menunggu: Int = 0,
    @SerializedName("dalam_perjalanan")
    val dalamPerjalanan: Int = 0,
    @SerializedName("terkirim")
    val terkirim: Int = 0,
    @SerializedName("dibatalkan")
    val dibatalkan: Int = 0
)

data class RingkasanBiayaDispatcherDto(
    @SerializedName("total_biaya_operasional")
    val totalBiayaOperasional: Double = 0.0,
    @SerializedName("total_disetujui")
    val totalDisetujui: Double = 0.0,
    @SerializedName("total_pending")
    val totalPending: Double = 0.0,
    @SerializedName("total_ditolak")
    val totalDitolak: Double = 0.0,
    @SerializedName("jumlah_pending")
    val jumlahPending: Int = 0
)

data class RingkasanKlaimBiayaDriverDto(
    @SerializedName("pending")
    val pending: Int = 0,
    @SerializedName("disetujui")
    val disetujui: Int = 0,
    @SerializedName("ditolak")
    val ditolak: Int = 0,
    @SerializedName("total_nominal")
    val totalNominal: Double = 0.0,
    @SerializedName("nominal_pending")
    val nominalPending: Double = 0.0,
    @SerializedName("nominal_disetujui")
    val nominalDisetujui: Double = 0.0,
    @SerializedName("nominal_ditolak")
    val nominalDitolak: Double = 0.0
)

data class DashboardOrderDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nomor_resi")
    val nomorResi: String,
    @SerializedName("nama_pengirim")
    val namaPengirim: String? = null,
    @SerializedName("kota_asal")
    val kotaAsal: String,
    @SerializedName("alamat_tujuan")
    val alamatTujuan: String,
    @SerializedName("jenis_muatan")
    val jenisMuatan: String? = null,
    @SerializedName("berat_kg")
    val beratKg: String? = null,
    @SerializedName("status_pengiriman")
    val statusPengiriman: String,
    @SerializedName("tanggal_order")
    val tanggalOrder: String? = null
)

data class DashboardKendaraanRingkasDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("plat_nomor")
    val platNomor: String,
    @SerializedName("merk_model")
    val merkModel: String,
    @SerializedName("status_armada")
    val statusArmada: String
)

data class DashboardDriverRingkasDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    @SerializedName("no_telepon")
    val noTelepon: String? = null
)

data class DashboardPenugasanDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("pengiriman_id")
    val pengirimanId: Int,
    @SerializedName("kendaraan_id")
    val kendaraanId: Int,
    @SerializedName("driver_id")
    val driverId: Int,
    @SerializedName("uang_jalan_awal")
    val uangJalanAwal: String? = null,
    @SerializedName("tanggal_berangkat")
    val tanggalBerangkat: String? = null,
    @SerializedName("tanggal_selesai")
    val tanggalSelesai: String? = null,
    @SerializedName("status_tugas")
    val statusTugas: String,
    @SerializedName("pengiriman")
    val pengiriman: DashboardOrderDto? = null,
    @SerializedName("kendaraan")
    val kendaraan: DashboardKendaraanRingkasDto? = null,
    @SerializedName("driver")
    val driver: DashboardDriverRingkasDto? = null
)
