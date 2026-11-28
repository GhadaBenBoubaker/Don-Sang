package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.FakeDataSource
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DonorRepositoryImpl @Inject constructor(
    private val dataSource: FakeDataSource
) : DonorRepository {

    override fun observeDonor(donorId: String): Flow<Donor?> =
        dataSource.donors.map { list -> list.firstOrNull { it.id == donorId } }

    override fun observeDonationHistory(donorId: String): Flow<List<DonationRecord>> =
        dataSource.history.map { list ->
            list.filter { it.donorId == donorId }.sortedByDescending { it.date }
        }
}