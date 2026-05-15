package com.pashuaahar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pashuaahar.navigation.PashuAaharApp
import com.pashuaahar.ui.theme.PashuAaharTheme
import com.pashuaahar.utils.LocaleUtils
import com.pashuaahar.viewmodel.AppViewModelFactory
import com.pashuaahar.viewmodel.AuthViewModel
import com.pashuaahar.viewmodel.CowProfileViewModel
import com.pashuaahar.viewmodel.CostTrackerViewModel
import com.pashuaahar.viewmodel.FeedRecipeViewModel
import com.pashuaahar.viewmodel.SavedReportsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PashuAaharApplication
        val repository = app.repository
        val authRepository = app.authRepository

        setContent {
            val baseContext = LocalContext.current
            var languageCode by remember { mutableStateOf(LocaleUtils.getSavedLanguage(baseContext)) }
            val localizedContext = LocaleUtils.localizedContext(
                baseContext,
                languageCode ?: LocaleUtils.ENGLISH
            )

            CompositionLocalProvider(LocalContext provides localizedContext) {
                PashuAaharTheme {
                    val factory = AppViewModelFactory(repository, authRepository)
                    val authViewModel: AuthViewModel = viewModel(factory = factory)
                    val cowProfileViewModel: CowProfileViewModel = viewModel(factory = factory)
                    val feedRecipeViewModel: FeedRecipeViewModel = viewModel(factory = factory)
                    val savedReportsViewModel: SavedReportsViewModel = viewModel(factory = factory)
                    val costTrackerViewModel: CostTrackerViewModel = viewModel(factory = factory)

                    PashuAaharApp(
                        cowProfileViewModel = cowProfileViewModel,
                        feedRecipeViewModel = feedRecipeViewModel,
                        savedReportsViewModel = savedReportsViewModel,
                        costTrackerViewModel = costTrackerViewModel,
                        authViewModel = authViewModel,
                        hasSelectedLanguage = languageCode != null,
                        selectedLanguageCode = languageCode,
                        onLanguageSelected = { selected ->
                            LocaleUtils.saveLanguage(baseContext, selected)
                            languageCode = selected
                        }
                    )
                }
            }
        }
    }
}
