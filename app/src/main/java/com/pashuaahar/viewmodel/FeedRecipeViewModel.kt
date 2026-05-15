package com.pashuaahar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pashuaahar.R
import com.pashuaahar.data.model.CowProfile
import com.pashuaahar.data.model.FeedRecipe
import com.pashuaahar.repository.FeedRepository
import com.pashuaahar.utils.NutritionCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedRecipeUiState(
    val isLoading: Boolean = false,
    val recipe: FeedRecipe? = null,
    val messageRes: Int? = null,
    val error: String? = null
)

class FeedRecipeViewModel(private val repository: FeedRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(FeedRecipeUiState())
    val uiState: StateFlow<FeedRecipeUiState> = _uiState.asStateFlow()

    fun generate(profile: CowProfile) {
        _uiState.update { it.copy(isLoading = true, error = null, messageRes = null) }
        val recipe = NutritionCalculator.generateRecipe(profile)
        _uiState.update { it.copy(isLoading = false, recipe = recipe) }
    }

    fun save(profile: CowProfile) {
        val recipe = _uiState.value.recipe ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, messageRes = null, error = null) }
            val result = repository.saveReport(profile, recipe)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    messageRes = if (result.isSuccess) R.string.feed_plan_saved else null,
                    error = result.exceptionOrNull()?.localizedMessage
                )
            }
        }
    }

    fun clearMessage() = _uiState.update { it.copy(messageRes = null, error = null) }
}
