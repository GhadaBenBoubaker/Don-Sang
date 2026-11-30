package com.example.blooddonation.data.data_sources.remote

import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.domain.models.Urgency
import com.example.blooddonation.domain.models.UserRole
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Noms des collections Firestore (comme des "tables"). */
object Col {
    const val USERS = "users"          // donneurs et hôpitaux (1 document par compte)
    const val REQUESTS = "requests"    // demandes de sang
    const val RESPONSES = "responses"  // réponses des donneurs
    const val DONATIONS = "donations"  // historique des dons effectués
}

// ---------- Lecture en temps réel ----------
// Firestore prévient l'app à chaque changement : on le transforme en Flow, comme le cours.
// En cas d'erreur (ex : déconnexion), on ferme le Flow sans planter l'app.

fun Query.observe(): Flow<QuerySnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            close()
            return@addSnapshotListener
        }
        if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

fun DocumentReference.observe(): Flow<DocumentSnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            close()
            return@addSnapshotListener
        }
        if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

// ---------- Conversion document Firestore -> modèle du domaine ----------

private inline fun <reified E : Enum<E>> String?.toEnumOrNull(): E? =
    enumValues<E>().firstOrNull { it.name == this }

fun DocumentSnapshot.toAppUser(): AppUser? {
    if (!exists()) return null
    return AppUser(
        id = id,
        name = getString("name") ?: return null,
        email = getString("email") ?: "",
        role = getString("role").toEnumOrNull<UserRole>() ?: return null,
        city = getString("city") ?: ""
    )
}

/** Un document "users" est un donneur seulement s'il a un groupe sanguin. */
fun DocumentSnapshot.toDonor(): Donor? {
    if (!exists()) return null
    return Donor(
        id = id,
        name = getString("name") ?: return null,
        bloodType = getString("bloodType").toEnumOrNull<BloodType>() ?: return null,
        city = getString("city") ?: "",
        lastDonationDate = getLong("lastDonationDate"),
        birthDate = getLong("birthDate") ?: 0L
    )
}

fun DocumentSnapshot.toBloodRequest(): BloodRequest? {
    if (!exists()) return null
    return BloodRequest(
        id = id,
        hospitalId = getString("hospitalId") ?: return null,
        hospitalName = getString("hospitalName") ?: "",
        bloodType = getString("bloodType").toEnumOrNull<BloodType>() ?: return null,
        unitsNeeded = getLong("unitsNeeded")?.toInt() ?: return null,
        unitsCollected = getLong("unitsCollected")?.toInt() ?: 0,
        urgency = getString("urgency").toEnumOrNull<Urgency>() ?: Urgency.NORMAL,
        city = getString("city") ?: "",
        status = getString("status").toEnumOrNull<RequestStatus>() ?: RequestStatus.OPEN,
        createdAt = getLong("createdAt") ?: 0L
    )
}

fun DocumentSnapshot.toDonorResponse(): DonorResponse? {
    if (!exists()) return null
    return DonorResponse(
        id = id,
        requestId = getString("requestId") ?: return null,
        donorId = getString("donorId") ?: return null,
        donorName = getString("donorName") ?: "",
        bloodType = getString("bloodType").toEnumOrNull<BloodType>() ?: return null,
        respondedAt = getLong("respondedAt") ?: 0L,
        status = getString("status").toEnumOrNull<ResponseStatus>() ?: ResponseStatus.PENDING
    )
}

fun DocumentSnapshot.toDonationRecord(): DonationRecord? {
    if (!exists()) return null
    return DonationRecord(
        id = id,
        donorId = getString("donorId") ?: return null,
        hospitalName = getString("hospitalName") ?: "",
        bloodType = getString("bloodType").toEnumOrNull<BloodType>() ?: return null,
        date = getLong("date") ?: 0L
    )
}

// ---------- Messages d'erreur en français ----------
// Les use cases affichent e.localizedMessage : on traduit donc les erreurs Firebase ici.

suspend fun <T> withFirebaseErrors(block: suspend () -> T): T =
    try {
        block()
    } catch (e: FirebaseAuthWeakPasswordException) {
        throw IllegalArgumentException("Mot de passe trop faible (6 caractères minimum)")
    } catch (e: FirebaseAuthUserCollisionException) {
        throw IllegalStateException("Cet email est déjà utilisé")
    } catch (e: FirebaseAuthInvalidUserException) {
        throw IllegalArgumentException("Email ou mot de passe incorrect")
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        throw IllegalArgumentException("Email ou mot de passe incorrect")
    } catch (e: FirebaseNetworkException) {
        throw IllegalStateException("Pas de connexion internet")
    } catch (e: FirebaseFirestoreException) {
        val message = when (e.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Accès refusé : vérifie les règles Firestore"
            FirebaseFirestoreException.Code.UNAVAILABLE -> "Pas de connexion internet"
            else -> "Erreur serveur (${e.code})"
        }
        throw IllegalStateException(message)
    }