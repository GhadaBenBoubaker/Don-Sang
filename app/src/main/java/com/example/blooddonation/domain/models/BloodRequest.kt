package com.example.blooddonation.domain.models

data class BloodRequest(
    val id: String,
    val hospitalId: String,
    val hospitalName: String,
    val bloodType: BloodType,
    val unitsNeeded: Int,
    val unitsCollected: Int = 0,
    val urgency: Urgency,
    val city: String,
    val status: RequestStatus = RequestStatus.OPEN,
    val createdAt: Long
) {
    val isFulfilled: Boolean get() = unitsCollected >= unitsNeeded
}