package com.recipescaler.presentation.screen.scalerecipe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipescaler.presentation.component.ScaledIngredientCard
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun ScaleRecipeScreen(
    viewModel: ScaleRecipeViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    paddingValues: PaddingValues
) {
    val recipe by viewModel.recipe.collectAsState()
    val desiredServings by viewModel.desiredServings.collectAsState()
    val scaledIngredients by viewModel.scaledIngredients.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = RecipeScalerTheme.colors.text
                )
            }
            Text(
                text = recipe?.name ?: "Scale Recipe",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                color = RecipeScalerTheme.colors.text
            )
        }

        if (recipe != null) {
            // Servings Adjustment
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Servings",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = RecipeScalerTheme.colors.textSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = { viewModel.setDesiredServings(desiredServings - 1) },
                            enabled = desiredServings > 1
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease",
                                tint = RecipeScalerTheme.colors.primary
                            )
                        }
                        Text(
                            text = "$desiredServings",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = RecipeScalerTheme.colors.text
                        )
                        IconButton(
                            onClick = { viewModel.setDesiredServings(desiredServings + 1) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase",
                                tint = RecipeScalerTheme.colors.primary
                            )
                        }
                    }
                    Slider(
                        value = desiredServings.toFloat(),
                        onValueChange = { viewModel.setDesiredServings(it.toInt()) },
                        valueRange = 1f..20f,
                        steps = 19,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                }
            }

            // Scaled Ingredients List
            Text(
                text = "Scaled Ingredients",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp),
                color = RecipeScalerTheme.colors.text
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scaledIngredients.size) { index ->
                    ScaledIngredientCard(scaledIngredients[index])
                }
            }

            // Copy to Clipboard Button
            Button(
                onClick = { viewModel.copyGroceryListToClipboard(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RecipeScalerTheme.colors.primary,
                    contentColor = RecipeScalerTheme.colors.btnPrimaryText
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copy Grocery List")
            }
        }
    }
}