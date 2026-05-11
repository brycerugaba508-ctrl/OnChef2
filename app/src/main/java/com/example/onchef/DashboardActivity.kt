package com.example.onchef

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

class DashboardActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        sessionManager = SessionManager(this)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_dashboard
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> true
                R.id.nav_recipes -> {
                    startActivity(Intent(this, RecipeListActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }

        findViewById<MaterialCardView>(R.id.card_recipes).setOnClickListener {
            it.animateClick {
                startActivity(Intent(this, RecipeListActivity::class.java))
            }
        }

        findViewById<MaterialCardView>(R.id.card_food_logs).setOnClickListener {
            it.animateClick {
                startActivity(Intent(this, FoodLogActivity::class.java))
            }
        }

        findViewById<MaterialCardView>(R.id.card_goals).setOnClickListener {
            it.animateClick {
                startActivity(Intent(this, GoalsActivity::class.java))
            }
        }

        findViewById<MaterialCardView>(R.id.card_profile).setOnClickListener {
            it.animateClick {
                startActivity(Intent(this, ProfileActivity::class.java))
            }
        }

        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }

        animateEntrance()
    }

    private fun animateEntrance() {
        val viewsToAnimate = listOf(
            findViewById<View>(R.id.tv_dashboard_title),
            findViewById<View>(R.id.tv_dashboard_subtitle),
            findViewById<View>(R.id.card_recipes),
            findViewById<View>(R.id.card_food_logs),
            findViewById<View>(R.id.card_goals),
            findViewById<View>(R.id.card_profile)
        )

        viewsToAnimate.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 50f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(index * 100L)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }

    private fun View.animateClick(onEnd: () -> Unit) {
        this.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                this.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .withEndAction { onEnd() }
                    .start()
            }
            .start()
    }
}
