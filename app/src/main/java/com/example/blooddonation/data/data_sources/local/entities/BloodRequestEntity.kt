package com.example.blooddonation.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.Urgency

/**
 * Une ligne de la table "blood_requests" = une demande de sang copiée en local.
 * C'est le rôle d'une ENTITÉ Room : décrire une table SQLite.
 * (Comme un DTO décrit le JSON, l'entité décrit la base locale.)
 * Room sait stocker les enums tout seul (il enregistre leur nom : "OPEN", "A_POS"...).
 */
@Entity(tableName = "blood_requests")
data class BloodRequestEntity(
    @PrimaryKey val id: String,          // même id que le document Firestore
    val hospitalId: String,
    val hospitalName: String,
    val bloodType: BloodType,
    val unitsNeeded: Int,
    val unitsCollected: Int,
    val urgency: Urgency,
    val city: String,
    val status: RequestStatus,
    val createdAt: Long
)

/** Entité -> modèle du domaine (comme toCoin() dans Crypto). */
fun BloodRequestEntity.toDomain() = BloodRequest(
    id = id,
    hospitalId = hospitalId,
    hospitalName = hospitalName,
    bloodType = bloodType,
    unitsNeeded = unitsNeeded,
    unitsCollected = unitsCollected,
    urgency = urgency,
    city = city,
    status = status,
    createdAt = createdAt
)

/** Modèle du domaine -> entité (pour enregistrer ce qu'on reçoit de Firestore). */
fun BloodRequest.toEntity() = BloodRequestEntity(
    id = id,
    hospitalId = hospitalId,
    hospitalName = hospitalName,
    bloodType = bloodType,
    unitsNeeded = unitsNeeded,
    unitsCollected = unitsCollected,
    urgency = urgency,
    city = city,
    status = status,
    createdAt = createdAt
)