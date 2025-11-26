package com.recipescaler.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recipescaler.domain.model.ScaledIngredient
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun ScaledIngredientCard(ingredient: ScaledIngredient) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RecipeScalerTheme.colors.surface),
        border = BorderStroke(1.dp, RecipeScalerTheme.colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = ingredient.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = RecipeScalerTheme.colors.text
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = ingredient.formattedScaled + " " + ingredient.scaledUnit,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = RecipeScalerTheme.colors.primary
                    )
                    if (ingredient.formattedMetric != null) {
                        Text(
                            text = "(≈ ${ingredient.formattedMetric} ${ingredient.scaledUnitMetric})",
                            fontSize = 12.sp,
                            color = RecipeScalerTheme.colors.textSecondary
                        )
                    }
                }
                Text(
                    text = "✓",
                    fontSize = 20.sp,
                    color = RecipeScalerTheme.colors.success
                )
            }
        }
    }
}