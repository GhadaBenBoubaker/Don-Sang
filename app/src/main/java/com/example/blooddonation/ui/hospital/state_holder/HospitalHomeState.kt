package com.example.blooddonation.ui.hospital.state_holder

import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.ResponseStatus

data class HospitalHomeState(
    val isLoading: Boolean = true,
    val hospital: AppUser? = null,
    val requests: List<BloodRequest> = emptyList(),      // toutes les demandes de CET hôpital
    val responses: List<DonorResponse> = emptyList()     // toutes les réponses reçues
) {
    // Demandes en cours (onglet "Demandes") et terminées (onglet "Historique")
    val openRequests: List<BloodRequest>
        get() = requests.filter { it.status == RequestStatus.OPEN }
    val closedRequests: List<BloodRequest>
        get() = requests.filter { it.status == RequestStatus.CLOSED }

    // Statistiques pour l'onglet "Profil"
    val completedDonations: Int
        get() = responses.count { it.status == ResponseStatus.COMPLETED }
    val pendingResponses: Int
        get() {
            val openIds = openRequests.map { it.id }.toSet()
            return responses.count { it.status == ResponseStatus.PENDING && it.requestId in openIds }
        }

    /** Nombre de réponses d'un certain statut pour une demande donnée. */
    fun countFor(requestId: String, status: ResponseStatus): Int =
        responses.count { it.requestId == requestId && it.status == status }
}