package com.example.blooddonation.domain.models

data class Donor(
    val id: String,
    val name: String,
    val bloodType: BloodType,
    val city: String,
    val lastDonationDate: Long?,   // null = jamais donné
    val birthDate: Long
)