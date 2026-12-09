package com.example.ucp2.data.repository

import com.google.gson.Gson
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.model.AuthResponse
import com.example.ucp2.model.LoginRequest
import com.example.ucp2.model.MessageResponse
import com.example.ucp2.model.RegisterRequest
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.resolveToken()
                if (!token.isNullOrBlank()) {
                    val user = body.resolveUser()
                    tokenManager.saveSession(
                        token = token,
                        name = user?.nama,
                        email = user?.email ?: email.trim()
                    )
                    Result.success(body)
                } else {
                    Result.failure(Exception("Token JWT tidak ditemukan pada response server."))
                }
            } else {
                Result.failure(Exception(parseHttpError(response, "Login gagal. Periksa email dan password.")))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend ternak-be berjalan."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat login."))
        }
    }

    suspend fun register(nama: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(nama.trim(), email.trim(), password))
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Registrasi berhasil! Silakan login."
                Result.success(msg)
            } else {
                Result.failure(Exception(parseHttpError(response, "Registrasi gagal.")))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server backend."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan saat registrasi."))
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getUserName(): String = tokenManager.getUserName()

    fun logout() {
        tokenManager.clearSession()
    }

    private fun <T> parseHttpError(response: Response<T>, fallback: String): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val parsed = Gson().fromJson(errorJson, MessageResponse::class.java)
                parsed?.message ?: "$fallback (HTTP ${response.code()})"
            } else {
                "$fallback (HTTP ${response.code()})"
            }
        } catch (_: Exception) {
            "$fallback (HTTP ${response.code()})"
        }
    }
}
