package com.example.blooddonation.domain.models

/** Un hôpital localisé par l'API (adresse + coordonnées GPS). */
data class HospitalPlace(
    val name: String,
    val address: String,
    val type: String,        // par exemple "hospital" ou "clinic"
    val latitude: Double,
    val longitude: Double
)