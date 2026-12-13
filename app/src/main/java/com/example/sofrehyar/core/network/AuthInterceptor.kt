package com.example.sofrehyar.core.network

import com.example.sofrehyar.core.datastore.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private val PUBLIC_AUTH_PATHS = setOf(
            "/auth/login",
            "/auth/register",
            "/auth/forgot-password",
            "/auth/reset-password"
        )

        fun isPublicAuthPath(encodedPath: String): Boolean =
            PUBLIC_AUTH_PATHS.any { encodedPath.endsWith(it) }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val isPublicAuth = isPublicAuthPath(path)

        val token = if (isPublicAuth) {
            null
        } else {
            runBlocking { tokenManager.tokenFlow.firstOrNull() }
        }

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")
            .header("Accept-Language", "fa")

        if (originalRequest.body != null && originalRequest.header("Content-Type") == null) {
            requestBuilder.header("Content-Type", "application/json")
        }

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        // فقط در صورتی که یک درخواست احرازشده با توکن معتبر 401 برگرداند، نشست منقضی می‌شود؛
        // خطای 401 در ورود ناموفق (/auth/login) هرگز نباید توکن را پاک کند یا خروج ایجاد کند.
        if (response.code == 401 && !isPublicAuth && !token.isNullOrBlank()) {
            runBlocking { tokenManager.clearToken() }
            SessionManager.notifySessionExpired()
        }

        return response
    }
}
