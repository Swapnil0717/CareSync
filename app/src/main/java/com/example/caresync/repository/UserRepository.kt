package com.example.caresync.repository

import com.example.caresync.model.UserResponse
import com.example.caresync.network.ApiService
import retrofit2.Response

class UserRepository(private val api: ApiService) {

    suspend fun getProfile(): Response<UserResponse> {
        return api.getMe()
    }
}
