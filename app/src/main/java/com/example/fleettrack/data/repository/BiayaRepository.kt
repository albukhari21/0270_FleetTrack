package com.example.fleettrack.data.repository

import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.api.BiayaApi
import com.example.fleettrack.data.remote.dto.BiayaDto
import com.example.fleettrack.data.remote.dto.BiayaListResponseDto
import com.example.fleettrack.data.remote.dto.UpdateBiayaDriverRequestDto
import com.example.fleettrack.data.remote.dto.VerifikasiBiayaRequestDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class BiayaRepository(
    private val biayaApi: BiayaApi
) {

    suspend fun getAllBiaya(
        search: String? = null,
        kategori: String? = null,
        status: String? = null,
        penugasanId: Int? = null
    ): Result<BiayaListResponseDto> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanKategori = kategori?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.trim()?.takeIf { it.isNotEmpty() }
            val response = biayaApi.getAllBiaya(
                search = cleanSearch,
                kategori = cleanKategori,
                status = cleanStatus,
                penugasanId = penugasanId
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memuat daftar biaya operasional"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat daftar biaya operasional"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun getBiayaById(id: Int): Result<BiayaDto> {
        return try {
            val response = biayaApi.getBiayaById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Log biaya tidak ditemukan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat detail biaya operasional"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun createBiayaMultipart(
        penugasanId: Int,
        kategoriBiaya: String,
        nominal: Double,
        lokasiTransaksi: String,
        tanggalTransaksi: String? = null,
        keterangan: String? = null,
        strukFile: File? = null
    ): Result<BiayaDto> {
        return try {
            val textMediaType = "text/plain".toMediaType()
            val penugasanBody = penugasanId.toString().toRequestBody(textMediaType)
            val kategoriBody = kategoriBiaya.toRequestBody(textMediaType)
            val nominalBody = nominal.toString().toRequestBody(textMediaType)
            val lokasiBody = lokasiTransaksi.trim().toRequestBody(textMediaType)
            val tanggalBody = tanggalTransaksi?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody(textMediaType)
            val keteranganBody = keterangan?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody(textMediaType)

            val fotoPart = strukFile?.let { file ->
                val imageRequestBody = file.asRequestBody("image/jpeg".toMediaType())
                MultipartBody.Part.createFormData("foto_struk", file.name, imageRequestBody)
            }

            val response = biayaApi.createBiayaMultipart(
                penugasanId = penugasanBody,
                kategoriBiaya = kategoriBody,
                nominal = nominalBody,
                lokasiTransaksi = lokasiBody,
                tanggalTransaksi = tanggalBody,
                keterangan = keteranganBody,
                fotoStruk = fotoPart
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal mencatat biaya operasional"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal mencatat biaya operasional"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updateBiayaByDriver(
        id: Int,
        request: UpdateBiayaDriverRequestDto
    ): Result<BiayaDto> {
        return try {
            val response = biayaApi.updateBiayaByDriver(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui log biaya"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui log biaya"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun verifikasiBiayaByDispatcher(
        id: Int,
        statusVerifikasi: String
    ): Result<BiayaDto> {
        return try {
            val response = biayaApi.verifikasiBiayaByDispatcher(
                id = id,
                request = VerifikasiBiayaRequestDto(statusVerifikasi = statusVerifikasi)
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memverifikasi log biaya"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memverifikasi log biaya"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun deleteBiaya(id: Int): Result<String> {
        return try {
            val response = biayaApi.deleteBiaya(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal menghapus log biaya"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal menghapus log biaya"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }
}
