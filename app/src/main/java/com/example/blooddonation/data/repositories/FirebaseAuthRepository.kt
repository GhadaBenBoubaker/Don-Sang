package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.remote.Col
import com.example.blooddonation.data.data_sources.remote.observe
import com.example.blooddonation.data.data_sources.remote.toAppUser
import com.example.blooddonation.data.data_sources.remote.withFirebaseErrors
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.UserRole
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Authentification avec Firebase Auth + profil stocké dans Firestore (collection "users"). */
@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : AuthRepository {

    /** Suit la connexion Firebase, puis le profil de l'utilisateur connecté. */
    override fun observeCurrentUser(): Flow<AppUser?> =
        callbackFlow<String?> {
            val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }.flatMapLatest { uid ->
            if (uid == null) flowOf(null)
            else db.collection(Col.USERS).document(uid).observe().map { it.toAppUser() }
        }

    override suspend fun signIn(email: String, password: String): AppUser = withFirebaseErrors {
        val uid = auth.signInWithEmailAndPassword(email.trim(), password).await().user?.uid
            ?: throw IllegalStateException("Connexion impossible")
        db.collection(Col.USERS).document(uid).get().await().toAppUser()
            ?: throw IllegalStateException("Profil introuvable")
    }

    override suspend fun registerDonor(
        name: String,
        email: String,
        password: String,
        bloodType: BloodType,
        city: String,
        birthDate: Long,
        lastDonationDate: Long?
    ): AppUser = withFirebaseErrors {
        val uid = auth.createUserWithEmailAndPassword(email.trim(), password).await().user?.uid
            ?: throw IllegalStateException("Inscription impossible")
        val user = AppUser(uid, name.trim(), email.trim(), UserRole.DONOR, city.trim())
        saveProfile(
            user,
            mapOf(
                "bloodType" to bloodType.name,
                "birthDate" to birthDate,
                "lastDonationDate" to lastDonationDate
            )
        )
        user
    }

    override suspend fun registerHospital(
        name: String,
        email: String,
        password: String,
        city: String
    ): AppUser = withFirebaseErrors {
        val uid = auth.createUserWithEmailAndPassword(email.trim(), password).await().user?.uid
            ?: throw IllegalStateException("Inscription impossible")
        val user = AppUser(uid, name.trim(), email.trim(), UserRole.HOSPITAL, city.trim())
        saveProfile(user, emptyMap())
        user
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun updateProfile(userId: String, name: String, city: String) {
        withFirebaseErrors {
            db.collection(Col.USERS).document(userId).update(mapOf("name" to name, "city" to city)).await()

            // Le nom change aussi dans les réponses (donneur) et dans les demandes (hôpital)
            val batch = db.batch()
            db.collection(Col.RESPONSES).whereEqualTo("donorId", userId).get().await()
                .documents.forEach { batch.update(it.reference, "donorName", name) }
            db.collection(Col.REQUESTS).whereEqualTo("hospitalId", userId).get().await()
                .documents.forEach { batch.update(it.reference, "hospitalName", name) }
            batch.commit().await()
        }
    }

    override suspend fun changePassword(userId: String, oldPassword: String, newPassword: String) {
        withFirebaseErrors {
            val user = auth.currentUser ?: throw IllegalStateException("Utilisateur non connecté")
            // Firebase demande de prouver l'ancien mot de passe avant d'en changer
            try {
                user.reauthenticate(EmailAuthProvider.getCredential(user.email.orEmpty(), oldPassword)).await()
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                throw IllegalArgumentException("Ancien mot de passe incorrect")
            }
            user.updatePassword(newPassword).await()
        }
    }

    /** Enregistre le profil dans Firestore ; si ça échoue, on supprime le compte pour rester cohérent. */
    private suspend fun saveProfile(user: AppUser, extra: Map<String, Any?>) {
        val data = mapOf(
            "name" to user.name,
            "email" to user.email,
            "role" to user.role.name,
            "city" to user.city
        ) + extra
        try {
            db.collection(Col.USERS).document(user.id).set(data).await()
        } catch (e: Exception) {
            runCatching { auth.currentUser?.delete()?.await() }
            throw e
        }
    }
}