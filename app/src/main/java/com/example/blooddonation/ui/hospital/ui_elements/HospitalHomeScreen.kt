package com.example.blooddonation.ui.hospital.ui_elements

import androidx.compose.runtime.Composable
import com.example.blooddonation.ui.components.PlaceholderScreen

@Composable
fun HospitalHomeScreen(
    onNavigateToPublish: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onSignedOut: () -> Unit
) {
    PlaceholderScreen(
        title = "Accueil hôpital",
        actions = listOf(
            "Publier une demande" to onNavigateToPublish,
            "Voir la demande r1" to { onNavigateToDetail("r1") },
            "Se déconnecter" to onSignedOut
        )
    )
}