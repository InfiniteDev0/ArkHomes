package com.arkhomes.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
        @PrimaryKey val id: String,
        val firstName: String,
        val lastName: String,
        val email: String,
        val phone: String?,
        val profileImageUrl: String?,
        val rolesJson: String, // JSON array of role names
        val isVerified: Boolean,
        val createdAt: Long,
        val cachedAt: Long = System.currentTimeMillis()
)
