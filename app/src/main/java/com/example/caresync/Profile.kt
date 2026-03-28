package com.example.caresync

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class Profile : AppCompatActivity() {

    private lateinit var fullName: EditText
    private lateinit var phone: EditText
    private lateinit var password: EditText
    private lateinit var confirmPassword: EditText
    private lateinit var nextBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        fullName = findViewById(R.id.full_name)
        phone = findViewById(R.id.phone)
        password = findViewById(R.id.password)
        confirmPassword = findViewById(R.id.confirm_button)
        nextBtn = findViewById(R.id.google)

        nextBtn.setOnClickListener {
            validateAndProceed()
        }
    }

    private fun validateAndProceed() {

        val name = fullName.text.toString().trim()
        val phoneNumber = phone.text.toString().trim()
        val pass = password.text.toString().trim()
        val confirmPass = confirmPassword.text.toString().trim()

        if (name.isEmpty()) {
            fullName.error = "Enter full name"
            return
        }

        if (phoneNumber.length != 10) {
            phone.error = "Enter valid phone"
            return
        }

        if (pass.length < 6) {
            password.error = "Min 6 characters"
            return
        }

        if (pass != confirmPass) {
            confirmPassword.error = "Passwords do not match"
            return
        }

        // 🔥 MOVE TO OTP SCREEN
        val intent = Intent(this, Otp::class.java)
        intent.putExtra("name", name)
        intent.putExtra("phone", phoneNumber)

        startActivity(intent)
    }
}
