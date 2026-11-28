package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Constants
import com.example.blooddonation.domain.models.EligibilityStatus
import javax.inject.Inject

class CheckEligibilityUseCase @Inject constructor() {

    operator fun invoke(
        lastDonationDate: Long?,
        now: Long = System.currentTimeMillis()
    ): EligibilityStatus {
        if (lastDonationDate == null) return EligibilityStatus.Eligible
        val daysSince = ((now - lastDonationDate) / DAY_MS).toInt()
        val remaining = Constants.MIN_DAYS_BETWEEN_DONATIONS - daysSince
        return if (remaining <= 0) EligibilityStatus.Eligible
        else EligibilityStatus.NotEligible(remaining)
    }

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}