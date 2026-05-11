package com.example.onchef.models

data class Recipe(
    val id: Int,
    val name: String,
    val description: String,
    val ingredients: String,
    val instructions: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val category: String,
    val preparation_time: Int,
    val cooking_time: Int,
    val servings: Int
)
