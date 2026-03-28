package com.example.caresync.viewmodel

import androidx.lifecycle.*
import androidx.lifecycle.viewModelScope
import com.example.caresync.model.UserResponse
import com.example.caresync.repository.UserRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class ProfileViewModel(private val repository: UserRepository) : ViewModel() {

    private val _userData = MutableLiveData<Response<UserResponse>>()
    val userData: LiveData<Response<UserResponse>> = _userData

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun fetchProfile() {
        _loading.value = true

        viewModelScope.launch {
            try {
                val response = repository.getProfile()
                _userData.value = response
            } catch (e: Exception) {
                _userData.value = null
            } finally {
                _loading.value = false
            }
        }
    }
}
