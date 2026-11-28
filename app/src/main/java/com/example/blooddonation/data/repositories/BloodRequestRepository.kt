package com.example.blooddonation.data.repositories

import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.Urgency
import kotlinx.coroutines.flow.Flow

interface BloodRequestRepository {
    // --- Côté donneur ---
    fun observeOpenRequests(): Flow<List<BloodRequest>>
    fun observeRespondedRequestIds(donorId: String): Flow<Set<String>>
    suspend fun respondToRequest(requestId: String, donor: Donor)

    // --- Côté hôpital ---
    fun observeHospitalRequests(hospitalId: String): Flow<List<BloodRequest>>
    fun observeResponses(requestId: String): Flow<List<DonorResponse>>
    suspend fun publishRequest(
        hospitalId: String,
        hospitalName: String,
        bloodType: BloodType,
        unitsNeeded: Int,
        urgency: Urgency,
        city: String
    )
    suspend fun closeRequest(requestId: String)
}