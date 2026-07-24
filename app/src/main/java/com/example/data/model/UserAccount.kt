package com.example.data.model

data class UserAccount(
    val id: String = "user_123",
    val name: String = "Creator",
    val email: String = "creator@techies.ai",
    val isLoggedIn: Boolean = false,
    val isPro: Boolean = true,
    val creditsRemaining: Int = 100,
    val avatarColorHex: String = "#6366F1"
) {
    val initials: String
        get() = if (name.isNotBlank()) {
            val parts = name.trim().split(" ")
            if (parts.size >= 2) {
                "${parts[0].firstOrNull()?.uppercase() ?: ""}${parts[1].firstOrNull()?.uppercase() ?: ""}"
            } else {
                name.take(2).uppercase()
            }
        } else "AI"
}
