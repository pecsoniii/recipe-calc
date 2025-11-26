package com.recipescaler.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.recipescaler.presentation.screen.addrecipe.AddRecipeScreen
import com.recipescaler.presentation.screen.grocerylist.GroceryListScreen
import com.recipescaler.presentation.screen.home.HomeScreen
import com.recipescaler.presentation.screen.scalerecipe.ScaleRecipeScreen
import com.recipescaler.presentation.screen.settings.SettingsScreen

@Composable
fun RecipeScalerNavGraph(
    navController: NavHostController,
    paddingValues: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                viewModel = hiltViewModel(),
                onNavigateToAddRecipe = { navController.navigate("add_recipe") },
                onNavigateToScaleRecipe = { recipeId ->
                    navController.navigate("scale_recipe/$recipeId")
                },
                paddingValues = paddingValues
            )
        }

        composable("add_recipe") {
            AddRecipeScreen(
                viewModel = hiltViewModel(),
                onNavigateBack = { navController.popBackStack() },
                paddingValues = paddingValues
            )
        }

        composable(
            "scale_recipe/{recipe_id}",
            arguments = listOf(navArgument("recipe_id") { type = NavType.LongType })
        ) { backStackEntry ->
            ScaleRecipeScreen(
                viewModel = hiltViewModel(),
                onNavigateBack = { navController.popBackStack() },
                paddingValues = paddingValues
            )
        }

        composable("grocery_list") {
            GroceryListScreen(
                viewModel = hiltViewModel(),
                paddingValues = paddingValues
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = hiltViewModel(),
                paddingValues = paddingValues
            )
        }
    }
}