package com.example.onchef.models

data class Goal(
    val id: Int,
    val goal_type: String,
    val period: String,
    val target_value: Double,
    val current_value: Double?,
    val success_rate: Double,
    val start_date: String,
    val end_date: String
)
