package com.example.blooddonation.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Donor

/** Table "donors" : le profil du donneur (groupe sanguin, dernier don...). */
@Entity(tableName = "donors")
data class DonorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bloodType: BloodType,
    val city: String,
    val lastDonationDate: Long?,   // null = jamais donné
    val birthDate: Long
)

fun DonorEntity.toDomain() = Donor(
    id = id,
    name = name,
    bloodType = bloodType,
    city = city,
    lastDonationDate = lastDonationDate,
    birthDate = birthDate
)

fun Donor.toEntity() = DonorEntity(
    id = id,
    name = name,
    bloodType = bloodType,
    city = city,
    lastDonationDate = lastDonationDate,
    birthDate = birthDate
)