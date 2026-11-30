package com.example.blooddonation.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.blooddonation.data.data_sources.local.entities.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    /** Renvoie null tant que le profil n'a pas été enregistré en local. */
    @Query("SELECT * FROM users WHERE id = :userId")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Upsert
    suspend fun upsertUser(user: UserEntity)
}