package com.example.onchef

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.onchef.models.Recipe

class RecipeAdapter(private val recipes: List<Recipe>) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTv: TextView = view.findViewById(R.id.tv_recipe_name)
        val categoryTv: TextView = view.findViewById(R.id.tv_category)
        val descriptionTv: TextView = view.findViewById(R.id.tv_description)
        val caloriesTv: TextView = view.findViewById(R.id.tv_calories)
        val timeTv: TextView = view.findViewById(R.id.tv_time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.nameTv.text = recipe.name
        holder.categoryTv.text = recipe.category.uppercase()
        holder.descriptionTv.text = recipe.description
        holder.caloriesTv.text = "${recipe.calories} Cal"
        holder.timeTv.text = "${recipe.preparation_time + recipe.cooking_time} mins"
    }

    override fun getItemCount() = recipes.size
}
