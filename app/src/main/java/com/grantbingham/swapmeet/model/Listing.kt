package com.grantbingham.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
enum class Condition {
    New,
    LikeNew,
    Good,
    Fair,
    Poor,
}

@Serializable
enum class Category {
    Engine,
    Transmission,
    Suspension,
    Brakes,
    Interior,
    Exterior,
    Wheels,
    Electrical,
    Exhaust,
    Other,
}

@Serializable
data class Listing(
    val id: String,
    val ownerId: String,
    val ownerName: String = "",
    val title: String,
    val description: String,
    val photoUrls: List<String>,
    val condition: Condition,
    val category: Category,
    val rating: Float,
    val tradeCount: Int,
    val views: Int,
    val lookingFor: List<String>,
    val location: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = 0L,
)
