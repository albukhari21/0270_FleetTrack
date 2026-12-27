package com.example.fleettrack.ui.common

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val indonesiaLocale: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    private val rupiahFormatter = NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: Double?): String {
        return rupiahFormatter.format(amount ?: 0.0)
    }

    fun formatRupiah(amountString: String?): String {
        val parsed = amountString?.toDoubleOrNull() ?: 0.0
        return rupiahFormatter.format(parsed)
    }

    fun formatRoleLabel(role: String?): String {
        return when (role?.lowercase()) {
            "dispatcher" -> "Dispatcher"
            "driver" -> "Driver"
            else -> "Pengguna"
        }
    }

    fun formatStatusLabel(status: String?): String {
        return when (status?.lowercase()) {
            "tersedia" -> "Tersedia"
            "beroperasi" -> "Beroperasi"
            "servis" -> "Servis"
            "menunggu" -> "Menunggu"
            "dalam_perjalanan" -> "Dalam Perjalanan"
            "terkirim" -> "Terkirim"
            "dibatalkan" -> "Dibatalkan"
            "dijadwalkan" -> "Dijadwalkan"
            "aktif" -> "Aktif"
            "selesai" -> "Selesai"
            "pending" -> "Pending"
            "disetujui" -> "Disetujui"
            "ditolak" -> "Ditolak"
            else -> status ?: "-"
        }
    }
}
