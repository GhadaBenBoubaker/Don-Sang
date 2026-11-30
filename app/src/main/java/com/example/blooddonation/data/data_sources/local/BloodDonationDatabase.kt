package com.example.blooddonation.data.data_sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.blooddonation.data.data_sources.local.dao.BloodRequestDao
import com.example.blooddonation.data.data_sources.local.dao.DonorDao
import com.example.blooddonation.data.data_sources.local.dao.PlaceDao
import com.example.blooddonation.data.data_sources.local.dao.UserDao
import com.example.blooddonation.data.data_sources.local.entities.BloodRequestEntity
import com.example.blooddonation.data.data_sources.local.entities.DonationRecordEntity
import com.example.blooddonation.data.data_sources.local.entities.DonorEntity
import com.example.blooddonation.data.data_sources.local.entities.DonorResponseEntity
import com.example.blooddonation.data.data_sources.local.entities.PlaceCacheEntity
import com.example.blooddonation.data.data_sources.local.entities.UserEntity

/**
 * La base de données locale.
 * version = 2 : on a ajouté la table "users" (la base est recréée automatiquement
 * grâce à fallbackToDestructiveMigration dans AppModule).
 */
@Database(
    entities = [
        BloodRequestEntity::class,
        DonorResponseEntity::class,
        DonorEntity::class,
        DonationRecordEntity::class,
        PlaceCacheEntity::class,
        UserEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BloodDonationDatabase : RoomDatabase() {
    abstract fun bloodRequestDao(): BloodRequestDao
    abstract fun donorDao(): DonorDao
    abstract fun placeDao(): PlaceDao
    abstract fun userDao(): UserDao
}