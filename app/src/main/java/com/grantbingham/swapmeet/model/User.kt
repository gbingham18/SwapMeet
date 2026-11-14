package com.grantbingham.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val rating: Float = 0f,
    val totalRatings: Int = 0,
    // Completed trades; maintained by the onTradeUpdated Cloud Function.
    val tradeCount: Int = 0,
    val fcmToken: String? = null,
    val photoUrl: String? = null,
)
