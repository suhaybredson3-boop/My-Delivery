package com.example.data.auth

import com.example.data.model.BuyerUser
import com.example.data.preferences.AppPreferencesRepository
import java.util.UUID

sealed interface AuthResult {
    data class Success(val user: BuyerUser) : AuthResult
    data class Failure(val message: String) : AuthResult
}

interface BuyerAuthRepository {
    suspend fun signInBuyer(email: String, password: String): AuthResult
    suspend fun registerBuyer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult
    suspend fun signOut()
}

/**
 * Phase 2 buyer-only authentication repository backed by DataStore session persistence.
 * Firebase Auth integration with project my-delivery-dbbed will replace this implementation
 * once the existing Firebase Auth & schema details are confirmed.
 */
class LocalPhase2BuyerAuthRepository(
    private val preferencesRepository: AppPreferencesRepository,
) : BuyerAuthRepository {

    override suspend fun signInBuyer(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim()
        if (!isValidEmail(normalizedEmail)) {
            return AuthResult.Failure("Please enter a valid email address.")
        }
        if (password.length < 6) {
            return AuthResult.Failure("Password must be at least 6 characters.")
        }

        val derivedName = normalizedEmail.substringBefore("@")
            .replace('.', ' ')
            .replace('_', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> ch.uppercaseChar() }
            }
            .ifBlank { "MY DELIVERY Buyer" }

        val buyer = BuyerUser(
            id = "local_buyer_${normalizedEmail.lowercase().hashCode()}",
            fullName = derivedName,
            email = normalizedEmail,
            phone = "",
            role = BuyerUser.BUYER_ROLE,
        )
        preferencesRepository.saveBuyerSession(buyer)
        return AuthResult.Success(buyer)
    }

    override suspend fun registerBuyer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult {
        val trimmedName = fullName.trim()
        val normalizedEmail = email.trim()
        val trimmedPhone = phone.trim()

        if (trimmedName.isEmpty()) {
            return AuthResult.Failure("Please enter your full name.")
        }
        if (!isValidEmail(normalizedEmail)) {
            return AuthResult.Failure("Please enter a valid email address.")
        }
        if (trimmedPhone.length < 7) {
            return AuthResult.Failure("Please enter a valid phone number.")
        }
        if (password.length < 6) {
            return AuthResult.Failure("Password must be at least 6 characters.")
        }

        val buyer = BuyerUser(
            id = "local_buyer_${UUID.randomUUID()}",
            fullName = trimmedName,
            email = normalizedEmail,
            phone = trimmedPhone,
            role = BuyerUser.BUYER_ROLE,
        )
        preferencesRepository.saveBuyerSession(buyer)
        return AuthResult.Success(buyer)
    }

    override suspend fun signOut() {
        preferencesRepository.clearBuyerSession()
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())
    }
}
