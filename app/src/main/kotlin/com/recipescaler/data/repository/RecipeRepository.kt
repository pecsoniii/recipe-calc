package com.recipescaler.data.repository

import com.recipescaler.data.db.dao.IngredientDao
import com.recipescaler.data.db.dao.RecipeDao
import com.recipescaler.data.db.entity.IngredientEntity
import com.recipescaler.data.db.entity.RecipeEntity
import com.recipescaler.domain.model.Ingredient
import com.recipescaler.domain.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest

class RecipeRepository(
    private val recipeDao: RecipeDao,
    private val ingredientDao: IngredientDao
) {
    suspend fun saveRecipe(recipe: RecipeEntity, ingredients: List<Ingredient>): Long {
        val recipeId = if (recipe.id == 0L) {
            recipeDao.insertRecipe(recipe)
        } else {
            recipeDao.updateRecipe(recipe)
            recipe.id
        }

        ingredientDao.deleteIngredientsByRecipe(recipeId)

        ingredients.forEach { ingredient ->
            ingredientDao.insertIngredient(
                IngredientEntity(
                    recipeId = recipeId,
                    name = ingredient.name,
                    amount = ingredient.amount,
                    unit = ingredient.unit,
                    sortOrder = ingredients.indexOf(ingredient)
                )
            )
        }

        return recipeId
    }

    fun getAllRecipes(): Flow<List<Recipe>> {
        return recipeDao.getAllRecipes().mapLatest { recipes ->
            recipes.map { recipe ->
                val ingredients = ingredientDao.getIngredientsByRecipe(recipe.id)
                recipe.toDomain(ingredients)
            }
        }
    }

    suspend fun getRecipeById(recipeId: Long): Recipe? {
        val recipeEntity = recipeDao.getRecipeById(recipeId) ?: return null
        val ingredients = ingredientDao.getIngredientsByRecipe(recipeId)
        return recipeEntity.toDomain(ingredients)
    }

    suspend fun deleteRecipe(recipeId: Long) {
        recipeDao.deleteRecipeById(recipeId)
    }

    suspend fun getRecipeCount(): Int {
        return recipeDao.getRecipeCount()
    }

    // Extension functions for mapping
    private fun RecipeEntity.toDomain(ingredients: List<IngredientEntity>): Recipe {
        return Recipe(
            id = id,
            name = name,
            originalServings = originalServings,
            description = description,
            ingredients = ingredients.map { it.toDomain() },
            createdAt = createdAt,
            modifiedAt = modifiedAt
        )
    }

    private fun IngredientEntity.toDomain(): Ingredient {
        return Ingredient(
            id = id,
            recipeId = recipeId,
            name = name,
            amount = amount,
            unit = unit
        )
    }
}