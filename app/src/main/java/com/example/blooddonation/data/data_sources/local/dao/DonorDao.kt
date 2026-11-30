package com.example.blooddonation.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.blooddonation.data.data_sources.local.entities.DonationRecordEntity
import com.example.blooddonation.data.data_sources.local.entities.DonorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DonorDao {

    /** Renvoie null si le donneur n'est pas encore en base. */
    @Query("SELECT * FROM donors WHERE id = :donorId")
    fun observeDonor(donorId: String): Flow<DonorEntity?>

    @Query("SELECT * FROM donation_records WHERE donorId = :donorId ORDER BY date DESC")
    fun observeHistory(donorId: String): Flow<List<DonationRecordEntity>>

    @Upsert
    suspend fun upsertDonor(donor: DonorEntity)

    @Upsert
    suspend fun upsertHistory(records: List<DonationRecordEntity>)
}