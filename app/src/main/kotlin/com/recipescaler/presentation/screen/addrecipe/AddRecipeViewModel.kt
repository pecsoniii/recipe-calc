package com.recipescaler.presentation.screen.addrecipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipescaler.domain.model.Ingredient
import com.recipescaler.domain.usecase.SaveRecipeUseCase
import com.recipescaler.util.AnalyticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddRecipeViewModel @Inject constructor(
    private val saveRecipeUseCase: SaveRecipeUseCase,
    private val analyticsManager: AnalyticsManager
) : ViewModel() {

    private val _recipeName = MutableStateFlow("")
    val recipeName: StateFlow<String> = _recipeName.asStateFlow()

    private val _servings = MutableStateFlow("1")
    val servings: StateFlow<String> = _servings.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _ingredients = MutableStateFlow<List<IngredientInput>>(emptyList())
    val ingredients: StateFlow<List<IngredientInput>> = _ingredients.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    fun setRecipeName(name: String) {
        _recipeName.value = name
    }

    fun setServings(servings: String) {
        _servings.value = servings
    }

    fun setDescription(desc: String) {
        _description.value = desc
    }

    fun addIngredient() {
        val currentList = _ingredients.value.toMutableList()
        currentList.add(IngredientInput())
        _ingredients.value = currentList
    }

    fun updateIngredient(index: Int, ingredient: IngredientInput) {
        val currentList = _ingredients.value.toMutableList()
        if (index < currentList.size) {
            currentList[index] = ingredient
            _ingredients.value = currentList
        }
    }

    fun removeIngredient(index: Int) {
        val currentList = _ingredients.value.toMutableList()
        if (index < currentList.size) {
            currentList.removeAt(index)
            _ingredients.value = currentList
        }
    }

    fun saveRecipe() {
        if (!isValidInput()) return

        viewModelScope.launch {
            try {
                _isLoading.value = true
                val servingCount = _servings.value.toIntOrNull() ?: 1

                val ingredientList = _ingredients.value.map {
                    Ingredient(
                        id = 0,
                        recipeId = 0,
                        name = it.name,
                        amount = it.amount.toDoubleOrNull() ?: 0.0,
                        unit = it.unit
                    )
                }

                saveRecipeUseCase(
                    name = _recipeName.value,
                    originalServings = servingCount,
                    ingredients = ingredientList,
                    description = _description.value
                )

                analyticsManager.logEvent("recipe_saved", mapOf(
                    "ingredient_count" to ingredientList.size.toString()
                ))

                _saveSuccess.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun isValidInput(): Boolean {
        return _recipeName.value.isNotBlank() &&
                _servings.value.toIntOrNull() ?: 0 > 0 &&
                _ingredients.value.isNotEmpty() &&
                _ingredients.value.all { it.name.isNotBlank() && it.amount.isNotBlank() && it.unit.isNotBlank() }
    }
}

data class IngredientInput(
    val name: String = "",
    val amount: String = "",
    val unit: String = "cup"
)