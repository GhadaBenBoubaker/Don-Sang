package com.example.blooddonation.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.DonationRecord

/** Table "donation_records" : l'historique des dons effectués. */
@Entity(tableName = "donation_records")
data class DonationRecordEntity(
    @PrimaryKey val id: String,
    val donorId: String,
    val hospitalName: String,
    val bloodType: BloodType,
    val date: Long
)

fun DonationRecordEntity.toDomain() = DonationRecord(
    id = id,
    donorId = donorId,
    hospitalName = hospitalName,
    bloodType = bloodType,
    date = date
)

fun DonationRecord.toEntity() = DonationRecordEntity(
    id = id,
    donorId = donorId,
    hospitalName = hospitalName,
    bloodType = bloodType,
    date = date
)