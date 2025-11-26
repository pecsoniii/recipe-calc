package com.recipescaler.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recipescaler.domain.model.Recipe
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun RecipeListItem(
    recipe: Recipe,
    onTap: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap),
        colors = CardDefaults.cardColors(containerColor = RecipeScalerTheme.colors.surface),
        border = BorderStroke(1.dp, RecipeScalerTheme.colors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = RecipeScalerTheme.colors.text
                )
                Text(
                    text = "${recipe.ingredients.size} ingredients • ${recipe.originalServings} servings",
                    fontSize = 12.sp,
                    color = RecipeScalerTheme.colors.textSecondary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = RecipeScalerTheme.colors.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}