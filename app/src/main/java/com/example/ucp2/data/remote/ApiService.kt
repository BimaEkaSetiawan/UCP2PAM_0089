package com.example.ucp2.data.remote

import com.example.ucp2.model.AuthResponse
import com.example.ucp2.model.KatalogListResponse
import com.example.ucp2.model.KatalogRequest
import com.example.ucp2.model.KatalogSingleResponse
import com.example.ucp2.model.LoginRequest
import com.example.ucp2.model.MessageResponse
import com.example.ucp2.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Kontrak RESTful API TernakKU (Node.js/Express + Sequelize + JWT Middleware).
 * Catatan: Sesuaikan path prefix (misal "api/auth/login" vs "auth/login") dengan dokumentasi Postman.
 */
interface ApiService {

    // ================= AUTENTIKASI =================
    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    // ================= CRUDS KATALOG TERNAK =================
    // Baca Semua Data + Pencarian
    @GET("api/v1/hewan")
    suspend fun getAllKatalog(
        @Query("search") search: String? = null
    ): Response<KatalogListResponse>

    // Baca Detail berdasarkan ID
    @GET("api/v1/hewan/{id}")
    suspend fun getKatalogById(
        @Path("id") id: Int
    ): Response<KatalogSingleResponse>

    // Tambah Katalog
    @POST("api/v1/hewan")
    suspend fun createKatalog(
        @Body request: KatalogRequest
    ): Response<KatalogSingleResponse>

    // Ubah Katalog
    @PUT("api/v1/hewan/{id}")
    suspend fun updateKatalog(
        @Path("id") id: Int,
        @Body request: KatalogRequest
    ): Response<KatalogSingleResponse>

    // Hapus Katalog
    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteKatalog(
        @Path("id") id: Int
    ): Response<MessageResponse>
}
