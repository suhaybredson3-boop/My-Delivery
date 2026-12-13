package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.example.ui.navigation.AppRoutes
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MyDeliveryPhase2Test {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingSkipNavigatesToLogin() {
        composeTestRule.setContent {
            MyDeliveryAppRoot(startDestinationOverride = AppRoutes.ONBOARDING)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_submit_button").assertIsDisplayed()
    }

    @Test
    fun loginValidationRejectsInvalidEmailAndAllowsValidBuyerSignIn() {
        composeTestRule.setContent {
            MyDeliveryAppRoot(startDestinationOverride = AppRoutes.LOGIN)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_email_input").performTextInput("invalid-email")
        composeTestRule.onNodeWithTag("login_password_input").performTextInput("123456")
        composeTestRule.onNodeWithTag("login_submit_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_error_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("login_email_input").performTextReplacement("buyer@mydelivery.com")
        composeTestRule.onNodeWithTag("login_password_input").performTextReplacement("secret123")
        composeTestRule.onNodeWithTag("login_submit_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_hero_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_bar_cart_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_categories").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_favorites").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_orders").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_nav_profile").assertIsDisplayed()
    }

    @Test
    fun buyerRegistrationCreatesBuyerSessionAndEntersHome() {
        composeTestRule.setContent {
            MyDeliveryAppRoot(startDestinationOverride = AppRoutes.REGISTER)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("register_name_input").performTextInput("Amina Hassan")
        composeTestRule.onNodeWithTag("register_email_input").performTextInput("amina@mydelivery.com")
        composeTestRule.onNodeWithTag("register_phone_input").performTextInput("0615000000")
        composeTestRule.onNodeWithTag("register_password_input").performTextInput("pass1234")
        composeTestRule.onNodeWithTag("register_confirm_password_input").performTextInput("pass1234")
        composeTestRule.onNodeWithTag("register_terms_checkbox").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("register_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_hero_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hi, Amina Hassan").assertIsDisplayed()
    }

    @Test
    fun mainNavigationAndSettingsThemeSwitchWork() {
        composeTestRule.setContent {
            MyDeliveryAppRoot(startDestinationOverride = AppRoutes.HOME)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bottom_nav_categories").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("categories_shell_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_favorites").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("favorites_shell_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_orders").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("orders_shell_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("bottom_nav_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_open_settings_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Dark Mode").assertIsDisplayed()
    }
}
