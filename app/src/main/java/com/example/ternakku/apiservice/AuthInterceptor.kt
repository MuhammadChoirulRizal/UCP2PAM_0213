package com.example.ternakku.apiservice

import com.example.ternakku.repositori.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp interceptor that:
 * 1. Rewrites the request scheme/host/port/base path dynamically from SessionManager.
 * 2. Injects the JWT Bearer token header on protected endpoints.
 * 3. Triggers session expiration when protected endpoints reject the token (401/403).
 */
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = sessionManager.getBaseUrl().toHttpUrlOrNull()

        val updatedUrl = if (configuredBase != null) {
            val defaultPrefix = "/api/v1/"
            val currentPath = original.url.encodedPath
            val relativePath = if (currentPath.startsWith(defaultPrefix)) {
                currentPath.removePrefix(defaultPrefix)
            } else {
                currentPath.trimStart('/')
            }
            configuredBase.newBuilder()
                .addPathSegments(relativePath)
                .encodedQuery(original.url.encodedQuery)
                .build()
        } else {
            original.url
        }

        val isAuthRoute = updatedUrl.encodedPath.contains("/auth/")
        val requestBuilder = original.newBuilder().url(updatedUrl)

        if (!isAuthRoute) {
            sessionManager.getToken()?.let { token ->
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(requestBuilder.build())

        if (!isAuthRoute && (response.code == 401 || response.code == 403)) {
            sessionManager.expireSession(
                if (response.code == 401) {
                    "Akses ditolak: token tidak ditemukan atau tidak valid"
                } else {
                    "Sesi JWT telah kadaluarsa, silakan login kembali"
                }
            )
        }

        return response
    }
}
