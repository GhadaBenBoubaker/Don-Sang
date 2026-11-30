package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.dao.DonorDao
import com.example.blooddonation.data.data_sources.local.entities.toDomain
import com.example.blooddonation.data.data_sources.local.entities.toEntity
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Profil du donneur et historique : Room est lu par l'écran, Firestore met Room à jour. */
class DonorRepositoryImpl @Inject constructor(
    private val remote: FirebaseDonorRepository,
    private val dao: DonorDao
) : DonorRepository {

    override fun observeDonor(donorId: String): Flow<Donor?> = offlineFirst(
        local = dao.observeDonor(donorId).map { it?.toDomain() },
        remote = remote.observeDonor(donorId),
        // Firestore peut envoyer null (profil absent) : dans ce cas on n'écrit rien
        saveRemote = { donor -> if (donor != null) dao.upsertDonor(donor.toEntity()) }
    )

    override fun observeDonationHistory(donorId: String): Flow<List<DonationRecord>> = offlineFirst(
        local = dao.observeHistory(donorId).map { list -> list.map { it.toDomain() } },
        remote = remote.observeDonationHistory(donorId),
        saveRemote = { records -> dao.upsertHistory(records.map { it.toEntity() }) }
    )
}