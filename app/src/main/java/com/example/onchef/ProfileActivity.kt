package com.example.onchef

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.view.animation.LinearInterpolator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import org.json.JSONObject

class ProfileActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        sessionManager = SessionManager(this)
        
        startGlitterAnimation()
        
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_profile
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                    false
                }
                R.id.nav_recipes -> {
                    startActivity(Intent(this, RecipeListActivity::class.java))
                    false
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
        
        fetchProfile()
    }

    private fun fetchProfile() {
        val queue = Volley.newRequestQueue(this)
        val accessToken = sessionManager.getAccessToken()
        val url = Constants.PROFILE_URL

        val jsonObjectRequest = object : JsonObjectRequest(
            Method.GET, url, null,
            { response ->
                updateUI(response)
            },
            { error ->
                Log.e("API Error", "Error: ${error.message}")
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                accessToken?.let {
                    headers["Authorization"] = "Bearer $it"
                }
                return headers
            }
        }
        queue.add(jsonObjectRequest)
    }

    private fun updateUI(response: JSONObject) {
        findViewById<TextView>(R.id.tv_full_name).text = response.getString("full_name")
        findViewById<TextView>(R.id.tv_email).text = response.getString("email")
        findViewById<TextView>(R.id.tv_points).text = response.getInt("stellar_points").toString()
        findViewById<TextView>(R.id.tv_level).text = "Level ${response.getInt("level")}"
        findViewById<TextView>(R.id.tv_age).text = "Age: ${response.optInt("age", 0)}"
        findViewById<TextView>(R.id.tv_nationality).text = "Nationality: ${response.optString("nationality", "N/A")}"
    }

    private fun startGlitterAnimation() {
        val shineView = findViewById<android.view.View>(R.id.glitter_shine)
        
        // Use a post to ensure we have the screen width
        shineView.post {
            val screenWidth = resources.displayMetrics.widthPixels.toFloat()
            
            val animator = ObjectAnimator.ofFloat(
                shineView, 
                "translationX", 
                -300f, 
                screenWidth + 600f
            )
            
            animator.duration = 3000
            animator.repeatCount = ValueAnimator.INFINITE
            animator.repeatMode = ValueAnimator.RESTART
            animator.interpolator = LinearInterpolator()
            animator.startDelay = 1000
            animator.start()
        }
    }
}
