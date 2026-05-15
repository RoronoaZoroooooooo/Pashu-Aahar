package com.pashuaahar.data.model

data class FeedIngredient(
    val key: FeedIngredientKey,
    val quantityKg: Double,
    val proteinPercent: Double,
    val energyPercent: Double,
    val pricePerKg: Double
) {
    val cost: Double = quantityKg * pricePerKg
}

enum class FeedIngredientKey {
    Maize,
    CottonseedCake,
    DryFodder,
    MineralMix
}
