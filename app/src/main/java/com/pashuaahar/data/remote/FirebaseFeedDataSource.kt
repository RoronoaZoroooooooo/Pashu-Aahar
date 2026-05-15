package com.pashuaahar.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.pashuaahar.data.local.FeedReportEntity
import kotlinx.coroutines.tasks.await

class FirebaseFeedDataSource {
    private val firestore: FirebaseFirestore?
        get() = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    suspend fun saveReport(report: FeedReportEntity) {
        val payload = mapOf(
            "breed" to report.breed,
            "ageYears" to report.ageYears,
            "weightKg" to report.weightKg,
            "currentMilkYieldLitres" to report.currentMilkYieldLitres,
            "targetMilkYieldLitres" to report.targetMilkYieldLitres,
            "ingredientsSummary" to report.ingredientsSummary,
            "proteinPercent" to report.proteinPercent,
            "energyPercent" to report.energyPercent,
            "dailyCost" to report.dailyCost,
            "recommendation" to report.recommendation,
            "createdAt" to report.createdAt
        )
        firestore?.collection("feedReports")?.add(payload)?.await()
    }

    suspend fun saveFarmerProfile(profile: Map<String, Any>) {
        firestore?.collection("farmerProfiles")?.add(profile)?.await()
    }
}
