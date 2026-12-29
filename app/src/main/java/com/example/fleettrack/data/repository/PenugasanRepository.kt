package com.example.fleettrack.data.repository

import com.example.fleettrack.data.remote.ApiErrorUtils
import com.example.fleettrack.data.remote.api.PenugasanApi
import com.example.fleettrack.data.remote.dto.CreatePenugasanRequestDto
import com.example.fleettrack.data.remote.dto.DriverOptionDto
import com.example.fleettrack.data.remote.dto.PenugasanDto
import com.example.fleettrack.data.remote.dto.UpdatePenugasanRequestDto
import com.example.fleettrack.data.remote.dto.UpdateStatusTugasRequestDto

class PenugasanRepository(
    private val penugasanApi: PenugasanApi
) {

    suspend fun getAllPenugasan(
        search: String? = null,
        status: String? = null
    ): Result<List<PenugasanDto>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.trim()?.takeIf { it.isNotEmpty() }
            val response = penugasanApi.getAllPenugasan(
                search = cleanSearch,
                status = cleanStatus
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.data.orEmpty())
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memuat daftar penugasan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat daftar penugasan"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun getPenugasanById(id: Int): Result<PenugasanDto> {
        return try {
            val response = penugasanApi.getPenugasanById(id)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Data penugasan tidak ditemukan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat detail penugasan"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun createPenugasan(request: CreatePenugasanRequestDto): Result<PenugasanDto> {
        return try {
            val response = penugasanApi.createPenugasan(request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal membuat penugasan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal membuat penugasan"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updatePenugasan(id: Int, request: UpdatePenugasanRequestDto): Result<PenugasanDto> {
        return try {
            val response = penugasanApi.updatePenugasan(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui penugasan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui penugasan"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun updateStatusTugas(id: Int, statusTugas: String): Result<PenugasanDto> {
        return try {
            val response = penugasanApi.updateStatusTugas(
                id = id,
                request = UpdateStatusTugasRequestDto(statusTugas = statusTugas)
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                if (body?.status == "success" && data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memperbarui status tugas"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memperbarui status tugas"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun deletePenugasan(id: Int): Result<String> {
        return try {
            val response = penugasanApi.deletePenugasan(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal menghapus penugasan"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal menghapus penugasan"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }

    suspend fun getDrivers(): Result<List<DriverOptionDto>> {
        return try {
            val response = penugasanApi.getDrivers()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    Result.success(body.data.orEmpty())
                } else {
                    Result.failure(Exception(body?.message ?: "Gagal memuat daftar driver"))
                }
            } else {
                Result.failure(
                    Exception(ApiErrorUtils.parseErrorMessage(response, "Gagal memuat daftar driver"))
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}")
            )
        }
    }
}
