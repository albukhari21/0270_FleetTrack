package com.example.fleettrack.data.remote.api

import com.example.fleettrack.data.remote.ApiResponse
import com.example.fleettrack.data.remote.dto.BiayaDto
import com.example.fleettrack.data.remote.dto.BiayaListResponseDto
import com.example.fleettrack.data.remote.dto.DeleteIdDto
import com.example.fleettrack.data.remote.dto.UpdateBiayaDriverRequestDto
import com.example.fleettrack.data.remote.dto.VerifikasiBiayaRequestDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface BiayaApi {

    @GET("biaya")
    suspend fun getAllBiaya(
        @Query("search") search: String? = null,
        @Query("kategori") kategori: String? = null,
        @Query("status") status: String? = null,
        @Query("penugasan_id") penugasanId: Int? = null
    ): Response<ApiResponse<BiayaListResponseDto>>

    @GET("biaya/{id}")
    suspend fun getBiayaById(
        @Path("id") id: Int
    ): Response<ApiResponse<BiayaDto>>

    @Multipart
    @POST("biaya")
    suspend fun createBiayaMultipart(
        @Part("penugasan_id") penugasanId: RequestBody,
        @Part("kategori_biaya") kategoriBiaya: RequestBody,
        @Part("nominal") nominal: RequestBody,
        @Part("lokasi_transaksi") lokasiTransaksi: RequestBody,
        @Part("tanggal_transaksi") tanggalTransaksi: RequestBody? = null,
        @Part("keterangan") keterangan: RequestBody? = null,
        @Part fotoStruk: MultipartBody.Part? = null
    ): Response<ApiResponse<BiayaDto>>

    @PUT("biaya/{id}")
    suspend fun updateBiayaByDriver(
        @Path("id") id: Int,
        @Body request: UpdateBiayaDriverRequestDto
    ): Response<ApiResponse<BiayaDto>>

    @PUT("biaya/{id}")
    suspend fun verifikasiBiayaByDispatcher(
        @Path("id") id: Int,
        @Body request: VerifikasiBiayaRequestDto
    ): Response<ApiResponse<BiayaDto>>

    @DELETE("biaya/{id}")
    suspend fun deleteBiaya(
        @Path("id") id: Int
    ): Response<ApiResponse<DeleteIdDto>>
}
