package com.example.gallery_lr12.data

import com.example.gallery_lr12.data.dao.BreedDto
import com.example.gallery_lr12.data.datasource.LocalDataSource
import com.example.gallery_lr12.data.datasource.RemoteDataSource
import kotlinx.coroutines.flow.Flow

class DogRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    val allBreeds: Flow<List<BreedEntity>> = local.getAllBreeds()
    val favoriteBreeds: Flow<List<BreedEntity>> = local.getFavoriteBreeds()

    fun searchBreeds(query: String): Flow<List<BreedEntity>> =
        if (query.isBlank()) local.getAllBreeds() else local.searchBreeds(query)

    fun getBreedById(id: Int): Flow<BreedEntity?> = local.getBreedById(id)

    /** Гарантирует, что данные есть в БД: при первом запуске подгружает из сети. */
    suspend fun ensureInitialized() {
        if (local.isEmpty()) syncFromRemote()
    }

    /** Принудительное обновление (pull-to-refresh) с сохранением избранного. */
    suspend fun refresh() = syncFromRemote()

    private suspend fun syncFromRemote() {
        val favoriteIds = local.getFavoriteIds().toSet()
        val entities = remote.fetchBreeds().map { it.toEntity(isFavorite = it.id in favoriteIds) }
        local.upsertAll(entities)
    }

    suspend fun getBreedImages(breedId: Int): List<String> = remote.fetchBreedImages(breedId)

    suspend fun toggleFavorite(breedId: Int, isFavorite: Boolean) =
        local.setFavorite(breedId, isFavorite)
}

private fun BreedDto.toEntity(isFavorite: Boolean) = BreedEntity(
    id = id,
    name = name,
    temperament = temperament ?: "Не указан",
    origin = origin,
    lifeSpan = lifeSpan ?: "Не указано",
    description = description,
    imageUrl = image?.url.orEmpty(),
    isFavorite = isFavorite
)