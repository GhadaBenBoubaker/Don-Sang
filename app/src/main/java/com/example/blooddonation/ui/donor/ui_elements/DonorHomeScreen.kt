package com.example.blooddonation.ui.donor.ui_elements

import androidx.compose.runtime.Composable
import com.example.blooddonation.ui.components.PlaceholderScreen

@Composable
fun DonorHomeScreen(onSignedOut: () -> Unit) {
    PlaceholderScreen(
        title = "Accueil donneur",
        actions = listOf("Se déconnecter" to onSignedOut)
    )
}