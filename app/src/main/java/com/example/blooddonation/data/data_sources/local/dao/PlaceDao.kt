package com.example.blooddonation.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.blooddonation.data.data_sources.local.entities.PlaceCacheEntity

@Dao
abstract class PlaceDao {

    /** Lecture ponctuelle (suspend) : on veut le résultat une fois, pas un flux. */
    @Query("SELECT * FROM place_cache WHERE searchText = :searchText")
    abstract suspend fun getBySearchText(searchText: String): List<PlaceCacheEntity>

    @Query("DELETE FROM place_cache WHERE searchText = :searchText")
    abstract suspend fun deleteBySearchText(searchText: String)

    @Insert
    abstract suspend fun insertAll(places: List<PlaceCacheEntity>)

    /** Remplace l'ancien résultat de cette recherche par le nouveau. */
    @Transaction
    open suspend fun replace(searchText: String, places: List<PlaceCacheEntity>) {
        deleteBySearchText(searchText)
        insertAll(places)
    }
}