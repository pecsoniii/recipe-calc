package com.recipescaler.presentation.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipescaler.presentation.component.PaywallSheet
import com.recipescaler.presentation.component.RecipeListItem
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToAddRecipe: () -> Unit,
    onNavigateToScaleRecipe: (Long) -> Unit,
    paddingValues: PaddingValues
) {
    val uiState by viewModel.uiState.collectAsState()
    val showPaywall by viewModel.showPaywall.collectAsState()
    val navigateToAddRecipe by viewModel.navigateToAddRecipe.collectAsState()
    val isPurchasing by viewModel.isPurchasing.collectAsState()
    val purchaseError by viewModel.purchaseError.collectAsState()
    val formattedPrice by viewModel.formattedPrice.collectAsState()

    if (navigateToAddRecipe) {
        LaunchedEffect(Unit) {
            onNavigateToAddRecipe()
            viewModel.onNavigateToAddRecipeConsumed()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "My Recipes",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
            color = RecipeScalerTheme.colors.text
        )

        // Add Recipe Button
        Button(
            onClick = { viewModel.onAddRecipeClicked() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RecipeScalerTheme.colors.primary,
                contentColor = RecipeScalerTheme.colors.btnPrimaryText
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Recipe",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add New Recipe")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recipe List
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = RecipeScalerTheme.colors.primary
                )
            }
            is HomeUiState.Success -> {
                val recipes = state.recipes
                if (recipes.isEmpty()) {
                    Text(
                        text = "No recipes yet. Tap + to add your first.",
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = RecipeScalerTheme.colors.textSecondary
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recipes.size) { index ->
                            RecipeListItem(
                                recipe = recipes[index],
                                onTap = { onNavigateToScaleRecipe(recipes[index].id) },
                                onDelete = { viewModel.deleteRecipe(recipes[index].id) }
                            )
                        }
                    }
                }
            }
            is HomeUiState.Error -> {
                Text(
                    text = state.message,
                    color = RecipeScalerTheme.colors.error
                )
            }
        }
    }

    if (showPaywall) {
        PaywallSheet(
            isPurchasing = isPurchasing,
            purchaseError = purchaseError,
            formattedPrice = formattedPrice,
            onDismiss = { viewModel.hidePaywall() },
            onLaunchPurchase = { activity -> viewModel.launchPurchase(activity) }
        )
    }
}