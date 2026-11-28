package com.example.blooddonation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// On définit une seule palette (claire) : le design repose sur un fond blanc.
private val AppColors = lightColorScheme(
    primary = BloodRed,
    onPrimary = Color.White,
    secondary = TitleBlue,
    background = Color.White,
    onBackground = NavyText,
    surface = Color.White,
    onSurface = NavyText,
    primaryContainer = SoftPink,
    onPrimaryContainer = NavyText
)

@Composable
fun BloodDonationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = Typography,   // défini dans Type.kt (on ne le touche pas)
        content = content
    )
}