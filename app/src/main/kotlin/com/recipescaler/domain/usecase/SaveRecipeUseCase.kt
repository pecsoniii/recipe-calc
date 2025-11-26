package com.recipescaler.domain.usecase

import com.recipescaler.data.db.entity.RecipeEntity
import com.recipescaler.data.repository.RecipeRepository
import com.recipescaler.domain.model.Ingredient

class SaveRecipeUseCase(private val repository: RecipeRepository) {
    suspend operator fun invoke(
        name: String,
        originalServings: Int,
        ingredients: List<Ingredient>,
        description: String = "",
        recipeId: Long? = null
    ): Long {
        val entity = RecipeEntity(
            id = recipeId ?: 0,
            name = name,
            originalServings = originalServings,
            description = description,
            modifiedAt = System.currentTimeMillis()
        )
        return repository.saveRecipe(entity, ingredients)
    }
}