package com.example.blooddonation.domain.models

data class DonationRecord(
    val id: String,
    val donorId: String,
    val hospitalName: String,
    val bloodType: BloodType,
    val date: Long
)