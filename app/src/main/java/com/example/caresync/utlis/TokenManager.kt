package com.example.caresync.utils

import android.content.Context

class TokenManager(context: Context) {

    private val prefs = context.getSharedPreferences("care_sync", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("TOKEN", token).apply()
    }

    fun getToken(): String? {
        return prefs.getString("TOKEN", null)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}