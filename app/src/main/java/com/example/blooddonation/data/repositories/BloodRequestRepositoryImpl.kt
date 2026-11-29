package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.FakeDataSource
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.domain.models.Urgency
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.combine

class BloodRequestRepositoryImpl @Inject constructor(
    private val dataSource: FakeDataSource
) : BloodRequestRepository {

    // --- Côté donneur ---

    override fun observeOpenRequests(): Flow<List<BloodRequest>> =
        dataSource.requests.map { list ->
            list.filter { it.status == RequestStatus.OPEN }.sortedByDescending { it.createdAt }
        }

    override fun observeDonorResponses(donorId: String): Flow<List<DonorResponse>> =
        dataSource.responses.map { list -> list.filter { it.donorId == donorId } }

    override suspend fun respondToRequest(requestId: String, donor: Donor) {
        delay(400)
        val alreadyResponded = dataSource.responses.value.any {
            it.requestId == requestId && it.donorId == donor.id
        }
        if (alreadyResponded) return
        // La réponse démarre "en attente" : l'hôpital doit la confirmer
        dataSource.responses.update {
            it + DonorResponse(
                id = UUID.randomUUID().toString(),
                requestId = requestId,
                donorId = donor.id,
                donorName = donor.name,
                bloodType = donor.bloodType,
                respondedAt = System.currentTimeMillis(),
                status = ResponseStatus.PENDING
            )
        }
    }

    // --- Côté hôpital ---

    override fun observeHospitalRequests(hospitalId: String): Flow<List<BloodRequest>> =
        dataSource.requests.map { list ->
            list.filter { it.hospitalId == hospitalId }.sortedByDescending { it.createdAt }
        }

    override fun observeResponses(requestId: String): Flow<List<DonorResponse>> =
        dataSource.responses.map { list ->
            list.filter { it.requestId == requestId }.sortedByDescending { it.respondedAt }
        }

    /** Toutes les réponses reçues sur les demandes de CET hôpital. */
    override fun observeHospitalResponses(hospitalId: String): Flow<List<DonorResponse>> =
        combine(dataSource.requests, dataSource.responses) { requests, responses ->
            val myRequestIds = requests.filter { it.hospitalId == hospitalId }.map { it.id }.toSet()
            responses.filter { it.requestId in myRequestIds }
        }

    override suspend fun publishRequest(
        hospitalId: String,
        hospitalName: String,
        bloodType: BloodType,
        unitsNeeded: Int,
        urgency: Urgency,
        city: String
    ) {
        delay(400)
        val request = BloodRequest(
            id = UUID.randomUUID().toString(),
            hospitalId = hospitalId,
            hospitalName = hospitalName,
            bloodType = bloodType,
            unitsNeeded = unitsNeeded,
            urgency = urgency,
            city = city,
            createdAt = System.currentTimeMillis()
        )
        dataSource.requests.update { it + request }
    }

    /** L'hôpital accepte ou refuse la réponse d'un donneur. */
    override suspend fun reviewResponse(responseId: String, accept: Boolean) {
        delay(300)
        val response = dataSource.responses.value.firstOrNull { it.id == responseId }
            ?: throw IllegalStateException("Réponse introuvable")
        if (response.status != ResponseStatus.PENDING) {
            throw IllegalStateException("Cette réponse a déjà été traitée")
        }
        val request = dataSource.requests.value.firstOrNull { it.id == response.requestId }
            ?: throw IllegalStateException("Demande introuvable")
        if (request.status == RequestStatus.CLOSED) {
            throw IllegalStateException("La demande est clôturée")
        }
        if (accept && request.unitsCollected >= request.unitsNeeded) {
            throw IllegalStateException("Objectif déjà atteint : tu ne peux plus accepter de donneur")
        }

        val newStatus = if (accept) ResponseStatus.ACCEPTED else ResponseStatus.REJECTED
        dataSource.responses.update { list ->
            list.map { if (it.id == responseId) it.copy(status = newStatus) else it }
        }
        // Seuls les donneurs acceptés comptent dans la barre de progression
        if (accept) {
            dataSource.requests.update { list ->
                list.map {
                    if (it.id == request.id) it.copy(unitsCollected = it.unitsCollected + 1) else it
                }
            }
        }
    }

    /** L'hôpital confirme que le don a eu lieu : historique + dernier don du donneur. */
    override suspend fun completeDonation(responseId: String) {
        delay(300)
        val response = dataSource.responses.value.firstOrNull { it.id == responseId }
            ?: throw IllegalStateException("Réponse introuvable")
        if (response.status != ResponseStatus.ACCEPTED) {
            throw IllegalStateException("Le donneur doit d'abord être accepté")
        }
        val request = dataSource.requests.value.firstOrNull { it.id == response.requestId }
            ?: throw IllegalStateException("Demande introuvable")
        val now = System.currentTimeMillis()

        // 1) la réponse passe à "Don effectué"
        dataSource.responses.update { list ->
            list.map { if (it.id == responseId) it.copy(status = ResponseStatus.COMPLETED) else it }
        }
        // 2) le don est ajouté à l'historique du donneur
        dataSource.history.update {
            it + DonationRecord(
                id = UUID.randomUUID().toString(),
                donorId = response.donorId,
                hospitalName = request.hospitalName,
                bloodType = response.bloodType,
                date = now
            )
        }
        // 3) son dernier don est mis à jour → il devient non éligible pendant 56 jours
        dataSource.donors.update { list ->
            list.map { if (it.id == response.donorId) it.copy(lastDonationDate = now) else it }
        }
    }

    override suspend fun closeRequest(requestId: String) {
        delay(300)
        dataSource.requests.update { list ->
            list.map { if (it.id == requestId) it.copy(status = RequestStatus.CLOSED) else it }
        }
    }
}