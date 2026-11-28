package com.example.blooddonation.ui.hospital.ui_elements

import androidx.compose.runtime.Composable
import com.example.blooddonation.ui.components.PlaceholderScreen

@Composable
fun PublishRequestScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Publier une demande",
        actions = listOf("Retour" to onBack)
    )
}