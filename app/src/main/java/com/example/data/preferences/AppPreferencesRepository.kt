package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BuyerUser
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.myDeliveryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "my_delivery_preferences"
)

data class StoredAppState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val buyerUser: BuyerUser? = null,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SESSION_ACTIVE = booleanPreferencesKey("buyer_session_active")
        val BUYER_ID = stringPreferencesKey("buyer_id")
        val BUYER_NAME = stringPreferencesKey("buyer_name")
        val BUYER_EMAIL = stringPreferencesKey("buyer_email")
        val BUYER_PHONE = stringPreferencesKey("buyer_phone")
    }

    val appStateFlow: Flow<StoredAppState> = context.myDeliveryDataStore.data.map { prefs ->
        val isSignedIn = prefs[Keys.SESSION_ACTIVE] == true
        val user = if (isSignedIn) {
            val email = prefs[Keys.BUYER_EMAIL].orEmpty()
            val name = prefs[Keys.BUYER_NAME].orEmpty()
            if (email.isNotBlank()) {
                BuyerUser(
                    id = prefs[Keys.BUYER_ID].orEmpty().ifBlank { "buyer_${email.hashCode()}" },
                    fullName = name.ifBlank { email.substringBefore("@") },
                    email = email,
                    phone = prefs[Keys.BUYER_PHONE].orEmpty(),
                    role = BuyerUser.BUYER_ROLE,
                )
            } else {
                null
            }
        } else {
            null
        }

        StoredAppState(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            buyerUser = user,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.myDeliveryDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.storageKey
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.myDeliveryDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.myDeliveryDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun saveBuyerSession(user: BuyerUser) {
        context.myDeliveryDataStore.edit { prefs ->
            prefs[Keys.SESSION_ACTIVE] = true
            prefs[Keys.BUYER_ID] = user.id
            prefs[Keys.BUYER_NAME] = user.fullName
            prefs[Keys.BUYER_EMAIL] = user.email
            prefs[Keys.BUYER_PHONE] = user.phone
        }
    }

    suspend fun clearBuyerSession() {
        context.myDeliveryDataStore.edit { prefs ->
            prefs[Keys.SESSION_ACTIVE] = false
            prefs.remove(Keys.BUYER_ID)
            prefs.remove(Keys.BUYER_NAME)
            prefs.remove(Keys.BUYER_EMAIL)
            prefs.remove(Keys.BUYER_PHONE)
        }
    }
}
