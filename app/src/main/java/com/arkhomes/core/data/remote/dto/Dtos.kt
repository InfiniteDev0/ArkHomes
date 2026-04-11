package com.arkhomes.core.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true) data class AuthRequest(val email: String, val password: String)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
        val firstName: String,
        val lastName: String,
        val email: String,
        val password: String,
        val phone: String? = null,
        val role: String
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
        val token: String,
        val refreshToken: String,
        val userId: String,
        val expiresIn: Long
)

@JsonClass(generateAdapter = true)
data class PropertyDto(
        val id: String,
        val title: String,
        val description: String,
        val price: Double,
        val priceUnit: String,
        val street: String,
        val city: String,
        val state: String,
        val zipCode: String,
        val country: String,
        val latitude: Double?,
        val longitude: Double?,
        val beds: Int,
        val baths: Double,
        val sqft: Int,
        val propertyType: String,
        val listingType: String,
        val status: String,
        val images: List<String>,
        val agentId: String?,
        val isFeatured: Boolean,
        val listedAt: Long
)
