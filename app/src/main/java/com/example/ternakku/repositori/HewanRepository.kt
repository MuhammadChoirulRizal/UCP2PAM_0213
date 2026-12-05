package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.ApiErrorParser
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest

interface HewanRepository {
    suspend fun getAllHewan(): Result<List<Hewan>>
    suspend fun getHewanById(id: Int): Result<Hewan>
    suspend fun createHewan(request: HewanRequest): Result<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class NetworkHewanRepository(
    private val apiService: ServiceApiTernak
) : HewanRepository {

    private suspend inline fun <T> safeCall(crossinline block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (t: Throwable) {
            Result.failure(Exception(ApiErrorParser.toUserMessage(t), t))
        }
    }

    override suspend fun getAllHewan(): Result<List<Hewan>> = safeCall {
        val response = apiService.getAllHewan()
        if (!response.success) throw Exception(response.message)
        response.data
    }

    override suspend fun getHewanById(id: Int): Result<Hewan> = safeCall {
        val response = apiService.getHewanById(id)
        if (!response.success) throw Exception(response.message)
        response.data ?: throw Exception("Data hewan tidak ditemukan")
    }

    override suspend fun createHewan(request: HewanRequest): Result<Hewan> = safeCall {
        val response = apiService.createHewan(request)
        if (!response.success) throw Exception(response.message)
        response.data ?: throw Exception("Gagal menyimpan data hewan")
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> = safeCall {
        val response = apiService.updateHewan(id, request)
        if (!response.success) throw Exception(response.message)
        response.data ?: throw Exception("Gagal memperbarui data hewan")
    }

    override suspend fun deleteHewan(id: Int): Result<String> = safeCall {
        val response = apiService.deleteHewan(id)
        if (!response.success) throw Exception(response.message)
        response.message.ifBlank { "Data hewan berhasil dihapus" }
    }
}
