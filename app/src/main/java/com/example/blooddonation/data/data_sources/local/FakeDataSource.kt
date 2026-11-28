package com.example.blooddonation.data.data_sources.local

import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.Urgency
import com.example.blooddonation.domain.models.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class Account(val user: AppUser, val password: String)

private const val DAY = 24L * 60 * 60 * 1000

@Singleton
class FakeDataSource @Inject constructor() {

    private val now = System.currentTimeMillis()

    val accounts = MutableStateFlow(
        listOf(
            Account(AppUser("d1", "Amine Ben Salah", "amine@test.com", UserRole.DONOR, "Tunis"), "1234"),
            Account(AppUser("d2", "Sarra Trabelsi", "sarra@test.com", UserRole.DONOR, "Sousse"), "1234"),
            Account(AppUser("h1", "Hôpital Charles Nicolle", "hopital@test.com", UserRole.HOSPITAL, "Tunis"), "1234")
        )
    )

    val currentUserId = MutableStateFlow<String?>(null)

    val donors = MutableStateFlow(
        listOf(
            Donor("d1", "Amine Ben Salah", BloodType.A_POS, "Tunis", now - 90 * DAY, now - 28 * 365 * DAY),
            Donor("d2", "Sarra Trabelsi", BloodType.O_NEG, "Sousse", now - 10 * DAY, now - 24 * 365 * DAY)
        )
    )

    val requests = MutableStateFlow(
        listOf(
            BloodRequest("r1", "h1", "Hôpital Charles Nicolle", BloodType.A_POS, 4, 1, Urgency.CRITICAL, "Tunis", createdAt = now - 2 * 60 * 60 * 1000),
            BloodRequest("r2", "h1", "Hôpital Charles Nicolle", BloodType.O_NEG, 2, 0, Urgency.URGENT, "Tunis", createdAt = now - DAY),
            BloodRequest("r3", "h2", "Hôpital Sahloul", BloodType.B_POS, 3, 0, Urgency.NORMAL, "Sousse", createdAt = now - 2 * DAY)
        )
    )

    val responses = MutableStateFlow(
        listOf(
            DonorResponse("resp1", "r1", "d2", "Sarra Trabelsi", BloodType.O_NEG, now - 60 * 60 * 1000)
        )
    )

    val history = MutableStateFlow(
        listOf(
            DonationRecord("hist1", "d1", "Hôpital Charles Nicolle", BloodType.A_POS, now - 90 * DAY),
            DonationRecord("hist2", "d1", "Centre de transfusion de Tunis", BloodType.A_POS, now - 210 * DAY),
            DonationRecord("hist3", "d2", "Hôpital Sahloul", BloodType.O_NEG, now - 10 * DAY)
        )
    )
}