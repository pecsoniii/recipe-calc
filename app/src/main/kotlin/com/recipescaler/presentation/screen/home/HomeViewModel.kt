package com.recipescaler.presentation.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipescaler.data.repository.BillingRepository
import com.recipescaler.data.repository.RecipeRepository
import com.recipescaler.domain.model.Recipe
import com.recipescaler.domain.usecase.GetRecipesUseCase
import com.recipescaler.util.AnalyticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase,
    private val recipeRepository: RecipeRepository,
    private val billingRepository: BillingRepository,
    private val analyticsManager: AnalyticsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _showPaywall = MutableStateFlow(false)
    val showPaywall: StateFlow<Boolean> = _showPaywall.asStateFlow()

    init {
        viewModelScope.launch {
            getRecipesUseCase().collect { recipes ->
                _uiState.value = HomeUiState.Success(recipes)
            }
        }

        viewModelScope.launch {
            billingRepository.isPremium().collect { premium ->
                _isPremium.value = premium
            }
        }
    }

    fun deleteRecipe(recipeId: Long) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId)
            analyticsManager.logEvent("recipe_deleted", mapOf("recipe_id" to recipeId.toString()))
        }
    }

    fun attemptAddRecipe() {
        viewModelScope.launch {
            val count = recipeRepository.getRecipeCount()
            if (count >= 5 && !_isPremium.value) {
                analyticsManager.logEvent("paywall_shown", mapOf("trigger" to "recipe_limit"))
                _showPaywall.value = true
            }
        }
    }

    fun hidePaywall() {
        _showPaywall.value = false
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val recipes: List<Recipe>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}