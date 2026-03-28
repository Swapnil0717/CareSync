package com.example.caresync.viewmodel

import androidx.lifecycle.*
import androidx.lifecycle.viewModelScope
import com.example.caresync.network.AuthResponse
import com.example.caresync.repository.AuthRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    val loginResult = MutableLiveData<Response<AuthResponse>>()
    val updateResult = MutableLiveData<Boolean>()
    val loading = MutableLiveData<Boolean>()

    fun googleLogin(idToken: String) {
        loading.value = true

        viewModelScope.launch {
            try {
                val res = repo.googleLogin(idToken)
                loginResult.value = res
            } finally {
                loading.value = false
            }
        }
    }

    fun updateProfile(name: String, phone: String) {
        viewModelScope.launch {
            val res = repo.updateProfile(name, phone)
            updateResult.value = res.isSuccessful
        }
    }
}
