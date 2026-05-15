package com.pashuaahar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pashuaahar.R
import com.pashuaahar.data.model.CowBreed
import com.pashuaahar.data.model.CowProfile
import com.pashuaahar.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CowProfileUiState(
    val breed: CowBreed = CowBreed.Jersey,
    val age: String = "",
    val weight: String = "",
    val currentMilk: String = "",
    val targetMilk: String = "",
    val errors: Map<String, Int> = emptyMap(),
    val savedMessageRes: Int? = null
) {
    fun toProfile(): CowProfile = CowProfile(
        breed = breed,
        ageYears = age.toIntOrNull() ?: 0,
        weightKg = weight.toDoubleOrNull() ?: 0.0,
        currentMilkYieldLitres = currentMilk.toDoubleOrNull() ?: 0.0,
        targetMilkYieldLitres = targetMilk.toDoubleOrNull() ?: 0.0
    )
}

class CowProfileViewModel(private val repository: FeedRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CowProfileUiState())
    val uiState: StateFlow<CowProfileUiState> = _uiState.asStateFlow()

    fun updateBreed(breed: CowBreed) = _uiState.update { it.copy(breed = breed, savedMessageRes = null) }
    fun updateAge(value: String) = _uiState.update { it.copy(age = value.filterNumber(), savedMessageRes = null) }
    fun updateWeight(value: String) = _uiState.update { it.copy(weight = value.filterDecimal(), savedMessageRes = null) }
    fun updateCurrentMilk(value: String) = _uiState.update { it.copy(currentMilk = value.filterDecimal(), savedMessageRes = null) }
    fun updateTargetMilk(value: String) = _uiState.update { it.copy(targetMilk = value.filterDecimal(), savedMessageRes = null) }
    fun clearMessage() = _uiState.update { it.copy(savedMessageRes = null) }

    fun validateAndSave(): Boolean {
        val state = _uiState.value
        val errors = buildMap {
            if ((state.age.toIntOrNull() ?: 0) !in 1..25) put("age", R.string.error_age)
            if ((state.weight.toDoubleOrNull() ?: 0.0) !in 120.0..900.0) put("weight", R.string.error_weight)
            if ((state.currentMilk.toDoubleOrNull() ?: -1.0) !in 0.0..40.0) put("currentMilk", R.string.error_current_milk)
            if ((state.targetMilk.toDoubleOrNull() ?: 0.0) !in 1.0..45.0) put("targetMilk", R.string.error_target_milk)
        }
        _uiState.update { it.copy(errors = errors) }
        if (errors.isNotEmpty()) return false

        viewModelScope.launch { repository.saveProfile(state.toProfile()) }
        _uiState.update { it.copy(savedMessageRes = R.string.profile_saved) }
        return true
    }
}

private fun String.filterNumber(): String = filter { it.isDigit() }.take(2)
private fun String.filterDecimal(): String = filter { it.isDigit() || it == '.' }.take(6)
