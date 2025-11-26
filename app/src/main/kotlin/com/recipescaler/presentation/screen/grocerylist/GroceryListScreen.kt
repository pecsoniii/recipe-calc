package com.recipescaler.presentation.screen.grocerylist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipescaler.domain.model.Recipe

@Composable
fun GroceryListScreen(
    viewModel: GroceryListViewModel = hiltViewModel(),
    paddingValues: PaddingValues
) {
    val recipes by viewModel.recipes.collectAsState()
    val selectedRecipes by viewModel.selectedRecipes.collectAsState()
    val generatedList by viewModel.generatedList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Text(
            text = "Generate Grocery List",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(recipes.size) { index ->
                RecipeSelectionCard(
                    recipe = recipes[index],
                    isSelected = selectedRecipes.containsKey(recipes[index].id),
                    servings = selectedRecipes[recipes[index].id] ?: recipes[index].originalServings,
                    onRecipeSelected = { isSelected ->
                        viewModel.onRecipeSelected(recipes[index].id, isSelected)
                    },
                    onServingsChanged = { servings ->
                        viewModel.onServingsChanged(recipes[index].id, servings)
                    }
                )
            }
        }

        Button(
            onClick = { viewModel.generateGroceryList() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = selectedRecipes.isNotEmpty()
        ) {
            Text("Generate")
        }

        if (generatedList.isNotBlank()) {
            Text(
                text = "Generated List:",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            Text(text = generatedList)
        }
    }
}

@Composable
fun RecipeSelectionCard(
    recipe: Recipe,
    isSelected: Boolean,
    servings: Int,
    onRecipeSelected: (Boolean) -> Unit,
    onServingsChanged: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onRecipeSelected
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(text = recipe.name, fontWeight = FontWeight.SemiBold)
                if (isSelected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Servings:")
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedTextField(
                            value = servings.toString(),
                            onValueChange = { onServingsChanged(it.toIntOrNull() ?: 1) },
                            modifier = Modifier.width(60.dp)
                        )
                    }
                }
            }
        }
    }
}