package com.pashuaahar.utils

import com.pashuaahar.data.model.CowProfile
import com.pashuaahar.data.model.FeedIngredient
import com.pashuaahar.data.model.FeedIngredientKey
import com.pashuaahar.data.model.FeedRecipe
import com.pashuaahar.data.model.FeedRecommendationKey
import kotlin.math.max
import kotlin.math.round

object NutritionCalculator {
    fun generateRecipe(profile: CowProfile): FeedRecipe {
        val target = max(profile.targetMilkYieldLitres, profile.currentMilkYieldLitres)
        val bodyNeed = profile.weightKg / 100.0
        val maizeKg = roundOne((1.1 + target * 0.18 + bodyNeed * 0.12) * profile.breed.energyMultiplier)
        val cottonseedKg = roundOne((0.6 + target * 0.14) * profile.breed.proteinMultiplier)
        val dryFodderKg = roundOne(max(3.0, profile.weightKg * 0.012 + target * 0.08))
        val mineralMixKg = if (target >= 8) 0.15 else 0.10

        val ingredients = listOf(
            FeedIngredient(FeedIngredientKey.Maize, maizeKg, proteinPercent = 9.0, energyPercent = 82.0, pricePerKg = 24.0),
            FeedIngredient(FeedIngredientKey.CottonseedCake, cottonseedKg, proteinPercent = 24.0, energyPercent = 70.0, pricePerKg = 32.0),
            FeedIngredient(FeedIngredientKey.DryFodder, dryFodderKg, proteinPercent = 4.0, energyPercent = 48.0, pricePerKg = 8.0),
            FeedIngredient(FeedIngredientKey.MineralMix, mineralMixKg, proteinPercent = 0.0, energyPercent = 10.0, pricePerKg = 90.0)
        )
        val totalKg = ingredients.sumOf { it.quantityKg }.coerceAtLeast(1.0)
        val protein = ingredients.sumOf { it.quantityKg * it.proteinPercent } / totalKg
        val energy = ingredients.sumOf { it.quantityKg * it.energyPercent } / totalKg
        val cost = ingredients.sumOf { it.cost }
        val recommendation = when {
            target >= 12 -> FeedRecommendationKey.HighYield
            target >= 7 -> FeedRecommendationKey.BalancedGrowth
            else -> FeedRecommendationKey.Maintenance
        }

        return FeedRecipe(
            ingredients = ingredients,
            proteinPercent = roundOne(protein),
            energyPercent = roundOne(energy),
            dailyCost = roundOne(cost),
            recommendationKey = recommendation
        )
    }

    fun marketFeedCost(targetMilkYieldLitres: Double): Double = roundOne(95.0 + targetMilkYieldLitres * 18.0)

    private fun roundOne(value: Double): Double = round(value * 10.0) / 10.0
}
