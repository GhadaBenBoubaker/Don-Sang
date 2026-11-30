package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.remote.Col
import com.example.blooddonation.data.data_sources.remote.observe
import com.example.blooddonation.data.data_sources.remote.toDonationRecord
import com.example.blooddonation.data.data_sources.remote.toDonor
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FirebaseDonorRepository @Inject constructor(
    private val db: FirebaseFirestore
) : DonorRepository {

    override fun observeDonor(donorId: String): Flow<Donor?> =
        db.collection(Col.USERS).document(donorId).observe().map { it.toDonor() }

    override fun observeDonationHistory(donorId: String): Flow<List<DonationRecord>> =
        db.collection(Col.DONATIONS).whereEqualTo("donorId", donorId).observe().map { snapshot ->
            snapshot.documents.mapNotNull { it.toDonationRecord() }.sortedByDescending { it.date }
        }
}