package com.arkhomes.core.domain.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class User(
        val id: String,
        val firstName: String,
        val lastName: String,
        val email: String,
        val phone: String? = null,
        val profileImageUrl: String? = null,
        val roles: List<UserRole> = emptyList(),
        val isVerified: Boolean = false,
        val createdAt: Long = System.currentTimeMillis()
) {
    val fullName: String
        get() = "$firstName $lastName"
}
