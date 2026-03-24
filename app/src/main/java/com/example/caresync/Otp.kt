package com.example.caresync

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class Otp : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private lateinit var resendToken: PhoneAuthProvider.ForceResendingToken

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        auth = FirebaseAuth.getInstance()

        val phoneNumber = intent.getStringExtra("phone") ?: ""

        val e1 = findViewById<EditText>(R.id.e1)
        val e2 = findViewById<EditText>(R.id.e2)
        val e3 = findViewById<EditText>(R.id.e3)
        val e4 = findViewById<EditText>(R.id.e4)
        val e5 = findViewById<EditText>(R.id.e5)
        val e6 = findViewById<EditText>(R.id.e6)

        val btnVerify = findViewById<Button>(R.id.google)
        val resend = findViewById<TextView>(R.id.code)

        sendOTP(phoneNumber)

        btnVerify.setOnClickListener {
            val otp = e1.text.toString() +
                    e2.text.toString() +
                    e3.text.toString() +
                    e4.text.toString() +
                    e5.text.toString() +
                    e6.text.toString()

            if (otp.length < 6) {
                Toast.makeText(this, "Enter valid OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            verifyOTP(otp)
        }

        resend.setOnClickListener {
            resendOTP(phoneNumber)
        }
    }

    private fun sendOTP(phone: String) {

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber("+91$phone")
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun resendOTP(phone: String) {

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber("+91$phone")
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .setForceResendingToken(resendToken)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOTP(code: String) {

        val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {

                    Toast.makeText(this, "Phone Verified", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, MainActivity::class.java))
                    finish()

                } else {
                    Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            signInWithCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Toast.makeText(this@Otp, "Verification Failed", Toast.LENGTH_SHORT).show()
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            this@Otp.verificationId = verificationId
            resendToken = token
            Toast.makeText(this@Otp, "OTP Sent", Toast.LENGTH_SHORT).show()
        }
    }
}