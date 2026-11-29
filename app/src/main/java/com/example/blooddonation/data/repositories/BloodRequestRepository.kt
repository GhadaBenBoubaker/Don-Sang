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
    fun observeDonorResponses(donorId: String): Flow<List<DonorResponse>>
    suspend fun respondToRequest(requestId: String, donor: Donor)

    // --- Côté hôpital ---
    fun observeHospitalResponses(hospitalId: String): Flow<List<DonorResponse>>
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
    suspend fun reviewResponse(responseId: String, accept: Boolean)   // accepter ou refuser un donneur
    suspend fun completeDonation(responseId: String)                  // le don a eu lieu
    suspend fun closeRequest(requestId: String)
}