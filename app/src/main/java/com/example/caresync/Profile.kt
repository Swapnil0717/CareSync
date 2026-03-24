package com.example.caresync

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.caresync.model.ProfileRequest
import com.example.caresync.network.ApiClient
import com.example.caresync.utils.TokenManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Profile : AppCompatActivity() {

    private lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        tokenManager = TokenManager(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔹 Views
        val fullName = findViewById<EditText>(R.id.full_name)
        val phone = findViewById<EditText>(R.id.phone)
        val password = findViewById<EditText>(R.id.password)
        val confirmPassword = findViewById<EditText>(R.id.confirm_button)
        val btn = findViewById<Button>(R.id.google)

        btn.setOnClickListener {

            val name = fullName.text.toString().trim()
            val phoneText = phone.text.toString().trim()
            val pass = password.text.toString().trim()
            val confirmPass = confirmPassword.text.toString().trim()

            // 🔴 VALIDATIONS
            if (name.isEmpty() || phoneText.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phoneText.length != 10) {
                Toast.makeText(this, "Enter valid phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val token = tokenManager.getToken()

            if (token == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔥 API REQUEST
            val request = ProfileRequest(name, phoneText, pass)

            ApiClient.apiService.completeProfile("Bearer $token", request)
                .enqueue(object : Callback<Void> {

                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {

                            Toast.makeText(this@Profile, "Profile Saved", Toast.LENGTH_SHORT).show()

                            // 🚀 MOVE TO OTP SCREEN
                            val intent = Intent(this@Profile, Otp::class.java)
                            intent.putExtra("phone", phoneText)
                            startActivity(intent)
                            finish()

                        } else {
                            Toast.makeText(this@Profile, "Failed to save profile", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(this@Profile, "Server error", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}