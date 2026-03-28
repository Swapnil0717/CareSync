package com.example.caresync.repository

import com.example.caresync.network.ApiService
import com.example.caresync.network.AuthResponse
import retrofit2.Response

class AuthRepository(private val api: ApiService) {

    suspend fun googleLogin(idToken: String): Response<AuthResponse> {
        return api.googleLogin(mapOf("idToken" to idToken))
    }

    suspend fun updateProfile(name: String, phone: String) =
        api.updateProfile(mapOf("name" to name, "phone" to phone))
}
