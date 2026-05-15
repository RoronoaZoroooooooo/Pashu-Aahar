package com.pashuaahar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farmer_profile")
data class FarmerProfileEntity(
    @PrimaryKey val uid: String,
    val phoneNumber: String,
    val farmerName: String,
    val villageName: String,
    val preferredLanguage: String,
    val updatedAt: Long = System.currentTimeMillis()
)
