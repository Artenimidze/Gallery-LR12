package com.example.gallery_lr12.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.gallery_lr12.data.BreedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BreedDao {
    @Query("SELECT * FROM breeds ORDER BY name ASC")
    fun getAllBreeds(): Flow<List<BreedEntity>>

    @Query("SELECT * FROM breeds WHERE id = :id")
    fun getBreedById(id: Int): Flow<BreedEntity?>

    @Query("SELECT * FROM breeds WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteBreeds(): Flow<List<BreedEntity>>

    @Query(
        """
        SELECT * FROM breeds
        WHERE name LIKE '%' || :query || '%'
           OR temperament LIKE '%' || :query || '%'
           OR origin LIKE '%' || :query || '%'
        ORDER BY name ASC
        """
    )
    fun searchBreeds(query: String): Flow<List<BreedEntity>>

    // ---------- Одноразовые (suspend) запросы ----------

    /** ID всех избранных пород — нужно для сохранения избранного при refresh. */
    @Query("SELECT id FROM breeds WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int>

    /** Количество записей — для проверки, пуста ли БД при первом запуске. */
    @Query("SELECT COUNT(*) FROM breeds")
    suspend fun count(): Int

    // ---------- Модификация ----------

    @Upsert
    suspend fun upsertAll(breeds: List<BreedEntity>)

    @Query("UPDATE breeds SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)
}