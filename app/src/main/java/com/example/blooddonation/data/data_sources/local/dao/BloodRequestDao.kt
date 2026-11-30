package com.example.blooddonation.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.blooddonation.data.data_sources.local.entities.BloodRequestEntity
import com.example.blooddonation.data.data_sources.local.entities.DonorResponseEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO = Data Access Object : la liste des opérations possibles sur les tables.
 * Room génère le code SQL à partir des annotations (équivalent de CoinPaprikaApi pour la base).
 * - fonction qui renvoie un Flow : Room ré-émet la liste automatiquement à chaque changement de la table.
 * - fonction suspend : opération ponctuelle, exécutée hors du thread principal par Room.
 */
@Dao
abstract class BloodRequestDao {

    // ---------- Lecture (Flow) ----------

    @Query("SELECT * FROM blood_requests WHERE status = 'OPEN' ORDER BY createdAt DESC")
    abstract fun observeOpenRequests(): Flow<List<BloodRequestEntity>>

    @Query("SELECT * FROM blood_requests WHERE hospitalId = :hospitalId ORDER BY createdAt DESC")
    abstract fun observeHospitalRequests(hospitalId: String): Flow<List<BloodRequestEntity>>

    @Query("SELECT * FROM donor_responses WHERE donorId = :donorId")
    abstract fun observeDonorResponses(donorId: String): Flow<List<DonorResponseEntity>>

    @Query("SELECT * FROM donor_responses WHERE requestId = :requestId ORDER BY respondedAt DESC")
    abstract fun observeResponses(requestId: String): Flow<List<DonorResponseEntity>>

    /** Réponses reçues sur les demandes de CET hôpital (sous-requête SQL). */
    @Query(
        "SELECT * FROM donor_responses WHERE requestId IN " +
                "(SELECT id FROM blood_requests WHERE hospitalId = :hospitalId)"
    )
    abstract fun observeHospitalResponses(hospitalId: String): Flow<List<DonorResponseEntity>>

    // ---------- Écriture ----------

    /** @Upsert = insère la ligne, ou la met à jour si l'id existe déjà. */
    @Upsert
    abstract suspend fun upsertRequests(requests: List<BloodRequestEntity>)

    @Upsert
    abstract suspend fun upsertResponses(responses: List<DonorResponseEntity>)

    @Query("DELETE FROM blood_requests WHERE status = 'OPEN'")
    abstract suspend fun deleteOpenRequests()

    /**
     * Remplace toutes les demandes ouvertes par la liste reçue de Firestore.
     * Pourquoi supprimer d'abord ? Une demande clôturée disparaît de la liste "ouvertes" de Firestore
     * sans qu'on reçoive d'événement pour elle : sans suppression, elle resterait "ouverte" en local.
     * @Transaction : suppression + insertion se font ensemble (toutes les deux ou aucune),
     * donc l'écran ne voit jamais une liste vide au milieu.
     */
    @Transaction
    open suspend fun replaceOpenRequests(requests: List<BloodRequestEntity>) {
        deleteOpenRequests()
        upsertRequests(requests)
    }
}