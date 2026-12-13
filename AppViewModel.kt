package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AuthResult
import com.example.data.auth.BuyerAuthRepository
import com.example.data.model.BuyerUser
import com.example.data.model.CategoryConfig
import com.example.data.model.ThemeMode
import com.example.data.preferences.AppPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val isReady: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val currentUser: BuyerUser? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val searchQuery: String = "",
    val cartItemCount: Int = 0,
    val configuredCategories: List<CategoryConfig> = emptyList(),
    val isAuthLoading: Boolean = false,
    val authErrorMessage: String? = null,
)

class AppViewModel(
    private val preferencesRepository: AppPreferencesRepository,
    private val authRepository: BuyerAuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.appStateFlow.collect { stored ->
                _uiState.update { current ->
                    current.copy(
                        isReady = true,
                        onboardingCompleted = stored.onboardingCompleted,
                        currentUser = stored.buyerUser,
                        themeMode = stored.themeMode,
                        notificationsEnabled = stored.notificationsEnabled,
                    )
                }
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            when (val result = authRepository.signInBuyer(email, password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            currentUser = result.user,
                            authErrorMessage = null,
                        )
                    }
                    onSuccess()
                }
                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun registerBuyer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            when (val result = authRepository.registerBuyer(fullName, email, phone, password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            currentUser = result.user,
                            authErrorMessage = null,
                        )
                    }
                    onSuccess()
                }
                is AuthResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            authErrorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authErrorMessage = null) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.update { it.copy(currentUser = null, searchQuery = "", authErrorMessage = null) }
            onSignedOut()
        }
    }

    class Factory(
        private val preferencesRepository: AppPreferencesRepository,
        private val authRepository: BuyerAuthRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
                return AppViewModel(preferencesRepository, authRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
