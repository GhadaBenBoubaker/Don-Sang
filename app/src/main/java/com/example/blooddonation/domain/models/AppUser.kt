package com.example.blooddonation.domain.models
//C'est l'utilisateur connecté, donneur ou hôpital
data class AppUser(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val city: String
)