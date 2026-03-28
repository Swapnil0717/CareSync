package com.example.caresync.model

data class UserResponse(
    val user: User
)

data class User(
    val id: String,
    val email: String,
    val role: String,
    val clinicId: String?,
    val name: String?,
    val phone: String?
)
