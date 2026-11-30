package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.remote.Col
import com.example.blooddonation.data.data_sources.remote.observe
import com.example.blooddonation.data.data_sources.remote.toBloodRequest
import com.example.blooddonation.data.data_sources.remote.toDonorResponse
import com.example.blooddonation.data.data_sources.remote.withFirebaseErrors
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.domain.models.Urgency
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Demandes, réponses et dons, stockés dans Firestore. */
class FirebaseBloodRequestRepository @Inject constructor(
    private val db: FirebaseFirestore
) : BloodRequestRepository {

    // --- Côté donneur ---

    override fun observeOpenRequests(): Flow<List<BloodRequest>> =
        db.collection(Col.REQUESTS).whereEqualTo("status", RequestStatus.OPEN.name).observe().map { snapshot ->
            snapshot.documents.mapNotNull { it.toBloodRequest() }.sortedByDescending { it.createdAt }
        }

    override fun observeDonorResponses(donorId: String): Flow<List<DonorResponse>> =
        db.collection(Col.RESPONSES).whereEqualTo("donorId", donorId).observe().map { snapshot ->
            snapshot.documents.mapNotNull { it.toDonorResponse() }
        }

    override suspend fun respondToRequest(requestId: String, donor: Donor) {
        withFirebaseErrors {
            val request = db.collection(Col.REQUESTS).document(requestId).get().await().toBloodRequest()
                ?: throw IllegalStateException("Demande introuvable")
            if (request.status == RequestStatus.CLOSED) throw IllegalStateException("La demande est clôturée")

            // Identifiant fixe "demande_donneur" : impossible de répondre deux fois
            val ref = db.collection(Col.RESPONSES).document("${requestId}_${donor.id}")
            if (!ref.get().await().exists()) {
                ref.set(
                    mapOf(
                        "requestId" to requestId,
                        "hospitalId" to request.hospitalId,   // permet à l'hôpital de retrouver toutes ses réponses
                        "donorId" to donor.id,
                        "donorName" to donor.name,
                        "bloodType" to donor.bloodType.name,
                        "respondedAt" to System.currentTimeMillis(),
                        "status" to ResponseStatus.PENDING.name   // l'hôpital doit confirmer
                    )
                ).await()
            }
        }
    }

    // --- Côté hôpital ---

    override fun observeHospitalRequests(hospitalId: String): Flow<List<BloodRequest>> =
        db.collection(Col.REQUESTS).whereEqualTo("hospitalId", hospitalId).observe().map { snapshot ->
            snapshot.documents.mapNotNull { it.toBloodRequest() }.sortedByDescending { it.createdAt }
        }

    override fun observeResponses(requestId: String): Flow<List<DonorResponse>> =
        db.collection(Col.RESPONSES).whereEqualTo("requestId", requestId).observe().map { snapshot ->
            snapshot.documents.mapNotNull { it.toDonorResponse() }.sortedByDescending { it.respondedAt }
        }

    override fun observeHospitalResponses(hospitalId: String): Flow<List<DonorResponse>> =
        db.collection(Col.RESPONSES).whereEqualTo("hospitalId", hospitalId).observe().map { snapshot ->
            snapshot.documents.mapNotNull { it.toDonorResponse() }
        }

    override suspend fun publishRequest(
        hospitalId: String,
        hospitalName: String,
        bloodType: BloodType,
        unitsNeeded: Int,
        urgency: Urgency,
        city: String
    ) {
        withFirebaseErrors {
            db.collection(Col.REQUESTS).add(
                mapOf(
                    "hospitalId" to hospitalId,
                    "hospitalName" to hospitalName,
                    "bloodType" to bloodType.name,
                    "unitsNeeded" to unitsNeeded,
                    "unitsCollected" to 0,
                    "urgency" to urgency.name,
                    "city" to city,
                    "status" to RequestStatus.OPEN.name,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    /** L'hôpital accepte ou refuse la réponse d'un donneur. */
    override suspend fun reviewResponse(responseId: String, accept: Boolean) {
        withFirebaseErrors {
            val responseRef = db.collection(Col.RESPONSES).document(responseId)
            val response = responseRef.get().await().toDonorResponse()
                ?: throw IllegalStateException("Réponse introuvable")
            if (response.status != ResponseStatus.PENDING) {
                throw IllegalStateException("Cette réponse a déjà été traitée")
            }
            val requestRef = db.collection(Col.REQUESTS).document(response.requestId)
            val request = requestRef.get().await().toBloodRequest()
                ?: throw IllegalStateException("Demande introuvable")
            if (request.status == RequestStatus.CLOSED) throw IllegalStateException("La demande est clôturée")
            if (accept && request.unitsCollected >= request.unitsNeeded) {
                throw IllegalStateException("Objectif déjà atteint : tu ne peux plus accepter de donneur")
            }

            // Un "batch" = plusieurs écritures appliquées ensemble (toutes ou aucune)
            val batch = db.batch()
            val newStatus = if (accept) ResponseStatus.ACCEPTED else ResponseStatus.REJECTED
            batch.update(responseRef, "status", newStatus.name)
            if (accept) batch.update(requestRef, "unitsCollected", FieldValue.increment(1))
            batch.commit().await()
        }
    }

    /** L'hôpital confirme le don : historique du donneur + son dernier don est mis à jour. */
    override suspend fun completeDonation(responseId: String) {
        withFirebaseErrors {
            val responseRef = db.collection(Col.RESPONSES).document(responseId)
            val response = responseRef.get().await().toDonorResponse()
                ?: throw IllegalStateException("Réponse introuvable")
            if (response.status != ResponseStatus.ACCEPTED) {
                throw IllegalStateException("Le donneur doit d'abord être accepté")
            }
            val request = db.collection(Col.REQUESTS).document(response.requestId).get().await().toBloodRequest()
                ?: throw IllegalStateException("Demande introuvable")
            val now = System.currentTimeMillis()

            val batch = db.batch()
            // 1) la réponse passe à "Don effectué"
            batch.update(responseRef, "status", ResponseStatus.COMPLETED.name)
            // 2) le don est ajouté à l'historique du donneur
            batch.set(
                db.collection(Col.DONATIONS).document(),
                mapOf(
                    "donorId" to response.donorId,
                    "hospitalName" to request.hospitalName,
                    "bloodType" to response.bloodType.name,
                    "date" to now
                )
            )
            // 3) son dernier don est mis à jour : non éligible pendant 56 jours
            batch.update(db.collection(Col.USERS).document(response.donorId), "lastDonationDate", now)
            batch.commit().await()
        }
    }

    override suspend fun closeRequest(requestId: String) {
        withFirebaseErrors {
            db.collection(Col.REQUESTS).document(requestId)
                .update("status", RequestStatus.CLOSED.name).await()
        }
    }
}