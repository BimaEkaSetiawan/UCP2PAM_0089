package com.example.ucp2.data.repository

import com.google.gson.Gson
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.model.Katalog
import com.example.ucp2.model.KatalogRequest
import com.example.ucp2.model.MessageResponse
import retrofit2.Response
import java.io.IOException

class UnauthorizedException(message: String) : Exception(message)

class KatalogRepository(
    private val apiService: ApiService
) {

    suspend fun getAllKatalog(search: String? = null): Result<List<Katalog>> {
        return try {
            val query = search?.takeIf { it.isNotBlank() }
            val response = apiService.getAllKatalog(query)
            if (response.isSuccessful) {
                val list = response.body()?.data ?: emptyList()
                Result.success(list)
            } else {
                Result.failure(mapHttpException(response, "Gagal memuat katalog ternak"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Koneksi ke server terputus. Cek status backend Node.js."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getKatalogById(id: Int): Result<Katalog> {
        return try {
            val response = apiService.getKatalogById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) {
                    Result.success(item)
                } else {
                    Result.failure(Exception("Data hewan tidak ditemukan."))
                }
            } else {
                Result.failure(mapHttpException(response, "Gagal mengambil detail hewan"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Koneksi ke server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createKatalog(request: KatalogRequest): Result<String> {
        return try {
            val response = apiService.createKatalog(request)
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Data ternak berhasil ditambahkan"
                Result.success(msg)
            } else {
                Result.failure(mapHttpException(response, "Gagal menambahkan data ternak"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Koneksi ke server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateKatalog(id: Int, request: KatalogRequest): Result<String> {
        return try {
            val response = apiService.updateKatalog(id, request)
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Data ternak berhasil diperbarui"
                Result.success(msg)
            } else {
                Result.failure(mapHttpException(response, "Gagal memperbarui data ternak"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Koneksi ke server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteKatalog(id: Int): Result<String> {
        return try {
            val response = apiService.deleteKatalog(id)
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Data ternak berhasil dihapus"
                Result.success(msg)
            } else {
                Result.failure(mapHttpException(response, "Gagal menghapus data ternak"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Koneksi ke server terputus."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun <T> mapHttpException(response: Response<T>, defaultMsg: String): Exception {
        val code = response.code()
        val serverMsg = try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                Gson().fromJson(raw, MessageResponse::class.java)?.message
            } else null
        } catch (_: Exception) {
            null
        }

        if (code == 401 || code == 403) {
            return UnauthorizedException(serverMsg ?: "Sesi berakhir atau token tidak valid. Silakan login kembali.")
        }

        return Exception(serverMsg ?: "$defaultMsg (HTTP $code)")
    }
}
