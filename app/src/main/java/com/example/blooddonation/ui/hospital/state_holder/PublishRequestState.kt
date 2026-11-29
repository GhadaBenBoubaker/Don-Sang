package com.example.blooddonation.ui.hospital.state_holder

import com.example.blooddonation.domain.models.AppUser

data class PublishRequestState(
    val hospital: AppUser? = null,
    val isLoading: Boolean = false,
    val error: String = "",
    val published: Boolean = false    // true quand la demande est enregistrée → l'écran se ferme
)