package com.example.gallery_lr12.data.datasource

import com.example.gallery_lr12.data.dao.BreedDto
import com.example.gallery_lr12.data.dao.DogApi

class RemoteDataSource(private val api: DogApi) {
    suspend fun fetchBreeds(): List<BreedDto> = api.getBreeds()
    suspend fun fetchBreedImages(breedId: Int): List<String> =
        api.getBreedImages(breedId).map { it.url }
}