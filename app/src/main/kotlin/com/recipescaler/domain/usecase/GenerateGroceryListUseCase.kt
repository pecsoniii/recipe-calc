package com.recipescaler.domain.usecase

import com.recipescaler.domain.model.Recipe
import com.recipescaler.domain.model.ScaledIngredient

class GenerateGroceryListUseCase(private val scaleRecipeUseCase: ScaleRecipeUseCase) {
    operator fun invoke(
        recipes: List<Pair<Recipe, Int>> // Pair of (Recipe, desired servings)
    ): String {
        val allIngredients = mutableListOf<ScaledIngredient>()

        recipes.forEach { (recipe, servings) ->
            val scaled = scaleRecipeUseCase(recipe, servings)
            allIngredients.addAll(scaled)
        }

        // Group by ingredient name, combine amounts
        val grouped = allIngredients
            .groupBy { it.name.lowercase() }
            .map { (_, items) ->
                items.first().copy(
                    formattedScaled = "${items.sumOf { it.scaledAmount }} ${items.first().scaledUnit}"
                )
            }
            .sortedBy { it.name }

        return grouped.joinToString("\n") { "☐ ${it.name}: ${it.formattedScaled}" }
    }
}