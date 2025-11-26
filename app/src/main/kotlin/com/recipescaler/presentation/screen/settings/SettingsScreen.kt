package com.recipescaler.presentation.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipescaler.domain.model.UnitSystem
import com.recipescaler.domain.model.UserPreferences
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    paddingValues: PaddingValues
) {
    val preferences by viewModel.userPreferences.collectAsState(initial = UserPreferences())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 20.dp),
            color = RecipeScalerTheme.colors.text
        )

        // Theme Selection
        Text(
            text = "Theme",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp),
            color = RecipeScalerTheme.colors.textSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Light", "Dark", "System").forEachIndexed { index, label ->
                OutlinedButton(
                    onClick = { viewModel.setTheme(index) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (preferences.theme == index) RecipeScalerTheme.colors.primary else Color.Transparent,
                        contentColor = if (preferences.theme == index) RecipeScalerTheme.colors.btnPrimaryText else RecipeScalerTheme.colors.text
                    )
                ) {
                    Text(label, fontSize = 12.sp)
                }
            }
        }

        // Unit System Selection
        Text(
            text = "Unit System",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp),
            color = RecipeScalerTheme.colors.textSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Imperial", "Metric").forEach { label ->
                val system = if (label == "Imperial") UnitSystem.IMPERIAL else UnitSystem.METRIC
                OutlinedButton(
                    onClick = { viewModel.setUnitSystem(system) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (preferences.defaultUnitSystem == system) RecipeScalerTheme.colors.primary else Color.Transparent,
                        contentColor = if (preferences.defaultUnitSystem == system) RecipeScalerTheme.colors.btnPrimaryText else RecipeScalerTheme.colors.text
                    )
                ) {
                    Text(label, fontSize = 12.sp)
                }
            }
        }
    }
}