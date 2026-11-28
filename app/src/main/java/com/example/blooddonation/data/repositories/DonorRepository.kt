package com.example.blooddonation.data.repositories

import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import kotlinx.coroutines.flow.Flow

interface DonorRepository {
    fun observeDonor(donorId: String): Flow<Donor?>

    fun observeDonationHistory(donorId: String): Flow<List<DonationRecord>>
}