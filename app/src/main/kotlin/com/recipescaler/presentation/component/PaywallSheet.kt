package com.recipescaler.presentation.component

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recipescaler.presentation.theme.RecipeScalerTheme

@Composable
fun PaywallSheet(
    isPurchasing: Boolean,
    purchaseError: String?,
    formattedPrice: String,
    onDismiss: () -> Unit,
    onLaunchPurchase: (Activity) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Unlock Premium",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = RecipeScalerTheme.colors.text
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Save unlimited recipes, export grocery lists, and more.",
            textAlign = TextAlign.Center,
            color = RecipeScalerTheme.colors.textSecondary,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // Feature List
        listOf(
            "✓ Unlimited recipes",
            "✓ Export grocery lists",
            "✓ Advanced features"
        ).forEach { feature ->
            Text(
                text = feature,
                fontSize = 14.sp,
                color = RecipeScalerTheme.colors.text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Purchase Button
        Button(
            onClick = {
                if (activity != null) {
                    onLaunchPurchase(activity)
                }
            },
            enabled = !isPurchasing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RecipeScalerTheme.colors.primary,
                contentColor = RecipeScalerTheme.colors.btnPrimaryText
            )
        ) {
            if (isPurchasing) {
                CircularProgressIndicator(
                    color = RecipeScalerTheme.colors.btnPrimaryText,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text("Unlock for $formattedPrice")
            }
        }

        if (purchaseError != null) {
            Text(
                text = purchaseError,
                color = RecipeScalerTheme.colors.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        // Dismiss Button
        TextButton(onClick = onDismiss) {
            Text("Maybe Later", color = RecipeScalerTheme.colors.textSecondary)
        }
    }
}