package com.example.onchef

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class PersonalInfoActivity : AppCompatActivity() {

    private lateinit var firstNameInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var usernameInput: EditText
    private lateinit var nationalityInput: AutoCompleteTextView
    private lateinit var ageInput: EditText
    private lateinit var submitBtn: Button
    private lateinit var loading: ProgressBar
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_personal_info)

        sessionManager = SessionManager(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firstNameInput = findViewById(R.id.et_first_name)
        lastNameInput = findViewById(R.id.et_last_name)
        usernameInput = findViewById(R.id.et_username)
        nationalityInput = findViewById(R.id.tv_nationality)
        ageInput = findViewById(R.id.et_age)
        submitBtn = findViewById(R.id.submit_btn)
        loading = findViewById(R.id.loading)

        val nations = resources.getStringArray(R.array.nations_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nations)
        nationalityInput.setAdapter(adapter)

        val email = intent.getStringExtra("email") ?: ""
        val password = intent.getStringExtra("password") ?: ""
        val googleFirstName = intent.getStringExtra("firstName")
        val googleLastName = intent.getStringExtra("lastName")
        val googleDisplayName = intent.getStringExtra("displayName")
        val isGoogle = intent.getBooleanExtra("isGoogle", false)

        if (isGoogle) {
            firstNameInput.setText(googleFirstName ?: "")
            lastNameInput.setText(googleLastName ?: "")
            
            // Generate a clean username: "john_doe" or "john.doe"
            val cleanName = googleDisplayName ?: "${googleFirstName ?: ""} ${googleLastName ?: ""}"
            val suggestedUsername = cleanName.trim().replace("\\s+".toRegex(), "_").lowercase()
                .ifEmpty { email.substringBefore("@") }
            
            usernameInput.setText(suggestedUsername)
            
            Toast.makeText(this, "Welcome, ${googleFirstName ?: "Chef"}! Please finish your profile.", Toast.LENGTH_LONG).show()
        }

        submitBtn.setOnClickListener {
            val firstName = firstNameInput.text.toString().trim()
            val lastName = lastNameInput.text.toString().trim()
            val username = usernameInput.text.toString().trim()
            val nationality = nationalityInput.text.toString().trim()
            val age = ageInput.text.toString().trim()

            if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || age.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            } else {
                performDjangoSignup(email, password, firstName, lastName, username, nationality, age)
            }
        }

        animateEntrance()
    }

    private fun animateEntrance() {
        val views = listOf(
            findViewById<View>(R.id.personal_info_title_view), // Need to add ID to layout
            findViewById<View>(R.id.personal_info_subtitle_view), // Need to add ID
            firstNameInput.parent.parent as View,
            lastNameInput.parent.parent as View,
            usernameInput.parent.parent as View,
            nationalityInput.parent.parent as View,
            ageInput.parent.parent as View,
            submitBtn
        ).filterNotNull()

        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 30f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(100L * index)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }

    private fun performDjangoSignup(email: String, pass: String, first: String, last: String, user: String, nation: String, age: String) {
        loading.visibility = View.VISIBLE
        val queue = Volley.newRequestQueue(this)

        val jsonBody = JSONObject()
        jsonBody.put("email", email)
        jsonBody.put("password", pass)
        jsonBody.put("password2", pass)
        jsonBody.put("first_name", first)
        jsonBody.put("last_name", last)
        jsonBody.put("username", user)
        jsonBody.put("nationality", nation)
        jsonBody.put("age", age.toIntOrNull() ?: 0)
        jsonBody.put("contacts", "") // Placeholder for optional field

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.POST, Constants.SIGNUP_URL, jsonBody,
            { response ->
                Log.i("Signup Success", "Response: $response")
                performAutoLogin(email, pass)
            },
        ) { error ->
            loading.visibility = View.GONE
            val errorMessage = if ((error is com.android.volley.NoConnectionError) || (error is com.android.volley.NetworkError)) {
                "Cannot connect to server. Please check your internet and if the Django server is running at ${Constants.BASE_URL}"
            } else if (error is com.android.volley.TimeoutError) {
                "Connection timed out. Is the server IP correct?"
            } else if (error.networkResponse?.data != null) {
                try {
                    val responseStr = String(error.networkResponse.data)
                    val errorObj = JSONObject(responseStr)
                    val sb = StringBuilder()
                    val keys = errorObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = errorObj[key]
                        sb.append("$key: $value\n")
                    }
                    if (sb.isNotEmpty()) sb.toString().trim() else responseStr
                } catch (_: Exception) {
                    String(error.networkResponse.data)
                }
            } else if (error.message != null) {
                error.message!!
            } else {
                "An error occurred"
            }

            Log.e("Signup Error", "Error Details: $errorMessage")
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
        }

        queue.add(jsonObjectRequest)
    }

    private fun performAutoLogin(email: String, pass: String) {
        val queue = Volley.newRequestQueue(this)
        val jsonBody = JSONObject()
        jsonBody.put("username", email)
        jsonBody.put("email", email)
        jsonBody.put("password", pass)

        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.POST, Constants.LOGIN_URL, jsonBody,
            { response ->
                loading.visibility = View.GONE
                val access = response.getString("access")
                val refresh = response.getString("refresh")
                sessionManager.saveTokens(access, refresh)
                
                Toast.makeText(this, "Account created and logged in! Heading to Dashboard...", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, DashboardActivity::class.java))
                finishAffinity()
            }
        ) { _ ->
            loading.visibility = View.GONE
            Toast.makeText(this, "Signup successful! Please login manually.", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }

        queue.add(jsonObjectRequest)
    }
}
