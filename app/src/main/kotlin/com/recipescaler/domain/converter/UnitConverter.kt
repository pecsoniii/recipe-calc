package com.recipescaler.domain.converter

import kotlin.math.abs

object UnitConverter {
    data class ConversionResult(
        val scaledAmount: Double,
        val scaledUnit: String,
        val metricAmount: Double?,
        val metricUnit: String?,
        val formattedScaled: String,
        val formattedMetric: String?
    )

    // Conversions to grams (base metric)
    private val TO_GRAMS = mapOf(
        "cup" to 240.0,
        "tbsp" to 15.0,
        "tsp" to 5.0,
        "oz" to 28.35,
        "lb" to 453.6,
        "g" to 1.0,
        "ml" to 1.0, // Assume 1:1 for water/thin liquids
        "pinch" to 0.3
    )

    fun convertUnits(
        originalAmount: Double,
        originalUnit: String,
        targetUnit: String
    ): Double {
        val amountInGrams = originalAmount * (TO_GRAMS[originalUnit.lowercase()] ?: 1.0)
        return amountInGrams / (TO_GRAMS[targetUnit.lowercase()] ?: 1.0)
    }

    fun scaleIngredient(
        originalAmount: Double,
        originalUnit: String,
        scaleFactor: Double,
        showMetricAlternative: Boolean = true
    ): ConversionResult {
        val scaledAmount = originalAmount * scaleFactor
        val rounded = roundFraction(scaledAmount)
        val formattedScaled = formatAmount(rounded)

        var metricAmount: Double? = null
        var metricUnit: String? = null
        var formattedMetric: String? = null

        if (showMetricAlternative && originalUnit.lowercase() !in listOf("g", "ml")) {
            val gramAmount = originalAmount * (TO_GRAMS[originalUnit.lowercase()] ?: 1.0)
            metricAmount = gramAmount * scaleFactor
            metricUnit = if (originalUnit.lowercase() in listOf("cup", "tbsp", "tsp", "oz", "lb")) "g" else "ml"
            formattedMetric = formatAmount(metricAmount)
        }

        return ConversionResult(
            scaledAmount = rounded,
            scaledUnit = originalUnit,
            metricAmount = metricAmount,
            metricUnit = metricUnit,
            formattedScaled = formattedScaled,
            formattedMetric = formattedMetric
        )
    }

    private fun roundFraction(amount: Double): Double {
        val fractions = listOf(0.0, 0.25, 0.33, 0.5, 0.67, 0.75, 1.0)
        val whole = amount.toInt()
        val decimal = amount - whole

        val closest = fractions.minByOrNull { abs(it - decimal) } ?: 0.0
        return whole + closest
    }

    private fun formatAmount(amount: Double): String {
        val whole = amount.toInt()
        val decimal = amount - whole

        return when {
            decimal == 0.0 -> whole.toString()
            decimal == 0.25 -> if (whole > 0) "$whole¼" else "¼"
            decimal == 0.33 -> if (whole > 0) "$whole⅓" else "⅓"
            decimal == 0.5 -> if (whole > 0) "$whole½" else "½"
            decimal == 0.67 -> if (whole > 0) "$whole⅔" else "⅔"
            decimal == 0.75 -> if (whole > 0) "$whole¾" else "¾"
            else -> String.format("%.2f", amount)
        }
    }

    fun parseAmount(input: String): Double {
        return when {
            input.contains("½") -> (input.replace("½", "").toDoubleOrNull() ?: 0.0) + 0.5
            input.contains("¼") -> (input.replace("¼", "").toDoubleOrNull() ?: 0.0) + 0.25
            input.contains("¾") -> (input.replace("¾", "").toDoubleOrNull() ?: 0.0) + 0.75
            input.contains("⅓") -> (input.replace("⅓", "").toDoubleOrNull() ?: 0.0) + 0.33
            input.contains("⅔") -> (input.replace("⅔", "").toDoubleOrNull() ?: 0.0) + 0.67
            input.contains("/") -> {
                val parts = input.split("/")
                (parts[0].toDoubleOrNull() ?: 0.0) / (parts[1].toDoubleOrNull() ?: 1.0)
            }
            else -> input.toDoubleOrNull() ?: 0.0
        }
    }
}