package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.BloodDonationDatabase
import com.example.blooddonation.data.data_sources.local.dao.UserDao
import com.example.blooddonation.data.data_sources.local.entities.toDomain
import com.example.blooddonation.data.data_sources.local.entities.toEntity
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodType
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Authentification : Firebase Auth + copie du profil dans Room.
 * - Firebase Auth garde la session sur le téléphone, même sans réseau : on connaît donc
 *   l'id de l'utilisateur au démarrage.
 * - Son profil (nom, rôle...) est lu depuis Room, donc disponible hors ligne.
 * - Connexion, inscription, changement de mot de passe : ils passent par Firebase (réseau obligatoire).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val remote: FirebaseAuthRepository,
    private val userDao: UserDao,
    private val database: BloodDonationDatabase
) : AuthRepository {

    /** L'id de l'utilisateur connecté (null = personne). Fonctionne sans réseau. */
    private fun observeUserId(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override fun observeCurrentUser(): Flow<AppUser?> =
        observeUserId().flatMapLatest { uid ->
            if (uid == null) {
                flowOf<AppUser?>(null)
            } else {
                offlineFirst(
                    // filterNotNull : tant que le profil n'est pas en base, on n'émet rien
                    // (sinon on croirait à tort que l'utilisateur est déconnecté)
                    local = userDao.observeUser(uid).filterNotNull().map { it.toDomain() },
                    remote = remote.observeCurrentUser(),
                    saveRemote = { user -> if (user != null) userDao.upsertUser(user.toEntity()) }
                )
            }
        }

    override suspend fun signIn(email: String, password: String): AppUser =
        remote.signIn(email, password)

    override suspend fun registerDonor(
        name: String,
        email: String,
        password: String,
        bloodType: BloodType,
        city: String,
        birthDate: Long,
        lastDonationDate: Long?
    ): AppUser = remote.registerDonor(name, email, password, bloodType, city, birthDate, lastDonationDate)

    override suspend fun registerHospital(
        name: String,
        email: String,
        password: String,
        city: String
    ): AppUser = remote.registerHospital(name, email, password, city)

    override suspend fun signOut() {
        remote.signOut()
        // Données de santé : on vide la copie locale pour que le prochain utilisateur du téléphone ne la voie pas
        withContext(Dispatchers.IO) { database.clearAllTables() }
    }

    override suspend fun updateProfile(userId: String, name: String, city: String) =
        remote.updateProfile(userId, name, city)

    override suspend fun changePassword(userId: String, oldPassword: String, newPassword: String) =
        remote.changePassword(userId, oldPassword, newPassword)
}