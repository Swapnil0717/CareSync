package com.example.caresync.network

import com.example.caresync.model.ProfileRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    @POST("auth/google")
    fun googleLogin(@Body body: Map<String, String>): Call<AuthResponse>

    @POST("auth/complete-profile")
    fun completeProfile(
        @Header("Authorization") token: String,
        @Body body: ProfileRequest
    ): Call<Void>
}