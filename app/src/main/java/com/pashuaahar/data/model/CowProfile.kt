package com.pashuaahar.data.model

data class CowProfile(
    val breed: CowBreed = CowBreed.Jersey,
    val ageYears: Int = 0,
    val weightKg: Double = 0.0,
    val currentMilkYieldLitres: Double = 0.0,
    val targetMilkYieldLitres: Double = 0.0
)
