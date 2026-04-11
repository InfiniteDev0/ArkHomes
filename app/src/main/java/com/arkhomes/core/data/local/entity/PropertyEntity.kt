package com.arkhomes.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class PropertyEntity(
        @PrimaryKey val id: String,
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
        val imagesJson: String, // JSON array of image URLs
        val agentId: String?,
        val isFeatured: Boolean,
        val listedAt: Long,
        val cachedAt: Long = System.currentTimeMillis()
)
