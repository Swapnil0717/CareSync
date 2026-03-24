package com.example.caresync

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.caresync.network.ApiClient
import com.example.caresync.network.AuthResponse
import com.example.caresync.utils.TokenManager
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var tokenManager: TokenManager

    companion object {
        const val RC_SIGN_IN = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        tokenManager = TokenManager(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔥 GOOGLE CONFIG
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken("55102257680-is7jr9edj5271l0mkqd159f6tcist8fp.apps.googleusercontent.com") //  PUT YOUR CLIENT ID HERE
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val continuebtn = findViewById<Button>(R.id.google)

        continuebtn.setOnClickListener {
            signInWithGoogle()
        }
    }

    // 🔹 Start Google Sign-In
    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    // 🔹 Handle Result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)

            try {
                val account = task.getResult(ApiException::class.java)

                val idToken = account.idToken

                if (idToken != null) {
                    sendTokenToBackend(idToken)
                } else {
                    Toast.makeText(this, "Token is null", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Toast.makeText(this, "Google Sign-In Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 🔥 SEND TOKEN TO BACKEND
    private fun sendTokenToBackend(idToken: String) {

        val body = mapOf("idToken" to idToken)

        ApiClient.apiService.googleLogin(body)
            .enqueue(object : Callback<AuthResponse> {

                override fun onResponse(
                    call: Call<AuthResponse>,
                    response: Response<AuthResponse>
                ) {
                    if (response.isSuccessful) {

                        val token = response.body()?.accessToken

                        if (token != null) {
                            tokenManager.saveToken(token)

                            Toast.makeText(this@MainActivity, "Login Success", Toast.LENGTH_SHORT).show()

                            // 🚀 GO TO NEXT SCREEN
                            startActivity(Intent(this@MainActivity, Profile::class.java))
                            finish()
                        }

                    } else {
                        Toast.makeText(this@MainActivity, "Backend Error", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "Server Error", Toast.LENGTH_SHORT).show()
                }
            })
    }
}