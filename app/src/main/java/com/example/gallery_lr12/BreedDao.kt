package com.example.gallery_lr12

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedDao {
    @Query("SELECT * FROM breeds")
    fun getAllBreeds(): Flow<List<BreedEntity>>

    @Query("SELECT * FROM breeds WHERE id = :id")
    fun getBreedById(id: Int): Flow<BreedEntity?>

    @Query("SELECT * FROM breeds WHERE isFavorite = 1")
    fun getFavoriteBreeds(): Flow<List<BreedEntity>>

    @Query("SELECT * FROM breeds WHERE name LIKE '%' || :query || '%' OR temperament LIKE '%' || :query || '%'")
    fun searchBreeds(query: String): Flow<List<BreedEntity>>

    @Upsert
    suspend fun upsertAll(breeds: List<BreedEntity>)

    @Query("UPDATE breeds SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)
}