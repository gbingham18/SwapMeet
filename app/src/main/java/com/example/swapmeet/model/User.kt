package com.example.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val rating: Float = 0f,
    val totalRatings: Int = 0,
)
