package com.pashuaahar.data.model

data class FeedRecipe(
    val ingredients: List<FeedIngredient>,
    val proteinPercent: Double,
    val energyPercent: Double,
    val dailyCost: Double,
    val recommendationKey: FeedRecommendationKey
)

enum class FeedRecommendationKey {
    HighYield,
    BalancedGrowth,
    Maintenance
}
