package com.pashuaahar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_reports")
data class FeedReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val breed: String,
    val ageYears: Int,
    val weightKg: Double,
    val currentMilkYieldLitres: Double,
    val targetMilkYieldLitres: Double,
    val ingredientsSummary: String,
    val proteinPercent: Double,
    val energyPercent: Double,
    val dailyCost: Double,
    val recommendation: String,
    val createdAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
