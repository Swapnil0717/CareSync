package com.example.caresync.network

import com.example.caresync.model.UserResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/google")
    suspend fun googleLogin(
        @Body body: Map<String, String>
    ): Response<AuthResponse>

    @GET("auth/me")
    suspend fun getMe(): Response<UserResponse>

    @PUT("auth/update-profile")
    suspend fun updateProfile(
        @Body body: Map<String, String>
    ): Response<UserResponse>
}
