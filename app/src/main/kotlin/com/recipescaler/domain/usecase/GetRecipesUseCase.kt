package com.recipescaler.domain.usecase

import com.recipescaler.data.repository.RecipeRepository
import com.recipescaler.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

class GetRecipesUseCase(private val repository: RecipeRepository) {
    operator fun invoke(): Flow<List<Recipe>> {
        return repository.getAllRecipes()
    }
}