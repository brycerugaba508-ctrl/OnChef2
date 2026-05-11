package com.example.onchef

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.bumptech.glide.Glide
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import java.util.UUID

class MainActivity : AppCompatActivity() {
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var nextBtn: View
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        credentialManager = CredentialManager.create(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        emailInput = findViewById(R.id.email)
        passwordInput = findViewById(R.id.password_input)
        nextBtn = findViewById(R.id.next_btn)

        // Load female avatar from web
        val avatarImg = findViewById<android.widget.ImageView>(R.id.iv_avatar)
        Glide.with(this)
            .load("https://uxwing.com/wp-content/themes/uxwing/download/peoples-avatars-thoughts/default-avatar-profile-picture-female-icon.png")
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(avatarImg)

        // Animate the welcome avatar and message as a slide-in
        val welcomeContainer = findViewById<View>(R.id.welcome_container)
        welcomeContainer.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(1200)
            .setInterpolator(android.view.animation.OvershootInterpolator())
            .setStartDelay(300)
            .start()

        nextBtn.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email and password are required", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, PersonalInfoActivity::class.java).apply {
                    putExtra("email", email)
                    putExtra("password", password)
                }
                startActivity(intent)
            }
        }

        findViewById<View>(R.id.tv_login_link)?.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        animateEntrance()
    }

    private fun animateEntrance() {
        val views = listOf(
            findViewById<View>(R.id.welcome_container),
            findViewById<View>(R.id.login_text),
            findViewById<View>(R.id.email).parent.parent as View,
            findViewById<View>(R.id.password_input).parent.parent as View,
            nextBtn,
            findViewById<View>(R.id.google_btn).parent as View,
            findViewById<View>(R.id.tv_login_link)
        ).filterNotNull()

        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 40f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(index * 100L)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }

    private fun verifyWithGoogle() {
        val nonce = UUID.randomUUID().toString()
        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts = false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .setNonce(nonce)
            .build()

        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@MainActivity,
                    request = request,
                )
                handleSignInResult(result)
            } catch (e: GetCredentialException) {
                Log.e("Google Sign-In", "Credential Manager Error Type: ${e.javaClass.simpleName}")
                Log.e("Google Sign-In", "Credential Manager Error Message: ${e.message}")
                
                if (e is androidx.credentials.exceptions.NoCredentialException) {
                    showAddAccountDialog()
                } else {
                    val userMessage = when (e) {
                        is androidx.credentials.exceptions.GetCredentialCancellationException -> "Sign-in cancelled."
                        is androidx.credentials.exceptions.GetCredentialInterruptedException -> "Sign-in interrupted."
                        else -> "Verification failed: ${e.message ?: "Unknown error"}"
                    }
                    Toast.makeText(this@MainActivity, userMessage, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showAddAccountDialog() {
        AlertDialog.Builder(this)
            .setTitle("No Google Account Found")
            .setMessage("You don't have a Google account on this device. Would you like to add or create one now?")
            .setPositiveButton("Add Account") { _, _ ->
                val intent = Intent(Settings.ACTION_ADD_ACCOUNT).apply {
                    putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
                }
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleSignInResult(result: GetCredentialResponse) {
        val credential = result.credential
        if (credential is GoogleIdTokenCredential) {
            val email = credential.id
            val firstName = credential.givenName
            val lastName = credential.familyName
            val displayName = credential.displayName

            // Auto-advance to Personal Info with Google data immediately
            Toast.makeText(this, "Google account verified!", Toast.LENGTH_SHORT).show()
            
            val intent = Intent(this, PersonalInfoActivity::class.java).apply {
                putExtra("email", email)
                // Use a stable identifier as a placeholder password for this demo
                // In production, your backend should verify the Google ID Token instead
                putExtra("password", "google_user_${credential.id.hashCode()}")
                putExtra("firstName", firstName)
                putExtra("lastName", lastName)
                putExtra("displayName", displayName)
                putExtra("isGoogle", true)
            }
            startActivity(intent)
        }
    }
}
