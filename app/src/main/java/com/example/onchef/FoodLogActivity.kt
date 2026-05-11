package com.example.onchef

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.onchef.models.FoodLog
import org.json.JSONArray

class FoodLogActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FoodLogAdapter
    private val foodLogs = mutableListOf<FoodLog>()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_food_log)

        sessionManager = SessionManager(this)
        recyclerView = findViewById(R.id.rv_food_logs)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = FoodLogAdapter(foodLogs)
        recyclerView.adapter = adapter

        fetchFoodLogs()
    }

    private fun fetchFoodLogs() {
        val queue = Volley.newRequestQueue(this)
        val accessToken = sessionManager.getAccessToken()
        val url = Constants.FOOD_LOGS_URL

        val jsonArrayRequest = object : JsonArrayRequest(
            Method.GET, url, null,
            { response ->
                parseFoodLogs(response)
            },
            { error ->
                Log.e("API Error", "Error: ${error.message}")
                Toast.makeText(this, "Failed to load food logs", Toast.LENGTH_SHORT).show()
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

    private fun parseFoodLogs(response: JSONArray) {
        foodLogs.clear()
        for (i in 0 until response.length()) {
            val obj = response.getJSONObject(i)
            foodLogs.add(FoodLog(
                id = obj.getInt("id"),
                food_name = obj.getString("food_name"),
                meal_type = obj.getString("meal_type"),
                calories = obj.getInt("calories"),
                protein = obj.getDouble("protein"),
                carbs = obj.getDouble("carbs"),
                fat = obj.getDouble("fat"),
                date = obj.getString("date"),
                time = obj.getString("time")
            ))
        }
        adapter.notifyDataSetChanged()
    }

    inner class FoodLogAdapter(private val items: List<FoodLog>) : RecyclerView.Adapter<FoodLogAdapter.ViewHolder>() {
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val nameTv: TextView = view.findViewById(R.id.tv_food_name)
            val mealTv: TextView = view.findViewById(R.id.tv_meal_type)
            val calTv: TextView = view.findViewById(R.id.tv_calories)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_food_log, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.nameTv.text = item.food_name
            holder.mealTv.text = item.meal_type.replaceFirstChar { it.uppercase() }
            holder.calTv.text = "${item.calories} kcal"
        }

        override fun getItemCount() = items.size
    }
}
