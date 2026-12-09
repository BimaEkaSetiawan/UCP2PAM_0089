package com.example.ucp2.model

import com.google.gson.annotations.SerializedName

/**
 * Payload untuk endpoint POST Login.
 * Menyesuaikan model Sequelize tabel User pada backend ternak-be.
 */
data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

/**
 * Payload untuk endpoint POST Register.
 */
data class RegisterRequest(
    @SerializedName("username")
    val nama: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class UserData(
    @SerializedName("id")
    val id: String = "", // UUID in backend
    @SerializedName("username")
    val nama: String = "",
    @SerializedName("email")
    val email: String = ""
)

data class AuthDataWrapper(
    @SerializedName("token")
    val token: String? = null,
    @SerializedName("user")
    val user: UserData? = null
)

/**
 * Response fleksibel untuk endpoint Autentikasi (JWT).
 * Mendukung struktur root { "token": "...", "user": {...} } maupun nested { "data": { "token": "..." } }.
 */
data class AuthResponse(
    @SerializedName("status")
    val status: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName(value = "token", alternate = ["accessToken", "access_token"])
    val token: String? = null,
    @SerializedName("user")
    val user: UserData? = null,
    @SerializedName("data")
    val data: AuthDataWrapper? = null
) {
    fun resolveToken(): String? = token ?: data?.token
    fun resolveUser(): UserData? = user ?: data?.user
}
