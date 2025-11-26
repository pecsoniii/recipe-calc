package com.recipescaler.presentation.screen.addrecipe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipescaler.presentation.component.IngredientInputRow
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun AddRecipeScreen(
    viewModel: AddRecipeViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    paddingValues: PaddingValues
) {
    val recipeName by viewModel.recipeName.collectAsState()
    val servings by viewModel.servings.collectAsState()
    val description by viewModel.description.collectAsState()
    val ingredients by viewModel.ingredients.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            onNavigateBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Back Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "New Recipe",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        // Recipe Name Input
        OutlinedTextField(
            value = recipeName,
            onValueChange = { viewModel.setRecipeName(it) },
            label = { Text("Recipe Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RecipeScalerTheme.colors.primary,
                unfocusedBorderColor = RecipeScalerTheme.colors.border
            )
        )

        // Servings Input
        OutlinedTextField(
            value = servings,
            onValueChange = { viewModel.setServings(it) },
            label = { Text("Original Servings") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RecipeScalerTheme.colors.primary,
                unfocusedBorderColor = RecipeScalerTheme.colors.border
            )
        )

        // Description Input (optional)
        OutlinedTextField(
            value = description,
            onValueChange = { viewModel.setDescription(it) },
            label = { Text("Description (optional)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(bottom = 16.dp),
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RecipeScalerTheme.colors.primary,
                unfocusedBorderColor = RecipeScalerTheme.colors.border
            )
        )

        // Ingredients Section
        Text(
            text = "Ingredients",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        ingredients.forEachIndexed { index, ingredient ->
            IngredientInputRow(
                ingredient = ingredient,
                onUpdate = { updated -> viewModel.updateIngredient(index, updated) },
                onDelete = { viewModel.removeIngredient(index) }
            )
        }

        // Add Ingredient Button
        Button(
            onClick = { viewModel.addIngredient() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Ingredient",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Ingredient")
        }

        // Save Button
        Button(
            onClick = { viewModel.saveRecipe() },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text("Save Recipe")
            }
        }
    }
}