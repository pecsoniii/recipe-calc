package com.recipescaler.domain.model

data class ScaledIngredient(
    val name: String,
    val originalAmount: Double,
    val originalUnit: String,
    val scaledAmount: Double,
    val scaledUnit: String,
    val scaledAmountMetric: Double?, // e.g., "240" if converting cup to g
    val scaledUnitMetric: String?, // e.g., "g"
    val formattedScaled: String, // "1⅓ cup" (user-friendly)
    val formattedMetric: String? // "320g"
)