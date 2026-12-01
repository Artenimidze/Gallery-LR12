package com.example.gallery_lr12.data.datasource

import com.example.gallery_lr12.data.dao.BreedDao
import com.example.gallery_lr12.data.BreedEntity
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val dao: BreedDao) {
    fun getAllBreeds(): Flow<List<BreedEntity>> = dao.getAllBreeds()
    fun getBreedById(id: Int): Flow<BreedEntity?> = dao.getBreedById(id)
    fun getFavoriteBreeds(): Flow<List<BreedEntity>> = dao.getFavoriteBreeds()
    fun searchBreeds(query: String): Flow<List<BreedEntity>> = dao.searchBreeds(query)
    suspend fun getFavoriteIds(): List<Int> = dao.getFavoriteIds() // suspend
    suspend fun upsertAll(breeds: List<BreedEntity>) = dao.upsertAll(breeds)
    suspend fun setFavorite(id: Int, isFavorite: Boolean) = dao.setFavorite(id, isFavorite)
    suspend fun isEmpty(): Boolean = dao.count() == 0
}