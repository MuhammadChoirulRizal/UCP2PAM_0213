package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.DeleteResponse
import com.example.ternakku.modeldata.HewanListResponse
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.HewanSingleResponse
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiTernak {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("hewan")
    suspend fun getAllHewan(): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanSingleResponse

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): HewanSingleResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body request: HewanRequest): HewanSingleResponse

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): DeleteResponse
}
