package com.example.fleettrack.ui.common

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatUtils {
    private val indonesiaLocale: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    private val rupiahFormatter = NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
        maximumFractionDigits = 0
    }

    private val integerFormatter = NumberFormat.getIntegerInstance(indonesiaLocale)

    private val decimalFormatter = DecimalFormat("#,##0.##", DecimalFormatSymbols(indonesiaLocale))

    fun formatRupiah(amount: Double?): String {
        return rupiahFormatter.format(amount ?: 0.0)
    }

    fun formatRupiah(amountString: String?): String {
        val parsed = amountString?.toDoubleOrNull() ?: 0.0
        return rupiahFormatter.format(parsed)
    }

    fun formatNumber(value: Int?): String {
        return integerFormatter.format(value ?: 0)
    }

    fun formatKilogram(value: Int?): String {
        return "${formatNumber(value)} kg"
    }

    fun formatKilometer(value: Int?): String {
        return "${formatNumber(value)} km"
    }

    fun formatBeratKg(beratString: String?): String {
        val parsed = beratString?.replace(',', '.')?.toDoubleOrNull()
        return if (parsed != null) {
            "${decimalFormatter.format(parsed)} kg"
        } else {
            "${beratString ?: "-"} kg"
        }
    }

    fun todayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun formatDateFromMillis(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    fun formatDateDisplay(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        val cleanDate = isoDate.take(10)
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outputFormat = SimpleDateFormat("dd MMM yyyy", indonesiaLocale)
            val parsed = inputFormat.parse(cleanDate)
            if (parsed != null) outputFormat.format(parsed) else cleanDate
        } catch (_: Exception) {
            cleanDate
        }
    }

    fun formatDateTimeDisplay(isoDateTime: String?): String {
        if (isoDateTime.isNullOrBlank()) return "-"
        val trimmed = isoDateTime.trim()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" to true,
            "yyyy-MM-dd'T'HH:mm:ss'Z'" to true,
            "yyyy-MM-dd'T'HH:mm:ss" to false,
            "yyyy-MM-dd HH:mm:ss" to false,
            "yyyy-MM-dd HH:mm" to false
        )
        for ((pattern, isUtc) in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    if (isUtc) timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = parser.parse(trimmed)
                if (parsed != null) {
                    val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale)
                    return outputFormat.format(parsed)
                }
            } catch (_: Exception) {
                // Coba pola berikutnya
            }
        }
        return formatDateDisplay(trimmed)
    }

    fun formatKategoriBiayaLabel(kategori: String?): String {
        return when (kategori?.lowercase()) {
            "bbm" -> "BBM"
            "tol" -> "Tol"
            "parkir_retribusi" -> "Parkir & Retribusi"
            "lainnya" -> "Lainnya"
            else -> kategori ?: "-"
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "${decimalFormatter.format(kb)} KB"
        val mb = kb / 1024.0
        return "${decimalFormatter.format(mb)} MB"
    }

    fun formatTimestampMillis(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale).format(Date(millis))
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
            "proses" -> "Proses"
            "aktif" -> "Aktif"
            "selesai" -> "Selesai"
            "pending" -> "Pending"
            "disetujui" -> "Disetujui"
            "ditolak" -> "Ditolak"
            else -> status ?: "-"
        }
    }
}
