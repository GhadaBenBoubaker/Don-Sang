package com.example.blooddonation.ui.donor.state_holder

import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.EligibilityStatus
import com.example.blooddonation.domain.models.ResponseStatus

/** Tout ce que l'écran donneur doit afficher. L'écran ne fait que lire cet objet. */
data class DonorHomeState(
    val isLoading: Boolean = true,
    val donor: Donor? = null,
    val eligibility: EligibilityStatus = EligibilityStatus.Eligible,
    val requests: List<BloodRequest> = emptyList(),                    // demandes compatibles avec son groupe
    val responseStatuses: Map<String, ResponseStatus> = emptyMap(),    // demande → statut de MA réponse
    val history: List<DonationRecord> = emptyList(),
    val respondingRequestId: String? = null,                           // demande en cours d'envoi
    val message: String = ""                                           // message de succès ou d'erreur
)