package com.example.onchef.models

data class FoodLog(
    val id: Int,
    val food_name: String,
    val meal_type: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val date: String,
    val time: String
)
