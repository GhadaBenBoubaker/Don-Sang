package com.example.blooddonation.ui.auth.state_holder

data class ProfileState(
    val isLoading: Boolean = false,
    val message: String = "",
    val isError: Boolean = false,   // true = le message est une erreur
    val successCount: Int = 0       // +1 à chaque succès : sert à refermer les formulaires
)