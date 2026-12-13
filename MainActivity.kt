package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.auth.LocalPhase2BuyerAuthRepository
import com.example.data.preferences.AppPreferencesRepository
import com.example.ui.components.MyDeliveryBottomNavBar
import com.example.ui.components.MyDeliveryNavRail
import com.example.ui.components.MyDeliveryTopBar
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.BottomNavTab
import com.example.ui.screens.BuyerRegistrationScreen
import com.example.ui.screens.CategoriesShellScreen
import com.example.ui.screens.FavoritesShellScreen
import com.example.ui.screens.HomeShellScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsShellScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OrdersShellScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyDeliveryTheme
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyDeliveryAppRoot()
        }
    }
}

@Composable
fun MyDeliveryAppRoot(
    startDestinationOverride: String? = null,
) {
    val context = LocalContext.current.applicationContext
    val preferencesRepository = remember(context) { AppPreferencesRepository(context) }
    val authRepository = remember(preferencesRepository) {
        LocalPhase2BuyerAuthRepository(preferencesRepository)
    }
    val appViewModel: AppViewModel = viewModel(
        factory = AppViewModel.Factory(preferencesRepository, authRepository),
    )
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()

    MyDeliveryTheme(themeMode = uiState.themeMode) {
        MyDeliveryNavShell(
            uiState = uiState,
            viewModel = appViewModel,
            startDestination = startDestinationOverride ?: AppRoutes.SPLASH,
        )
    }
}

@Composable
fun MyDeliveryNavShell(
    uiState: AppUiState,
    viewModel: AppViewModel,
    startDestination: String = AppRoutes.SPLASH,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val mainTabRoutes = remember {
        BottomNavTab.entries.map { it.route }.toSet()
    }
    val showMainChrome = currentRoute in mainTabRoutes

    fun navigateToBottomTab(tab: BottomNavTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (showMainChrome) {
                    MyDeliveryTopBar(
                        cartItemCount = uiState.cartItemCount,
                        onNotificationsClick = {
                            navController.navigate(AppRoutes.NOTIFICATIONS)
                        },
                        onCartClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Multi-seller shopping cart & checkout will be active in Phase 4.",
                                )
                            }
                        },
                    )
                }
            },
            bottomBar = {
                if (showMainChrome && !useNavRail) {
                    MyDeliveryBottomNavBar(
                        currentRoute = currentRoute,
                        onTabSelected = ::navigateToBottomTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showMainChrome && useNavRail) {
                    MyDeliveryNavRail(
                        currentRoute = currentRoute,
                        onTabSelected = ::navigateToBottomTab,
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() },
                    modifier = Modifier.weight(1f),
                ) {
                    composable(AppRoutes.SPLASH) {
                        SplashScreen(
                            isAppStateReady = uiState.isReady,
                            onTimeoutComplete = {
                                val nextRoute = when {
                                    uiState.currentUser != null -> AppRoutes.HOME
                                    uiState.onboardingCompleted -> AppRoutes.LOGIN
                                    else -> AppRoutes.ONBOARDING
                                }
                                navController.navigate(nextRoute) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(AppRoutes.ONBOARDING) {
                        OnboardingScreen(
                            onFinished = {
                                viewModel.completeOnboarding()
                                navController.navigate(AppRoutes.LOGIN) {
                                    popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                                }
                            },
                        )
                    }

                    composable(AppRoutes.LOGIN) {
                        LoginScreen(
                            isLoading = uiState.isAuthLoading,
                            errorMessage = uiState.authErrorMessage,
                            onClearError = viewModel::clearAuthError,
                            onSignInClick = { email, password ->
                                viewModel.signIn(email, password) {
                                    navController.navigate(AppRoutes.HOME) {
                                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToRegister = {
                                viewModel.clearAuthError()
                                navController.navigate(AppRoutes.REGISTER)
                            },
                        )
                    }

                    composable(AppRoutes.REGISTER) {
                        BuyerRegistrationScreen(
                            isLoading = uiState.isAuthLoading,
                            errorMessage = uiState.authErrorMessage,
                            onClearError = viewModel::clearAuthError,
                            onRegisterClick = { name, email, phone, password ->
                                viewModel.registerBuyer(name, email, phone, password) {
                                    navController.navigate(AppRoutes.HOME) {
                                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                                    }
                                }
                            },
                            onNavigateBackToLogin = {
                                viewModel.clearAuthError()
                                navController.popBackStack()
                            },
                        )
                    }

                    composable(AppRoutes.HOME) {
                        HomeShellScreen(
                            buyerUser = uiState.currentUser,
                            searchQuery = uiState.searchQuery,
                            configuredCategories = uiState.configuredCategories,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSeeMoreCategoriesClick = {
                                navigateToBottomTab(BottomNavTab.CATEGORIES)
                            },
                        )
                    }

                    composable(AppRoutes.CATEGORIES) {
                        CategoriesShellScreen(
                            configuredCategories = uiState.configuredCategories,
                        )
                    }

                    composable(AppRoutes.FAVORITES) {
                        FavoritesShellScreen()
                    }

                    composable(AppRoutes.ORDERS) {
                        OrdersShellScreen()
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            buyerUser = uiState.currentUser,
                            onOpenSettingsClick = {
                                navController.navigate(AppRoutes.SETTINGS)
                            },
                            onSignOutClick = {
                                viewModel.signOut {
                                    navController.navigate(AppRoutes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            },
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            themeMode = uiState.themeMode,
                            notificationsEnabled = uiState.notificationsEnabled,
                            onThemeModeSelected = viewModel::updateThemeMode,
                            onNotificationsToggle = viewModel::updateNotificationsEnabled,
                            onBackClick = { navController.popBackStack() },
                            onSignOutClick = {
                                viewModel.signOut {
                                    navController.navigate(AppRoutes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            },
                        )
                    }

                    composable(AppRoutes.NOTIFICATIONS) {
                        NotificationsShellScreen(
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
