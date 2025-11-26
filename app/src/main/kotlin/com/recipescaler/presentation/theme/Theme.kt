package com.recipescaler.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val primary: Color,
    val error: Color,
    val success: Color,
    val surface: Color,
    val cardBorder: Color,
    val text: Color,
    val textSecondary: Color,
    val btnPrimaryText: Color,
    val secondary: Color,
    val border: Color
)

private val LightColors = AppColors(
    primary = Purple40,
    error = Color.Red,
    success = Color.Green,
    surface = Color.White,
    cardBorder = Color.LightGray,
    text = Color.Black,
    textSecondary = Color.Gray,
    btnPrimaryText = Color.White,
    secondary = Color(0xFFF0F0F0),
    border = Color.DarkGray
)

private val DarkColors = AppColors(
    primary = Purple80,
    error = Color(0xFFCF6679),
    success = Color(0xFF66BB6A),
    surface = Color(0xFF121212),
    cardBorder = Color(0xFF424242),
    text = Color.White,
    textSecondary = Color.LightGray,
    btnPrimaryText = Color.Black,
    secondary = Color(0xFF2C2C2C),
    border = Color.LightGray
)

private val LocalColors = staticCompositionLocalOf { LightColors }

object RecipeScalerTheme {
    val colors: AppColors
        @Composable
        get() = LocalColors.current
}

@Composable
fun RecipeScalerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalColors provides colors) {
        content()
    }
}