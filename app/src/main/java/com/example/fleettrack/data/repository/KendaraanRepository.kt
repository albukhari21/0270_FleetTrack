package com.example.fleettrack.data.repository

import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.api.KendaraanApi
import com.example.fleettrack.data.remote.dto.KendaraanDto
import com.example.fleettrack.data.remote.dto.KendaraanRequestDto

class KendaraanRepository(
    private val kendaraanApi: KendaraanApi
) {

    suspend fun getAllKendaraan(
        search: String? = null,
        status: String? = null
    ): Result<List<KendaraanDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.trim()?.takeIf { it.isNotEmpty() }
            val response = kendaraanApi.getAllKendaraan(
                search = cleanSearch,
                status = cleanStatus
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.data.orEmpty())
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memuat daftar armada"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat daftar armada")))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun getKendaraanById(id: Int): Result<KendaraanDto> {
        return try {
            val response = kendaraanApi.getKendaraanById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Data armada tidak ditemukan"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat detail armada")))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun createKendaraan(request: KendaraanRequestDto): Result<KendaraanDto> {
        return try {
            val response = kendaraanApi.createKendaraan(request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal menambahkan armada"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal menambahkan armada")))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updateKendaraan(id: Int, request: KendaraanRequestDto): Result<KendaraanDto> {
        return try {
            val response = kendaraanApi.updateKendaraan(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui armada"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui armada")))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun deleteKendaraan(id: Int): Result<String> {
        return try {
            val response = kendaraanApi.deleteKendaraan(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal menghapus armada"))
                }
            } else {
                Result.failure(Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal menghapus armada")))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }
}
