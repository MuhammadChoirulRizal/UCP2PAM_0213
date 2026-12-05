package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

@Serializable
data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

@Serializable
data class BackendErrorBody(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

class UnauthorizedException(message: String) : Exception(message)

object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parseErrorBody(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        return runCatching {
            val body = json.decodeFromString<BackendErrorBody>(rawBody)
            when {
                !body.message.isNullOrBlank() -> body.message
                !body.errors.isNullOrEmpty() -> body.errors.mapNotNull { it.msg }.joinToString("\n")
                else -> null
            }
        }.getOrNull()
    }

    fun toUserMessage(throwable: Throwable): String {
        return when (throwable) {
            is UnauthorizedException -> throwable.message ?: "Sesi berakhir, silakan login kembali"
            is HttpException -> {
                val raw = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
                val parsed = parseErrorBody(raw)
                if (!parsed.isNullOrBlank()) {
                    parsed
                } else {
                    when (throwable.code()) {
                        400 -> "Permintaan tidak valid (400)"
                        401 -> "Autentikasi gagal atau token tidak ditemukan (401)"
                        403 -> "Token tidak valid atau kadaluarsa (403)"
                        404 -> "Data tidak ditemukan (404)"
                        500 -> "Terjadi kesalahan pada server (500)"
                        else -> "Terjadi kesalahan HTTP ${throwable.code()}"
                    }
                }
            }
            is SocketTimeoutException -> "Koneksi ke server timeout. Pastikan backend berjalan."
            is ConnectException, is UnknownHostException ->
                "Tidak dapat terhubung ke server TernakKU. Periksa URL server & koneksi."
            is IOException -> "Gangguan jaringan: ${throwable.localizedMessage ?: "Coba lagi"}"
            else -> throwable.message ?: "Terjadi kesalahan tak terduga"
        }
    }
}
