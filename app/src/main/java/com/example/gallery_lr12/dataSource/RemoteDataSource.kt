package com.example.gallery_lr12.dataSource

import com.example.gallery_lr12.BreedDto
import com.example.gallery_lr12.DogApi

class RemoteDataSource(private val api: DogApi) {
    suspend fun fetchBreeds(): List<BreedDto> = api.getBreeds()
    suspend fun fetchBreedImages(breedId: Int): List<String> =
        api.getBreedImages(breedId).map { it.url }
}