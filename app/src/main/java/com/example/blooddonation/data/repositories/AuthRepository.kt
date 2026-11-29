package com.example.blooddonation.data.repositories

import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodType
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeCurrentUser(): Flow<AppUser?>

    suspend fun signIn(email: String, password: String): AppUser

    suspend fun registerDonor(
        name: String,
        email: String,
        password: String,
        bloodType: BloodType,
        city: String,
        birthDate: Long,
        lastDonationDate: Long?
    ): AppUser

    suspend fun registerHospital(
        name: String,
        email: String,
        password: String,
        city: String
    ): AppUser

    suspend fun signOut()
    suspend fun updateProfile(userId: String, name: String, city: String)

    suspend fun changePassword(userId: String, oldPassword: String, newPassword: String)
}