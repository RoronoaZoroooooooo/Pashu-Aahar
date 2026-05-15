package com.pashuaahar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pashuaahar.repository.AuthRepository
import com.pashuaahar.repository.FeedRepository

class AppViewModelFactory(
    private val repository: FeedRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(CowProfileViewModel::class.java) -> CowProfileViewModel(repository)
        modelClass.isAssignableFrom(FeedRecipeViewModel::class.java) -> FeedRecipeViewModel(repository)
        modelClass.isAssignableFrom(SavedReportsViewModel::class.java) -> SavedReportsViewModel(repository)
        modelClass.isAssignableFrom(CostTrackerViewModel::class.java) -> CostTrackerViewModel()
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(authRepository)
        else -> error("Unknown ViewModel class ${modelClass.name}")
    } as T
}
