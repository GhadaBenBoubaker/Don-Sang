package com.example.blooddonation.ui.hospital.ui_elements

import androidx.compose.runtime.Composable
import com.example.blooddonation.ui.components.PlaceholderScreen

@Composable
fun RequestDetailScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Détail de la demande",
        actions = listOf("Retour" to onBack)
    )
}