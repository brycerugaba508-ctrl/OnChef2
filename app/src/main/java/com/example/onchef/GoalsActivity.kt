package com.example.onchef

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.example.onchef.models.Goal
import org.json.JSONArray

class GoalsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GoalsAdapter
    private val goals = mutableListOf<Goal>()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_goals)

        sessionManager = SessionManager(this)
        recyclerView = findViewById(R.id.rv_goals)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GoalsAdapter(goals)
        recyclerView.adapter = adapter

        fetchGoals()
    }

    private fun fetchGoals() {
        val queue = Volley.newRequestQueue(this)
        val accessToken = sessionManager.getAccessToken()
        val url = Constants.GOALS_URL

        val jsonArrayRequest = object : JsonArrayRequest(
            Method.GET, url, null,
            { response ->
                parseGoals(response)
            },
            { error ->
                Log.e("API Error", "Error: ${error.message}")
                Toast.makeText(this, "Failed to load goals", Toast.LENGTH_SHORT).show()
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

    private fun parseGoals(response: JSONArray) {
        goals.clear()
        for (i in 0 until response.length()) {
            val obj = response.getJSONObject(i)
            goals.add(Goal(
                id = obj.getInt("id"),
                goal_type = obj.getString("goal_type"),
                period = obj.getString("period"),
                target_value = obj.getDouble("target_value"),
                current_value = if (obj.isNull("current_value")) null else obj.getDouble("current_value"),
                success_rate = obj.getDouble("success_rate"),
                start_date = obj.getString("start_date"),
                end_date = obj.getString("end_date")
            ))
        }
        adapter.notifyDataSetChanged()
    }

    inner class GoalsAdapter(private val items: List<Goal>) : RecyclerView.Adapter<GoalsAdapter.ViewHolder>() {
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val typeTv: TextView = view.findViewById(R.id.tv_goal_type)
            val periodTv: TextView = view.findViewById(R.id.tv_period)
            val progressPb: ProgressBar = view.findViewById(R.id.pb_success)
            val rateTv: TextView = view.findViewById(R.id.tv_success_rate)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_goal, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.typeTv.text = item.goal_type.replace("_", " ").replaceFirstChar { it.uppercase() }
            holder.periodTv.text = item.period.replaceFirstChar { it.uppercase() }
            holder.progressPb.progress = item.success_rate.toInt()
            holder.rateTv.text = "${item.success_rate.toInt()}%"
        }

        override fun getItemCount() = items.size
    }
}
