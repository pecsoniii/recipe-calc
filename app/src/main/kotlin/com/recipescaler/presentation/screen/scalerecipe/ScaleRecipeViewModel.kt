package com.recipescaler.presentation.screen.scalerecipe

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipescaler.data.repository.RecipeRepository
import com.recipescaler.domain.model.Recipe
import com.recipescaler.domain.model.ScaledIngredient
import com.recipescaler.domain.usecase.ScaleRecipeUseCase
import com.recipescaler.util.AnalyticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScaleRecipeViewModel @Inject constructor(
    private val scaleRecipeUseCase: ScaleRecipeUseCase,
    private val analyticsManager: AnalyticsManager,
    private val recipeRepository: RecipeRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recipeId: Long = savedStateHandle.get<Long>("recipe_id") ?: 0L

    private val _recipe = MutableStateFlow<Recipe?>(null)
    val recipe: StateFlow<Recipe?> = _recipe.asStateFlow()

    private val _desiredServings = MutableStateFlow(1)
    val desiredServings: StateFlow<Int> = _desiredServings.asStateFlow()

    private val _scaledIngredients = MutableStateFlow<List<ScaledIngredient>>(emptyList())
    val scaledIngredients: StateFlow<List<ScaledIngredient>> = _scaledIngredients.asStateFlow()

    init {
        viewModelScope.launch {
            _recipe.value = recipeRepository.getRecipeById(recipeId)
            _recipe.value?.let {
                _desiredServings.value = it.originalServings
                updateScaledIngredients()
            }
        }
    }

    fun setDesiredServings(servings: Int) {
        _desiredServings.value = servings.coerceAtLeast(1)
        updateScaledIngredients()
    }

    private fun updateScaledIngredients() {
        val currentRecipe = _recipe.value ?: return
        _scaledIngredients.value = scaleRecipeUseCase(currentRecipe, _desiredServings.value)
    }

    fun copyGroceryListToClipboard(context: Context) {
        val text = _scaledIngredients.value
            .joinToString("\n") { "☐ ${it.name}: ${it.formattedScaled}" }

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("grocery_list", text))

        analyticsManager.logEvent("grocery_list_copied", emptyMap())
    }
}