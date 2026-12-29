package com.example.fleettrack.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.fleettrack.data.remote.dto.BiayaDto
import com.example.fleettrack.data.remote.dto.PenugasanDto
import com.example.fleettrack.ui.common.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Representasi metadata file lokal di internal storage (`filesDir/struk/` atau `filesDir/rekap/`).
 */
data class LocalFileItem(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long
)

/**
 * Utilitas penyimpanan file lokal murni berbasis `Context.filesDir` (tanpa Room Database)
 * untuk Fitur 8 SRS (`REQ-FIL-1..4`):
 * 1. Salinan foto struk terkompresi di `filesDir/struk/` (< 4 MB, max sisi 1280px).
 * 2. Ekspor rekap manifes & biaya operasional format `.txt` dan `.csv` di `filesDir/rekap/`.
 */
object LocalFileManager {

    private const val DIR_STRUK = "struk"
    private const val DIR_REKAP = "rekap"
    private const val DIR_CAMERA_CACHE = "camera"
    private const val MAX_IMAGE_DIMENSION = 1280
    private const val MAX_STRUK_BYTES = 3_800_000 // Aman di bawah batas 4 MB Vercel

    fun getStrukDir(context: Context): File {
        return File(context.filesDir, DIR_STRUK).apply {
            if (!exists()) mkdirs()
        }
    }

    fun getRekapDir(context: Context): File {
        return File(context.filesDir, DIR_REKAP).apply {
            if (!exists()) mkdirs()
        }
    }

    /**
     * Membuat file sementara + content Uri via FileProvider untuk `ActivityResultContracts.TakePicture()`.
     */
    fun createCameraCaptureUri(context: Context): Pair<File, Uri> {
        val cameraDir = File(context.cacheDir, DIR_CAMERA_CACHE).apply {
            if (!exists()) mkdirs()
        }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val tempFile = File(cameraDir, "capture_$stamp.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return tempFile to uri
    }

    /**
     * Membaca gambar dari `sourceUri` (galeri/kamera), mengubah ukuran max sisi 1280px,
     * mengompresi ke JPEG (kualitas awal 80%, diturunkan bertahap bila masih > 3.8 MB),
     * dan menyimpannya ke `filesDir/struk/struk_<timestamp>.jpg`.
     */
    suspend fun compressAndSaveStruk(context: Context, sourceUri: Uri): File = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver

        // Langkah 1: Baca dimensi asli gambar tanpa memuat piksel penuh ke RAM
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: throw IllegalStateException("Tidak dapat membuka file gambar yang dipilih")

        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
            throw IllegalArgumentException("File gambar tidak valid atau rusak")
        }

        // Langkah 2: Hitung inSampleSize agar hemat memori
        var inSampleSize = 1
        val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
        while ((maxDim / inSampleSize) > MAX_IMAGE_DIMENSION * 2) {
            inSampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }

        val decodedBitmap = resolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IllegalStateException("Gagal membaca bitmap dari gambar yang dipilih")

        // Langkah 3: Resize presisi agar sisi terpanjang <= 1280px
        val scaledBitmap = scaleBitmapIfNeeded(decodedBitmap, MAX_IMAGE_DIMENSION)
        if (scaledBitmap !== decodedBitmap) {
            decodedBitmap.recycle()
        }

        // Langkah 4: Kompresi JPEG (kualitas 80%, fallback turun bila masih mendekati batas 4 MB)
        val outputBytes = ByteArrayOutputStream()
        var quality = 80
        do {
            outputBytes.reset()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputBytes)
            quality -= 10
        } while (outputBytes.size() > MAX_STRUK_BYTES && quality >= 40)

        scaledBitmap.recycle()

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        val targetFile = File(getStrukDir(context), "struk_$timestamp.jpg")
        FileOutputStream(targetFile).use { fos ->
            fos.write(outputBytes.toByteArray())
            fos.flush()
        }

        targetFile
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }
        val ratio = width.toFloat() / height.toFloat()
        val (targetWidth, targetHeight) = if (width >= height) {
            maxDimension to (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxDimension * ratio).toInt().coerceAtLeast(1) to maxDimension
        }
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    fun listStrukFiles(context: Context): List<LocalFileItem> {
        val dir = getStrukDir(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.name.lowercase(Locale.US).let { n -> n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") } }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                LocalFileItem(
                    file = it,
                    name = it.name,
                    sizeBytes = it.length(),
                    lastModifiedMillis = it.lastModified()
                )
            }
            .orEmpty()
    }

    /**
     * Mengekspor rekap manifes penugasan & daftar biaya operasional ke `filesDir/rekap/`
     * dalam format `.txt` atau `.csv` (`REQ-FIL-2`).
     */
    suspend fun exportRekapManifes(
        context: Context,
        penugasan: PenugasanDto,
        listBiaya: List<BiayaDto>,
        format: String
    ): File = withContext(Dispatchers.IO) {
        val cleanFormat = if (format.equals("csv", ignoreCase = true)) "csv" else "txt"
        val resiSafe = (penugasan.pengiriman?.nomorResi ?: "TGS_${penugasan.id}")
            .replace(Regex("[^A-Za-z0-9_-]"), "_")
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "rekap_${resiSafe}_$stamp.$cleanFormat"
        val targetFile = File(getRekapDir(context), fileName)

        val uangJalan = penugasan.uangJalanAwal.toDoubleOrNull() ?: 0.0
        val totalTerpakai = listBiaya
            .filter { it.statusVerifikasi != "ditolak" }
            .sumOf { it.nominal.toDoubleOrNull() ?: 0.0 }
        val totalDisetujui = listBiaya
            .filter { it.statusVerifikasi == "disetujui" }
            .sumOf { it.nominal.toDoubleOrNull() ?: 0.0 }
        val totalPending = listBiaya
            .filter { it.statusVerifikasi == "pending" }
            .sumOf { it.nominal.toDoubleOrNull() ?: 0.0 }
        val totalDitolak = listBiaya
            .filter { it.statusVerifikasi == "ditolak" }
            .sumOf { it.nominal.toDoubleOrNull() ?: 0.0 }
        val selisih = uangJalan - totalTerpakai

        val content = if (cleanFormat == "csv") {
            buildCsvRekap(penugasan, listBiaya, uangJalan, totalTerpakai, selisih)
        } else {
            buildTxtRekap(
                penugasan = penugasan,
                listBiaya = listBiaya,
                uangJalan = uangJalan,
                totalTerpakai = totalTerpakai,
                totalDisetujui = totalDisetujui,
                totalPending = totalPending,
                totalDitolak = totalDitolak,
                selisih = selisih
            )
        }

        targetFile.writeText(content, Charsets.UTF_8)
        targetFile
    }

    private fun buildTxtRekap(
        penugasan: PenugasanDto,
        listBiaya: List<BiayaDto>,
        uangJalan: Double,
        totalTerpakai: Double,
        totalDisetujui: Double,
        totalPending: Double,
        totalDitolak: Double,
        selisih: Double
    ): String {
        val sb = StringBuilder()
        val nowStr = FormatUtils.formatTimestampMillis(System.currentTimeMillis())
        sb.appendLine("==================================================")
        sb.appendLine("         REKAP MANIFES & BIAYA OPERASIONAL        ")
        sb.appendLine("                    FLEETTRACK                    ")
        sb.appendLine("==================================================")
        sb.appendLine("Diekspor pada     : $nowStr")
        sb.appendLine("ID Penugasan      : #${penugasan.id}")
        sb.appendLine("Status Tugas      : ${FormatUtils.formatStatusLabel(penugasan.statusTugas)}")
        sb.appendLine("Nomor Resi        : ${penugasan.pengiriman?.nomorResi ?: "-"}")
        sb.appendLine("Rute              : ${penugasan.pengiriman?.kotaAsal ?: "-"} -> ${penugasan.pengiriman?.alamatTujuan ?: "-"}")
        sb.appendLine("Muatan            : ${penugasan.pengiriman?.jenisMuatan ?: "-"} (${FormatUtils.formatBeratKg(penugasan.pengiriman?.beratKg)})")
        sb.appendLine("Armada            : ${penugasan.kendaraan?.platNomor ?: "-"} (${penugasan.kendaraan?.merkModel ?: "-"})")
        sb.appendLine("Driver            : ${penugasan.driver?.namaLengkap ?: "-"}")
        sb.appendLine("Tanggal Berangkat : ${FormatUtils.formatDateTimeDisplay(penugasan.tanggalBerangkat)}")
        sb.appendLine("Tanggal Selesai   : ${if (penugasan.tanggalSelesai.isNullOrBlank()) "Belum selesai" else FormatUtils.formatDateTimeDisplay(penugasan.tanggalSelesai)}")
        sb.appendLine("--------------------------------------------------")
        sb.appendLine("RINGKASAN KEUANGAN")
        sb.appendLine("Uang Jalan Awal   : ${FormatUtils.formatRupiah(uangJalan)}")
        sb.appendLine("Total Biaya Aktif : ${FormatUtils.formatRupiah(totalTerpakai)}")
        sb.appendLine("  - Disetujui     : ${FormatUtils.formatRupiah(totalDisetujui)}")
        sb.appendLine("  - Pending       : ${FormatUtils.formatRupiah(totalPending)}")
        sb.appendLine("  - Ditolak       : ${FormatUtils.formatRupiah(totalDitolak)}")
        sb.appendLine("Selisih Uang Jalan: ${FormatUtils.formatRupiah(selisih)}")
        sb.appendLine("--------------------------------------------------")
        sb.appendLine("RINCIAN PENGELUARAN (${listBiaya.size} transaksi)")

        if (listBiaya.isEmpty()) {
            sb.appendLine("(Belum ada catatan pengeluaran operasional)")
        } else {
            listBiaya.forEachIndexed { idx, biaya ->
                sb.appendLine("${idx + 1}. [${FormatUtils.formatKategoriBiayaLabel(biaya.kategoriBiaya)}] ${FormatUtils.formatRupiah(biaya.nominal)} - ${FormatUtils.formatStatusLabel(biaya.statusVerifikasi)}")
                sb.appendLine("   Tanggal    : ${FormatUtils.formatDateTimeDisplay(biaya.tanggalTransaksi)}")
                sb.appendLine("   Lokasi     : ${biaya.lokasiTransaksi}")
                if (!biaya.keterangan.isNullOrBlank()) {
                    sb.appendLine("   Keterangan : ${biaya.keterangan}")
                }
            }
        }
        sb.appendLine("==================================================")
        return sb.toString()
    }

    private fun buildCsvRekap(
        penugasan: PenugasanDto,
        listBiaya: List<BiayaDto>,
        uangJalan: Double,
        totalTerpakai: Double,
        selisih: Double
    ): String {
        fun esc(value: String?): String {
            val v = (value ?: "").replace("\"", "\"\"")
            return "\"$v\""
        }

        val sb = StringBuilder()
        sb.appendLine("Bagian,Field,Nilai")
        sb.appendLine("Manifes,ID Penugasan,${penugasan.id}")
        sb.appendLine("Manifes,Nomor Resi,${esc(penugasan.pengiriman?.nomorResi)}")
        sb.appendLine("Manifes,Armada,${esc("${penugasan.kendaraan?.platNomor ?: "-"} - ${penugasan.kendaraan?.merkModel ?: "-"}")}")
        sb.appendLine("Manifes,Driver,${esc(penugasan.driver?.namaLengkap)}")
        sb.appendLine("Manifes,Status Tugas,${esc(penugasan.statusTugas)}")
        sb.appendLine("Manifes,Tanggal Berangkat,${esc(penugasan.tanggalBerangkat)}")
        sb.appendLine("Ringkasan,Uang Jalan Awal,$uangJalan")
        sb.appendLine("Ringkasan,Total Biaya Terpakai,$totalTerpakai")
        sb.appendLine("Ringkasan,Selisih Uang Jalan,$selisih")
        sb.appendLine()
        sb.appendLine("No,Kategori,Nominal,Lokasi,Tanggal,Status Verifikasi,Keterangan")

        listBiaya.forEachIndexed { idx, biaya ->
            sb.appendLine(
                listOf(
                    (idx + 1).toString(),
                    esc(biaya.kategoriBiaya),
                    biaya.nominal,
                    esc(biaya.lokasiTransaksi),
                    esc(biaya.tanggalTransaksi),
                    esc(biaya.statusVerifikasi),
                    esc(biaya.keterangan)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun listRekapFiles(context: Context): List<LocalFileItem> {
        val dir = getRekapDir(context)
        return dir.listFiles()
            ?.filter { it.isFile && (it.name.endsWith(".txt", true) || it.name.endsWith(".csv", true)) }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                LocalFileItem(
                    file = it,
                    name = it.name,
                    sizeBytes = it.length(),
                    lastModifiedMillis = it.lastModified()
                )
            }
            .orEmpty()
    }

    suspend fun readTextFile(file: File): String = withContext(Dispatchers.IO) {
        if (!file.exists()) throw IllegalStateException("File tidak ditemukan di perangkat")
        file.readText(Charsets.UTF_8)
    }

    suspend fun deleteLocalFile(file: File): Boolean = withContext(Dispatchers.IO) {
        if (file.exists()) file.delete() else false
    }
}
