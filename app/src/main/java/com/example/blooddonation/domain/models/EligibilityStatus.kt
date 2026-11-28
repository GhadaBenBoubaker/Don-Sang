package com.example.blooddonation.domain.models

sealed class EligibilityStatus {
    data object Eligible : EligibilityStatus()
    data class NotEligible(val daysRemaining: Int) : EligibilityStatus()
}