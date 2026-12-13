package com.example.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

object AppRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val FAVORITES = "favorites"
    const val ORDERS = "orders"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val NOTIFICATIONS = "notifications"
}

enum class BottomNavTab(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val selectedIconRes: Int,
    @DrawableRes val unselectedIconRes: Int,
    val testTag: String,
) {
    HOME(
        route = AppRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIconRes = R.drawable.ic_nav_home_filled,
        unselectedIconRes = R.drawable.ic_nav_home,
        testTag = "bottom_nav_home",
    ),
    CATEGORIES(
        route = AppRoutes.CATEGORIES,
        labelRes = R.string.nav_categories,
        selectedIconRes = R.drawable.ic_nav_categories_filled,
        unselectedIconRes = R.drawable.ic_nav_categories,
        testTag = "bottom_nav_categories",
    ),
    FAVORITES(
        route = AppRoutes.FAVORITES,
        labelRes = R.string.nav_favorites,
        selectedIconRes = R.drawable.ic_nav_favorites_filled,
        unselectedIconRes = R.drawable.ic_nav_favorites,
        testTag = "bottom_nav_favorites",
    ),
    ORDERS(
        route = AppRoutes.ORDERS,
        labelRes = R.string.nav_orders,
        selectedIconRes = R.drawable.ic_nav_orders_filled,
        unselectedIconRes = R.drawable.ic_nav_orders,
        testTag = "bottom_nav_orders",
    ),
    PROFILE(
        route = AppRoutes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIconRes = R.drawable.ic_nav_profile_filled,
        unselectedIconRes = R.drawable.ic_nav_profile,
        testTag = "bottom_nav_profile",
    ),
}
