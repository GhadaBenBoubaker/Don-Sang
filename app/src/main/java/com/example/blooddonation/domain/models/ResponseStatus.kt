package com.example.blooddonation.domain.models

enum class ResponseStatus(val label: String) {
    PENDING("En attente"),
    ACCEPTED("Confirmée"),
    COMPLETED("Don effectué"),
    REJECTED("Refusée")
}