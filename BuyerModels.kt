package com.example.data.model

enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

/**
 * Buyer-only user profile model. Seller accounts are managed solely on the MY DELIVERY web portal.
 */
data class BuyerUser(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val role: String = BUYER_ROLE,
) {
    companion object {
        const val BUYER_ROLE = "buyer"
    }
}

/**
 * Configurable category placeholder until the exact 14 approved non-pharmacy category names
 * are provided and loaded from Firebase in Phase 3.
 */
data class CategoryConfig(
    val id: String,
    val name: String,
    val displayOrder: Int,
) {
    init {
        require(!name.contains("pharmacy", ignoreCase = true)) {
            "Pharmacy category is prohibited in MY DELIVERY."
        }
    }
}

data class OnboardingSlide(
    val titleResId: Int,
    val descriptionResId: Int,
)
