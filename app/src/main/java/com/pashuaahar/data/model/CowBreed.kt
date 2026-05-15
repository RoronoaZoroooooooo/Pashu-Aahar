package com.pashuaahar.data.model

enum class CowBreed(val label: String, val proteinMultiplier: Double, val energyMultiplier: Double) {
    Jersey("Jersey", 1.05, 1.05),
    Desi("Desi", 0.92, 0.95),
    HF("HF", 1.15, 1.12);

    companion object {
        fun fromLabel(label: String): CowBreed = entries.firstOrNull { it.label == label } ?: Jersey
    }
}
