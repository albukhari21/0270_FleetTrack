package com.example.fleettrack.data.repository

import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.api.ServisApi
import com.example.fleettrack.data.remote.dto.CreateServisRequestDto
import com.example.fleettrack.data.remote.dto.ServisDto
import com.example.fleettrack.data.remote.dto.UpdateServisRequestDto
import com.example.fleettrack.data.remote.dto.UpdateStatusServisRequestDto

class ServisRepository(
    private val servisApi: ServisApi
) {

    suspend fun getAllServis(
        search: String? = null,
        status: String? = null
    ): Result<List<ServisDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.trim()?.takeIf { it.isNotEmpty() }
            val response = servisApi.getAllServis(
                search = cleanSearch,
                status = cleanStatus
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.data.orEmpty())
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memuat jadwal servis"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat jadwal servis"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun getServisById(id: Int): Result<ServisDto> {
        return try {
            val response = servisApi.getServisById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Jadwal servis tidak ditemukan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat detail jadwal servis"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun createServis(request: CreateServisRequestDto): Result<ServisDto> {
        return try {
            val response = servisApi.createServis(request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal membuat jadwal servis"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal membuat jadwal servis"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updateServis(id: Int, request: UpdateServisRequestDto): Result<ServisDto> {
        return try {
            val response = servisApi.updateServis(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui jadwal servis"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui jadwal servis"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updateStatusServis(id: Int, statusServis: String): Result<ServisDto> {
        return try {
            val response = servisApi.updateStatusServis(
                id = id,
                request = UpdateStatusServisRequestDto(statusServis = statusServis)
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui status servis"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui status servis"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun deleteServis(id: Int): Result<String> {
        return try {
            val response = servisApi.deleteServis(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal menghapus jadwal servis"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal menghapus jadwal servis"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }
}
