package com.pashuaahar.viewmodel

import androidx.lifecycle.ViewModel
import com.pashuaahar.utils.NutritionCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

data class CostTrackerUiState(
    val homemadeCost: Double = 0.0,
    val marketCost: Double = 0.0,
    val savingsPerDay: Double = 0.0,
    val savingsPerMonth: Double = 0.0
)

class CostTrackerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CostTrackerUiState())
    val uiState: StateFlow<CostTrackerUiState> = _uiState.asStateFlow()

    fun updateCosts(homemadeCost: Double, targetYield: Double) {
        val market = NutritionCalculator.marketFeedCost(targetYield)
        val dailySavings = max(0.0, market - homemadeCost)
        _uiState.update {
            CostTrackerUiState(
                homemadeCost = homemadeCost,
                marketCost = market,
                savingsPerDay = dailySavings,
                savingsPerMonth = dailySavings * 30.0
            )
        }
    }
}
