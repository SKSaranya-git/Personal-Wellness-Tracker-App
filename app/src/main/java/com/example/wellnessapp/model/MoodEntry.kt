package com.example.wellnessapp.model

data class MoodEntry(
    val date: String,          // e.g., 2025-09-24
    val time: String,          // e.g., 14:35
    val mood: String,          // e.g., 😊 Happy
    val note: String? = null
)
