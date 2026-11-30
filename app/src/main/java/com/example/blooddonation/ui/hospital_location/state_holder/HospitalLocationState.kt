package com.example.blooddonation.ui.hospital_location.state_holder

import com.example.blooddonation.domain.models.HospitalPlace

data class HospitalLocationState(
    val isLoading: Boolean = false,
    val place: HospitalPlace? = null,
    val error: String = ""
)