package com.recipescaler.presentation.screen.home

import android.app.Activity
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

    private val _navigateToaddRecipe = MutableStateFlow(false)
    val navigateToAddRecipe: StateFlow<Boolean> = _navigateToaddRecipe.asStateFlow()

    private val _isPurchasing = MutableStateFlow(false)
    val isPurchasing: StateFlow<Boolean> = _isPurchasing.asStateFlow()

    private val _purchaseError = MutableStateFlow<String?>(null)
    val purchaseError: StateFlow<String?> = _purchaseError.asStateFlow()

    private val _formattedPrice = MutableStateFlow("$2.99")
    val formattedPrice: StateFlow<String> = _formattedPrice.asStateFlow()

    init {
        viewModelScope.launch {
            getRecipesUseCase().collect { recipes ->
                _uiState.value = HomeUiState.Success(recipes)
            }
        }

        viewModelScope.launch {
            billingRepository.isPremium().collect { premium ->
                _isPremium.value = premium
                if (premium) {
                    _showPaywall.value = false
                }
            }
        }

        viewModelScope.launch {
            billingRepository.getProductDetails().collect { productDetails ->
                productDetails?.oneTimePurchaseOfferDetails?.let {
                    _formattedPrice.value = it.formattedPrice
                }
            }
        }
    }

    fun deleteRecipe(recipeId: Long) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId)
            analyticsManager.logEvent("recipe_deleted", mapOf("recipe_id" to recipeId.toString()))
        }
    }

    fun onAddRecipeClicked() {
        viewModelScope.launch {
            val count = recipeRepository.getRecipeCount()
            if (count >= 5 && !_isPremium.value) {
                analyticsManager.logEvent("paywall_shown", mapOf("trigger" to "recipe_limit"))
                _showPaywall.value = true
            } else {
                _navigateToaddRecipe.value = true
            }
        }
    }

    fun onNavigateToAddRecipeConsumed() {
        _navigateToaddRecipe.value = false
    }

    fun hidePaywall() {
        _showPaywall.value = false
    }

    fun launchPurchase(activity: Activity) {
        viewModelScope.launch {
            try {
                _isPurchasing.value = true
                val success = billingRepository.launchBillingFlow(activity)
                if (success) {
                    analyticsManager.logEvent("purchase_initiated", emptyMap())
                }
            } catch (e: Exception) {
                _purchaseError.value = e.message ?: "Purchase failed"
                analyticsManager.logEvent("purchase_error", mapOf("error" to (e.message ?: "unknown")))
            } finally {
                _isPurchasing.value = false
            }
        }
    }

    fun dismissPurchaseError() {
        _purchaseError.value = null
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val recipes: List<Recipe>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}