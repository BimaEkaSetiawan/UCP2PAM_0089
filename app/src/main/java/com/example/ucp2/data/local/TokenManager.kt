package com.example.ucp2.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Mengelola penyimpanan token JWT dan sesi pengguna secara lokal.
 * Token ini digunakan oleh layer Authorization (AuthInterceptor) pada setiap request CRUDS.
 */
class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "ternakku_auth_prefs"
        private const val KEY_JWT_TOKEN = "jwt_token"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
    }

    fun saveSession(token: String, name: String? = null, email: String? = null) {
        prefs.edit()
            .putString(KEY_JWT_TOKEN, token)
            .putString(KEY_USER_NAME, name ?: "Admin TernakKU")
            .putString(KEY_USER_EMAIL, email ?: "")
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_JWT_TOKEN, null)

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "Admin TernakKU") ?: "Admin TernakKU"

    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
