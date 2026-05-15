package com.pashuaahar.navigation

import androidx.annotation.StringRes
import com.pashuaahar.R

sealed class Screen(val route: String, @StringRes val titleRes: Int) {
    data object Language : Screen("language", R.string.language_selection)
    data object Splash : Screen("splash", R.string.app_name)
    data object Login : Screen("login", R.string.login)
    data object OtpVerification : Screen("otp-verification", R.string.otp_verification)
    data object FarmerProfileSetup : Screen("farmer-profile-setup", R.string.farmer_profile_setup)
    data object Home : Screen("home", R.string.app_name)
    data object CowProfile : Screen("cow-profile", R.string.cow_profile)
    data object FeedRecipe : Screen("feed-recipe", R.string.feed_recipe)
    data object CostTracker : Screen("cost-tracker", R.string.cost_tracker)
    data object VeterinaryTips : Screen("veterinary-tips", R.string.veterinary_tips)
    data object SavedReports : Screen("saved-reports", R.string.saved_reports)
    data object Settings : Screen("settings", R.string.settings)
}
