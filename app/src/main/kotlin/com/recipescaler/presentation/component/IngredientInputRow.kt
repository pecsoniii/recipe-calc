package com.recipescaler.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recipescaler.presentation.screen.addrecipe.IngredientInput
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun IngredientInputRow(
    ingredient: IngredientInput,
    onUpdate: (IngredientInput) -> Unit,
    onDelete: () -> Unit
) {
    val units = listOf("cup", "tbsp", "tsp", "g", "ml", "oz", "lb", "pinch")
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ingredient Name (50%)
        OutlinedTextField(
            value = ingredient.name,
            onValueChange = { onUpdate(ingredient.copy(name = it)) },
            label = { Text("Ingredient") },
            modifier = Modifier.weight(0.5f),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RecipeScalerTheme.colors.primary,
                unfocusedBorderColor = RecipeScalerTheme.colors.border
            )
        )

        // Amount (25%)
        OutlinedTextField(
            value = ingredient.amount,
            onValueChange = { onUpdate(ingredient.copy(amount = it)) },
            label = { Text("Amt") },
            modifier = Modifier.weight(0.25f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RecipeScalerTheme.colors.primary,
                unfocusedBorderColor = RecipeScalerTheme.colors.border
            )
        )

        // Unit Dropdown (25%)
        Box(modifier = Modifier.weight(0.25f)) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = RecipeScalerTheme.colors.text
                ),
                border = BorderStroke(1.dp, RecipeScalerTheme.colors.border)
            ) {
                Text(ingredient.unit, fontSize = 12.sp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                units.forEach { unit ->
                    DropdownMenuItem(
                        text = { Text(unit) },
                        onClick = {
                            onUpdate(ingredient.copy(unit = unit))
                            expanded = false
                        }
                    )
                }
            }
        }

        // Delete Button
        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = RecipeScalerTheme.colors.error,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}