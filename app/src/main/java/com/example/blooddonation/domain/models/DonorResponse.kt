package com.example.blooddonation.domain.models

data class DonorResponse(
    val id: String,
    val requestId: String,
    val donorId: String,
    val donorName: String,
    val bloodType: BloodType,
    val respondedAt: Long,
    val status: ResponseStatus = ResponseStatus.PENDING   // une nouvelle réponse est "en attente"
)