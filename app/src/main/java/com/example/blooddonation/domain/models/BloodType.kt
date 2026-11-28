package com.example.blooddonation.domain.models

enum class BloodType(
    val label: String,
    private val hasA: Boolean,
    private val hasB: Boolean,
    private val rhPositive: Boolean
) {
    O_NEG("O-", false, false, false),
    O_POS("O+", false, false, true),
    A_NEG("A-", true, false, false),
    A_POS("A+", true, false, true),
    B_NEG("B-", false, true, false),
    B_POS("B+", false, true, true),
    AB_NEG("AB-", true, true, false),
    AB_POS("AB+", true, true, true);

    /** Un donneur peut donner à un receveur si le receveur possède
     *  tous les antigènes du donneur (A, B, Rhésus). */
    fun canDonateTo(receiver: BloodType): Boolean =
        (!hasA || receiver.hasA) &&
                (!hasB || receiver.hasB) &&
                (!rhPositive || receiver.rhPositive)
}