package com.pashuaahar.repository

import com.pashuaahar.data.local.FeedReportDao
import com.pashuaahar.data.local.FeedReportEntity
import com.pashuaahar.data.model.CowProfile
import com.pashuaahar.data.model.FeedIngredientKey
import com.pashuaahar.data.model.FeedRecipe
import com.pashuaahar.data.model.FeedRecommendationKey
import com.pashuaahar.data.remote.FirebaseFeedDataSource
import kotlinx.coroutines.flow.Flow

class FeedRepository(
    private val reportDao: FeedReportDao,
    private val firebaseDataSource: FirebaseFeedDataSource
) {
    val reports: Flow<List<FeedReportEntity>> = reportDao.observeReports()

    suspend fun saveReport(profile: CowProfile, recipe: FeedRecipe): Result<Unit> = runCatching {
        val report = FeedReportEntity(
            breed = profile.breed.label,
            ageYears = profile.ageYears,
            weightKg = profile.weightKg,
            currentMilkYieldLitres = profile.currentMilkYieldLitres,
            targetMilkYieldLitres = profile.targetMilkYieldLitres,
            ingredientsSummary = recipe.ingredients.joinToString { "${it.quantityKg.formatKg()} kg ${it.key.englishName()}" },
            proteinPercent = recipe.proteinPercent,
            energyPercent = recipe.energyPercent,
            dailyCost = recipe.dailyCost,
            recommendation = recipe.recommendationKey.englishText()
        )
        val id = reportDao.insert(report)
        runCatching {
            firebaseDataSource.saveReport(report.copy(id = id))
            reportDao.markSynced(id)
        }
    }

    suspend fun saveProfile(profile: CowProfile) {
        runCatching {
            firebaseDataSource.saveFarmerProfile(
                mapOf(
                    "breed" to profile.breed.label,
                    "ageYears" to profile.ageYears,
                    "weightKg" to profile.weightKg,
                    "currentMilkYieldLitres" to profile.currentMilkYieldLitres,
                    "targetMilkYieldLitres" to profile.targetMilkYieldLitres,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun syncPendingReports() {
        reportDao.unsyncedReports().forEach { report ->
            runCatching {
                firebaseDataSource.saveReport(report)
                reportDao.markSynced(report.id)
            }
        }
    }

    suspend fun deleteReport(id: Long) = reportDao.delete(id)
}

private fun Double.formatKg(): String = if (this % 1.0 == 0.0) toInt().toString() else "%.1f".format(this)

private fun FeedIngredientKey.englishName(): String = when (this) {
    FeedIngredientKey.Maize -> "Maize"
    FeedIngredientKey.CottonseedCake -> "Cottonseed Cake"
    FeedIngredientKey.DryFodder -> "Dry Fodder"
    FeedIngredientKey.MineralMix -> "Mineral Mix"
}

private fun FeedRecommendationKey.englishText(): String = when (this) {
    FeedRecommendationKey.HighYield -> "High-yield plan: split concentrate into two meals and keep clean water available all day."
    FeedRecommendationKey.BalancedGrowth -> "Balanced growth plan: increase protein slowly and watch digestion for three days."
    FeedRecommendationKey.Maintenance -> "Maintenance plan: keep fodder quality high and avoid sudden feed changes."
}
