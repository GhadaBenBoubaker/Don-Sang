package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.dao.BloodRequestDao
import com.example.blooddonation.data.data_sources.local.entities.toDomain
import com.example.blooddonation.data.data_sources.local.entities.toEntity
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.Urgency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Repository qui combine DEUX sources (rôle décrit dans le cours) :
 *  - remote : Firestore (le serveur)
 *  - dao    : Room (la copie locale)
 *
 * LECTURE  : l'écran lit toujours Room ; Firestore sert à mettre Room à jour.
 * ÉCRITURE : on envoie à Firestore (il faut du réseau). Quand le serveur a accepté,
 *            son écoute temps réel met Room à jour, et donc l'écran aussi.
 */
class BloodRequestRepositoryImpl @Inject constructor(
    private val remote: FirebaseBloodRequestRepository,
    private val dao: BloodRequestDao
) : BloodRequestRepository {

    // ---------- Côté donneur ----------

    override fun observeOpenRequests(): Flow<List<BloodRequest>> = offlineFirst(
        local = dao.observeOpenRequests().map { list -> list.map { it.toDomain() } },
        remote = remote.observeOpenRequests(),
        saveRemote = { requests -> dao.replaceOpenRequests(requests.map { it.toEntity() }) }
    )

    override fun observeDonorResponses(donorId: String): Flow<List<DonorResponse>> = offlineFirst(
        local = dao.observeDonorResponses(donorId).map { list -> list.map { it.toDomain() } },
        remote = remote.observeDonorResponses(donorId),
        saveRemote = { responses -> dao.upsertResponses(responses.map { it.toEntity() }) }
    )

    override suspend fun respondToRequest(requestId: String, donor: Donor) =
        remote.respondToRequest(requestId, donor)

    // ---------- Côté hôpital ----------

    override fun observeHospitalRequests(hospitalId: String): Flow<List<BloodRequest>> = offlineFirst(
        local = dao.observeHospitalRequests(hospitalId).map { list -> list.map { it.toDomain() } },
        remote = remote.observeHospitalRequests(hospitalId),
        saveRemote = { requests -> dao.upsertRequests(requests.map { it.toEntity() }) }
    )

    override fun observeResponses(requestId: String): Flow<List<DonorResponse>> = offlineFirst(
        local = dao.observeResponses(requestId).map { list -> list.map { it.toDomain() } },
        remote = remote.observeResponses(requestId),
        saveRemote = { responses -> dao.upsertResponses(responses.map { it.toEntity() }) }
    )

    override fun observeHospitalResponses(hospitalId: String): Flow<List<DonorResponse>> = offlineFirst(
        local = dao.observeHospitalResponses(hospitalId).map { list -> list.map { it.toDomain() } },
        remote = remote.observeHospitalResponses(hospitalId),
        saveRemote = { responses -> dao.upsertResponses(responses.map { it.toEntity() }) }
    )

    override suspend fun publishRequest(
        hospitalId: String,
        hospitalName: String,
        bloodType: BloodType,
        unitsNeeded: Int,
        urgency: Urgency,
        city: String
    ) = remote.publishRequest(hospitalId, hospitalName, bloodType, unitsNeeded, urgency, city)

    override suspend fun reviewResponse(responseId: String, accept: Boolean) =
        remote.reviewResponse(responseId, accept)

    override suspend fun completeDonation(responseId: String) =
        remote.completeDonation(responseId)

    override suspend fun closeRequest(requestId: String) =
        remote.closeRequest(requestId)
}