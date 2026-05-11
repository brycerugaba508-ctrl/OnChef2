package com.example.onchef

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.onchef.models.Recipe
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONArray

class RecipeListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecipeAdapter
    private val recipes = mutableListOf<Recipe>()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_list)

        sessionManager = SessionManager(this)
        
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_recipes
        
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    startActivity(Intent(this, DashboardActivity::class.java))
                    false
                }
                R.id.nav_recipes -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }

        recyclerView = findViewById(R.id.rv_recipes)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = RecipeAdapter(recipes)
        recyclerView.adapter = adapter

        fetchRecipes()
    }

    private fun fetchRecipes() {
        val queue = Volley.newRequestQueue(this)
        val accessToken = sessionManager.getAccessToken()

        val jsonArrayRequest = object : JsonArrayRequest(
            Method.GET, Constants.RECIPES_URL, null,
            { response ->
                parseRecipes(response)
            },
            { error ->
                Log.e("API Error", "Error: ${error.message}")
                Toast.makeText(this, "Failed to load recipes", Toast.LENGTH_SHORT).show()
            }) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                accessToken?.let {
                    headers["Authorization"] = "Bearer $it"
                }
                return headers
            }
        }

        queue.add(jsonArrayRequest)
    }

    private fun parseRecipes(response: JSONArray) {
        recipes.clear()
        for (i in 0 until response.length()) {
            val obj = response.getJSONObject(i)
            val recipe = Recipe(
                id = obj.getInt("id"),
                name = obj.getString("name"),
                description = obj.getString("description"),
                ingredients = obj.getString("ingredients"),
                instructions = obj.getString("instructions"),
                calories = obj.getInt("calories"),
                protein = obj.getDouble("protein"),
                carbs = obj.getDouble("carbs"),
                fat = obj.getDouble("fat"),
                category = obj.getString("category"),
                preparation_time = obj.getInt("preparation_time"),
                cooking_time = obj.getInt("cooking_time"),
                servings = obj.getInt("servings")
            )
            recipes.add(recipe)
        }
        adapter.notifyDataSetChanged()
    }
}
