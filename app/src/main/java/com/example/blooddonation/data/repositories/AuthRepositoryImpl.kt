package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.Account
import com.example.blooddonation.data.data_sources.local.FakeDataSource
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val dataSource: FakeDataSource
) : AuthRepository {

    override fun observeCurrentUser(): Flow<AppUser?> =
        combine(dataSource.currentUserId, dataSource.accounts) { id, accounts ->
            accounts.firstOrNull { it.user.id == id }?.user
        }

    override suspend fun signIn(email: String, password: String): AppUser {
        delay(500)
        val account = dataSource.accounts.value.firstOrNull {
            it.user.email.equals(email.trim(), ignoreCase = true) && it.password == password
        } ?: throw IllegalArgumentException("Email ou mot de passe incorrect")
        dataSource.currentUserId.value = account.user.id
        return account.user
    }

    override suspend fun registerDonor(
        name: String,
        email: String,
        password: String,
        bloodType: BloodType,
        city: String,
        birthDate: Long,
        lastDonationDate: Long?
    ): AppUser {
        delay(500)
        checkEmailFree(email)
        val user = AppUser(UUID.randomUUID().toString(), name, email.trim(), UserRole.DONOR, city)
        dataSource.accounts.update { it + Account(user, password) }
        dataSource.donors.update {
            it + Donor(user.id, name, bloodType, city, lastDonationDate, birthDate)
        }
        dataSource.currentUserId.value = user.id
        return user
    }

    override suspend fun registerHospital(
        name: String,
        email: String,
        password: String,
        city: String
    ): AppUser {
        delay(500)
        checkEmailFree(email)
        val user = AppUser(UUID.randomUUID().toString(), name, email.trim(), UserRole.HOSPITAL, city)
        dataSource.accounts.update { it + Account(user, password) }
        dataSource.currentUserId.value = user.id
        return user
    }

    override suspend fun signOut() {
        dataSource.currentUserId.value = null
    }

    private fun checkEmailFree(email: String) {
        val taken = dataSource.accounts.value.any { it.user.email.equals(email.trim(), ignoreCase = true) }
        if (taken) throw IllegalStateException("Cet email est déjà utilisé")
    }
}