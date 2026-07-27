package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val email: String,
    val name: String,
    val passwordHash: String,
    val isLoggedIn: Boolean = true,
    val isPro: Boolean = true,
    val creditsRemaining: Int = 100,
    val avatarColorHex: String = "#6366F1",
    val createdAt: Long = System.currentTimeMillis()
)
