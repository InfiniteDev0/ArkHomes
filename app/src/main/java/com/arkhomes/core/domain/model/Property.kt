package com.arkhomes.core.domain.model

import com.squareup.moshi.JsonClass

enum class PropertyType {
    APARTMENT,
    HOUSE,
    CONDO,
    TOWNHOUSE,
    LAND,
    COMMERCIAL,
    OFFICE
}

enum class ListingType {
    FOR_SALE,
    FOR_RENT,
    SHORT_TERM
}

enum class PropertyStatus {
    ACTIVE,
    PENDING,
    SOLD,
    RENTED,
    OFF_MARKET
}

@JsonClass(generateAdapter = true)
data class Property(
        val id: String,
        val title: String,
        val description: String,
        val price: Double,
        val priceUnit: String = "USD", // "USD", "per_month", etc.
        val address: Address,
        val beds: Int,
        val baths: Double,
        val sqft: Int,
        val propertyType: PropertyType,
        val listingType: ListingType,
        val status: PropertyStatus = PropertyStatus.ACTIVE,
        val images: List<String> = emptyList(),
        val agentId: String? = null,
        val isFeatured: Boolean = false,
        val listedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class Address(
        val street: String,
        val city: String,
        val state: String,
        val zipCode: String,
        val country: String = "USA",
        val latitude: Double? = null,
        val longitude: Double? = null
) {
    val shortDisplay: String
        get() = "$city, $state $zipCode"
    val fullDisplay: String
        get() = "$street, $city, $state $zipCode"
}
