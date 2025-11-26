package com.recipescaler.domain.usecase

import com.recipescaler.domain.converter.UnitConverter
import com.recipescaler.domain.model.Recipe
import com.recipescaler.domain.model.ScaledIngredient

class ScaleRecipeUseCase {
    operator fun invoke(
        recipe: Recipe,
        newServings: Int
    ): List<ScaledIngredient> {
        val scaleFactor = newServings.toDouble() / recipe.originalServings.toDouble()

        return recipe.ingredients.map { ingredient ->
            val result = UnitConverter.scaleIngredient(
                ingredient.amount,
                ingredient.unit,
                scaleFactor,
                showMetricAlternative = true
            )

            ScaledIngredient(
                name = ingredient.name,
                originalAmount = ingredient.amount,
                originalUnit = ingredient.unit,
                scaledAmount = result.scaledAmount,
                scaledUnit = result.scaledUnit,
                scaledAmountMetric = result.metricAmount,
                scaledUnitMetric = result.metricUnit,
                formattedScaled = result.formattedScaled,
                formattedMetric = result.formattedMetric
            )
        }
    }
}