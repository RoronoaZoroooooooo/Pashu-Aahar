package com.pashuaahar.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pashuaahar.ui.components.AppTopBar
import com.pashuaahar.ui.screens.CostTrackerScreen
import com.pashuaahar.ui.screens.CowProfileScreen
import com.pashuaahar.ui.screens.FarmerProfileSetupScreen
import com.pashuaahar.ui.screens.FeedRecipeScreen
import com.pashuaahar.ui.screens.HomeScreen
import com.pashuaahar.ui.screens.LanguageSelectionScreen
import com.pashuaahar.ui.screens.LoginScreen
import com.pashuaahar.ui.screens.OtpVerificationScreen
import com.pashuaahar.ui.screens.SavedReportsScreen
import com.pashuaahar.ui.screens.SettingsScreen
import com.pashuaahar.ui.screens.SplashScreen
import com.pashuaahar.ui.screens.VeterinaryTipsScreen
import com.pashuaahar.viewmodel.AuthViewModel
import com.pashuaahar.viewmodel.CostTrackerViewModel
import com.pashuaahar.viewmodel.CowProfileViewModel
import com.pashuaahar.viewmodel.FeedRecipeViewModel
import com.pashuaahar.viewmodel.SavedReportsViewModel

@Composable
fun PashuAaharApp(
    cowProfileViewModel: CowProfileViewModel,
    feedRecipeViewModel: FeedRecipeViewModel,
    savedReportsViewModel: SavedReportsViewModel,
    costTrackerViewModel: CostTrackerViewModel,
    authViewModel: AuthViewModel,
    hasSelectedLanguage: Boolean,
    selectedLanguageCode: String?,
    onLanguageSelected: (String) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: Screen.Splash.route
    val authState by authViewModel.uiState.collectAsState()
    val currentScreen = listOf(
        Screen.Language, Screen.Splash, Screen.Login, Screen.OtpVerification, Screen.FarmerProfileSetup,
        Screen.Home, Screen.CowProfile, Screen.FeedRecipe, Screen.CostTracker,
        Screen.VeterinaryTips, Screen.SavedReports, Screen.Settings
    ).firstOrNull { it.route == route } ?: Screen.Home
    val fullScreenRoutes = setOf(
        Screen.Splash.route,
        Screen.Language.route,
        Screen.Login.route,
        Screen.OtpVerification.route,
        Screen.FarmerProfileSetup.route
    )

    Scaffold(
        topBar = {
            if (route !in fullScreenRoutes) {
                AppTopBar(
                    title = stringResource(currentScreen.titleRes),
                    canNavigateBack = route != Screen.Home.route,
                    onBack = { navController.popBackStack() },
                    showSettings = route == Screen.Home.route,
                    onSettings = { navController.navigate(Screen.Settings.route) }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (hasSelectedLanguage) Screen.Splash.route else Screen.Language.route,
            modifier = Modifier.padding(padding),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(250))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(250))
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(250))
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(250))
            }
        ) {
            composable(Screen.Language.route) {
                LanguageSelectionScreen(
                    selectedLanguageCode = selectedLanguageCode,
                    onLanguageSelected = {
                        onLanguageSelected(it)
                        navController.navigate(Screen.Splash.route) {
                            popUpTo(Screen.Language.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Splash.route) {
                SplashScreen(onFinished = {
                    authViewModel.refreshSession()
                    val destination = when {
                        !authState.isLoggedIn -> Screen.Login.route
                        !authState.hasProfile -> Screen.FarmerProfileSetup.route
                        else -> Screen.Home.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    selectedLanguageCode = selectedLanguageCode,
                    onLanguageSelected = onLanguageSelected,
                    onOtpSent = { navController.navigate(Screen.OtpVerification.route) },
                    onGuestLogin = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.OtpVerification.route) {
                OtpVerificationScreen(
                    viewModel = authViewModel,
                    onVerified = { hasProfile ->
                        navController.navigate(if (hasProfile) Screen.Home.route else Screen.FarmerProfileSetup.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.FarmerProfileSetup.route) {
                FarmerProfileSetupScreen(
                    viewModel = authViewModel,
                    onLanguageSelected = onLanguageSelected,
                    onComplete = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.FarmerProfileSetup.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(onNavigate = { navController.navigate(it.route) })
            }
            composable(Screen.CowProfile.route) {
                CowProfileScreen(viewModel = cowProfileViewModel)
            }
            composable(Screen.FeedRecipe.route) {
                val profileState by cowProfileViewModel.uiState.collectAsState()
                FeedRecipeScreen(
                    viewModel = feedRecipeViewModel,
                    profile = profileState.toProfile(),
                    onNeedProfile = { navController.navigate(Screen.CowProfile.route) }
                )
            }
            composable(Screen.CostTracker.route) {
                val profileState by cowProfileViewModel.uiState.collectAsState()
                val recipeState by feedRecipeViewModel.uiState.collectAsState()
                LaunchedEffect(recipeState.recipe, profileState.targetMilk) {
                    recipeState.recipe?.let {
                        costTrackerViewModel.updateCosts(it.dailyCost, profileState.toProfile().targetMilkYieldLitres)
                    }
                }
                CostTrackerScreen(viewModel = costTrackerViewModel)
            }
            composable(Screen.VeterinaryTips.route) { VeterinaryTipsScreen() }
            composable(Screen.SavedReports.route) {
                SavedReportsScreen(viewModel = savedReportsViewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    selectedLanguageCode = selectedLanguageCode,
                    onLanguageSelected = onLanguageSelected,
                    onEditProfile = { navController.navigate(Screen.FarmerProfileSetup.route) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
        }
    }
}
