package com.example.blooddonation.ui.hospital.state_holder

import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.DonorResponse

data class RequestDetailState(
    val isLoading: Boolean = true,
    val request: BloodRequest? = null,
    val responses: List<DonorResponse> = emptyList(),   // les donneurs qui ont répondu
    val isWorking: Boolean = false,                      // une action est en cours
    val message: String = ""
)