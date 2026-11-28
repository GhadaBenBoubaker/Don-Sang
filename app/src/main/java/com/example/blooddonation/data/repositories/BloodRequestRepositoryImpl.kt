package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.FakeDataSource
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.Urgency
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

class BloodRequestRepositoryImpl @Inject constructor(
    private val dataSource: FakeDataSource
) : BloodRequestRepository {

    // --- Côté donneur ---

    override fun observeOpenRequests(): Flow<List<BloodRequest>> =
        dataSource.requests.map { list ->
            list.filter { it.status == RequestStatus.OPEN }.sortedByDescending { it.createdAt }
        }

    override fun observeRespondedRequestIds(donorId: String): Flow<Set<String>> =
        dataSource.responses.map { list ->
            list.filter { it.donorId == donorId }.map { it.requestId }.toSet()
        }

    override suspend fun respondToRequest(requestId: String, donor: Donor) {
        delay(400)
        val alreadyResponded = dataSource.responses.value.any {
            it.requestId == requestId && it.donorId == donor.id
        }
        if (alreadyResponded) return
        dataSource.responses.update {
            it + DonorResponse(
                id = UUID.randomUUID().toString(),
                requestId = requestId,
                donorId = donor.id,
                donorName = donor.name,
                bloodType = donor.bloodType,
                respondedAt = System.currentTimeMillis()
            )
        }
        dataSource.requests.update { list ->
            list.map { if (it.id == requestId) it.copy(unitsCollected = it.unitsCollected + 1) else it }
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

    override suspend fun closeRequest(requestId: String) {
        delay(300)
        dataSource.requests.update { list ->
            list.map { if (it.id == requestId) it.copy(status = RequestStatus.CLOSED) else it }
        }
    }
}