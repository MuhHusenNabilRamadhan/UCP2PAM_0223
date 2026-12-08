package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.*
import retrofit2.http.*

interface ServiceApiTernak {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @GET("hewan")
    suspend fun getHewan(): HewanListResponse

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanResponse

    @POST("hewan")
    suspend fun tambahHewan(@Body body: HewanRequest): HewanResponse

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): HewanResponse

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): BasicResponse
}