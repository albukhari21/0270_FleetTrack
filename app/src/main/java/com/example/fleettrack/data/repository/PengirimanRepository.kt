package com.example.fleettrack.data.repository

import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.api.PengirimanApi
import com.example.fleettrack.data.remote.dto.CreatePengirimanRequestDto
import com.example.fleettrack.data.remote.dto.PengirimanDto
import com.example.fleettrack.data.remote.dto.UpdatePengirimanRequestDto
import com.example.fleettrack.data.remote.dto.UpdateStatusPengirimanRequestDto

class PengirimanRepository(
    private val pengirimanApi: PengirimanApi
) {

    suspend fun getAllPengiriman(
        search: String? = null,
        status: String? = null
    ): Result<List<PengirimanDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.trim()?.takeIf { it.isNotEmpty() }
            val response = pengirimanApi.getAllPengiriman(
                search = cleanSearch,
                status = cleanStatus
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.data.orEmpty())
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memuat daftar order pengiriman"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat daftar order pengiriman"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun getPengirimanById(id: Int): Result<PengirimanDto> {
        return try {
            val response = pengirimanApi.getPengirimanById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Data order pengiriman tidak ditemukan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat detail order pengiriman"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun createPengiriman(request: CreatePengirimanRequestDto): Result<PengirimanDto> {
        return try {
            val response = pengirimanApi.createPengiriman(request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal membuat order pengiriman"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal membuat order pengiriman"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updatePengiriman(id: Int, request: UpdatePengirimanRequestDto): Result<PengirimanDto> {
        return try {
            val response = pengirimanApi.updatePengiriman(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui order pengiriman"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui order pengiriman"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updateStatusPengiriman(id: Int, statusPengiriman: String): Result<PengirimanDto> {
        return try {
            val response = pengirimanApi.updateStatusPengiriman(
                id = id,
                request = UpdateStatusPengirimanRequestDto(statusPengiriman = statusPengiriman)
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui status pengiriman"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui status pengiriman"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun deletePengiriman(id: Int): Result<String> {
        return try {
            val response = pengirimanApi.deletePengiriman(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal menghapus order pengiriman"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal menghapus order pengiriman"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }
}
