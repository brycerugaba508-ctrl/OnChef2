package com.example.onchef

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.onchef.databinding.ActivityLoginBinding
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)
        credentialManager = CredentialManager.create(this)

        /* Set up click listener for login button */
        binding.loginBtn.setOnClickListener {
            val email = binding.usernameInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            } else {
                performDjangoLogin(email, password)
            }
        }

        binding.googleLoginBtn.setOnClickListener {
            signInWithGoogle()
        }

        binding.tvSignupLink.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        animateEntrance()
    }

    private fun signInWithGoogle() {
        val nonce = UUID.randomUUID().toString()
        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .setNonce(nonce)
            .build()

        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@LoginActivity,
                    request = request,
                )
                handleGoogleSignInResult(result)
            } catch (e: GetCredentialException) {
                Log.e("Login Error", "Google Auth Failed: ${e.message}")
                Toast.makeText(this@LoginActivity, "Google Sign-In failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleGoogleSignInResult(result: GetCredentialResponse) {
        val credential = result.credential
        if (credential is GoogleIdTokenCredential) {
            val email = credential.id
            // In a real app, you'd send this token to your Django backend to verify/login
            // For now, we simulate success if the email exists or redirect to signup
            Toast.makeText(this, "Verified as $email", Toast.LENGTH_SHORT).show()
            
            // Navigate to Dashboard (assuming user exists)
            // Ideally, your backend handles this verification and returns JWT tokens
            performDjangoLogin(email, "google_user_${email.hashCode()}")
        }
    }

    private fun animateEntrance() {
        val views = listOf(
            binding.ivLogo,
            binding.loginText,
            binding.tvLoginSubtitle,
            binding.tilUsername,
            binding.tilPassword,
            binding.loginBtn,
            binding.googleLoginBtn,
            binding.tvSignupLink
        )
        
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 40f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(100L * index)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }

    private fun performDjangoLogin(email: String, pass: String) {
        binding.loading.visibility = View.VISIBLE
        val queue = Volley.newRequestQueue(this)

        val jsonBody = JSONObject()
        // SimpleJWT often expects 'username' even if USERNAME_FIELD is email
        jsonBody.put("username", email) 
        jsonBody.put("email", email)
        jsonBody.put("password", pass)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.POST, Constants.LOGIN_URL, jsonBody,
            { response ->
                binding.loading.visibility = View.GONE
                val access = response.getString("access")
                val refresh = response.getString("refresh")
                
                sessionManager.saveTokens(access, refresh)
                
                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                
                // Navigate to Dashboard
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
                finish()
            },
            { error ->
                binding.loading.visibility = View.GONE
                var errorMessage = "Login failed"

                if ((error is com.android.volley.NoConnectionError) || (error is com.android.volley.NetworkError)) {
                    errorMessage = "Network error. Ensure Django server is running at ${Constants.BASE_URL}"
                } else if (error is com.android.volley.TimeoutError) {
                    errorMessage = "Timeout. Check your connection or server IP."
                } else if (error.networkResponse?.data != null) {
                    try {
                        val responseStr = String(error.networkResponse.data)
                        val errorObj = JSONObject(responseStr)
                        val detail = errorObj.optString("detail", responseStr)
                        errorMessage = detail
                    } catch (_: Exception) {
                        errorMessage = String(error.networkResponse.data)
                    }
                }

                Log.e("Login Error", "Error Details: $errorMessage")
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            })

        queue.add(jsonObjectRequest)
    }
}
