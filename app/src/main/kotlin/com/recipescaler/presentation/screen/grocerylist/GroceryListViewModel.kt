package com.recipescaler.presentation.screen.grocerylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipescaler.domain.model.Recipe
import com.recipescaler.domain.usecase.GenerateGroceryListUseCase
import com.recipescaler.domain.usecase.GetRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroceryListViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase,
    private val generateGroceryListUseCase: GenerateGroceryListUseCase
) : ViewModel() {

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    private val _selectedRecipes = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val selectedRecipes: StateFlow<Map<Long, Int>> = _selectedRecipes.asStateFlow()

    private val _generatedList = MutableStateFlow("")
    val generatedList: StateFlow<String> = _generatedList.asStateFlow()

    init {
        viewModelScope.launch {
            getRecipesUseCase().collect {
                _recipes.value = it
            }
        }
    }

    fun onRecipeSelected(recipeId: Long, isSelected: Boolean) {
        val currentSelected = _selectedRecipes.value.toMutableMap()
        if (isSelected) {
            val recipe = _recipes.value.find { it.id == recipeId }
            if (recipe != null) {
                currentSelected[recipeId] = recipe.originalServings
            }
        } else {
            currentSelected.remove(recipeId)
        }
        _selectedRecipes.value = currentSelected
    }

    fun onServingsChanged(recipeId: Long, servings: Int) {
        val currentSelected = _selectedRecipes.value.toMutableMap()
        currentSelected[recipeId] = servings.coerceAtLeast(1)
        _selectedRecipes.value = currentSelected
    }

    fun generateGroceryList() {
        val recipesToScale = _recipes.value.filter { _selectedRecipes.value.containsKey(it.id) }
        val recipeAndServings = recipesToScale.map {
            it to (_selectedRecipes.value[it.id] ?: it.originalServings)
        }
        _generatedList.value = generateGroceryListUseCase(recipeAndServings)
    }
}