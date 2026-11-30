package com.example.blooddonation.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.ResponseStatus

/** Table "donor_responses" : les réponses des donneurs aux demandes. */
@Entity(tableName = "donor_responses")
data class DonorResponseEntity(
    @PrimaryKey val id: String,
    val requestId: String,
    val donorId: String,
    val donorName: String,
    val bloodType: BloodType,
    val respondedAt: Long,
    val status: ResponseStatus
)

fun DonorResponseEntity.toDomain() = DonorResponse(
    id = id,
    requestId = requestId,
    donorId = donorId,
    donorName = donorName,
    bloodType = bloodType,
    respondedAt = respondedAt,
    status = status
)

fun DonorResponse.toEntity() = DonorResponseEntity(
    id = id,
    requestId = requestId,
    donorId = donorId,
    donorName = donorName,
    bloodType = bloodType,
    respondedAt = respondedAt,
    status = status
)