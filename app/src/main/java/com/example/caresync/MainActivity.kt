package com.example.caresync

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.caresync.network.ApiClient
import com.example.caresync.repository.AuthRepository
import com.example.caresync.utils.TokenManager
import com.example.caresync.viewmodel.AuthViewModel
import com.example.caresync.viewmodel.ViewModelFactory
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException

class MainActivity : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var tokenManager: TokenManager
    private lateinit var viewModel: AuthViewModel

    private lateinit var googleBtn: Button
    private lateinit var progressBar: ProgressBar

    companion object {
        private const val TAG = "AUTH_DEBUG"
    }

    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

            try {
                val account = task.getResult(ApiException::class.java)
                account.idToken?.let {
                    viewModel.googleLogin(it)
                } ?: showError("Token Error")

            } catch (e: ApiException) {
                Log.e(TAG, "Google Sign-In Error", e)
                showError("Google Sign-In Failed")
            }

        } else {
            showError("Sign-In Cancelled")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tokenManager = TokenManager(this)

        // ✅ If already logged in → go to Profile (first-time flow)
        if (!tokenManager.getToken().isNullOrEmpty()) {
            startActivity(Intent(this, Profile::class.java))
            finish()
            return
        }

        googleBtn = findViewById(R.id.google)
        progressBar = findViewById(R.id.progressBar)

        val api = ApiClient.getClient(tokenManager)
        val repository = AuthRepository(api)

        viewModel = ViewModelProvider(
            this,
            ViewModelFactory(repository)
        )[AuthViewModel::class.java]

        setupGoogleSignIn()
        observeViewModel()

        googleBtn.setOnClickListener {
            startGoogleSignIn()
        }
    }

    private fun observeViewModel() {

        viewModel.loading.observe(this) {
            setLoading(it)
        }

        viewModel.loginResult.observe(this) { response ->

            if (response != null && response.isSuccessful && response.body() != null) {

                val token = response.body()!!.accessToken
                tokenManager.saveToken(token)

                navigateToProfile()

            } else {
                showError("Login failed")
            }
        }
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(Constants.GOOGLE_CLIENT_ID)
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun startGoogleSignIn() {
        launcher.launch(googleSignInClient.signInIntent)
    }

    private fun navigateToProfile() {
        Toast.makeText(this, "Login Successful ✅", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, Profile::class.java))
        finish()
    }

    private fun setLoading(isLoading: Boolean) {
        googleBtn.isEnabled = !isLoading
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
