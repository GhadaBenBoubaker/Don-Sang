package com.example.blooddonation.ui.hospital.state_holder

import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.DonorResponse

data class RequestDetailState(
    val isLoading: Boolean = true,
    val request: BloodRequest? = null,
    val responses: List<DonorResponse> = emptyList(),   // donneurs qui ont répondu
    val isClosing: Boolean = false,
    val message: String = ""
)