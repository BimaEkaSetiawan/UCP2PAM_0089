package com.example.ucp2.data.remote

import com.example.ucp2.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Layer Keamanan 2 (Authorization):
 * Secara otomatis menyisipkan header `Authorization: Bearer <JWT_TOKEN>`
 * pada setiap request HTTP yang membutuhkan validasi middleware di backend Express.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenManager.getToken()

        val newRequest = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Accept", "application/json")
                .build()
        } else {
            originalRequest.newBuilder()
                .addHeader("Accept", "application/json")
                .build()
        }

        return chain.proceed(newRequest)
    }
}
