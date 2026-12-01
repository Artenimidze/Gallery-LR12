package com.example.gallery_lr12.data.dao

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class BreedDto(
    @field:Json(name = "id") val id: Int,
    @field:Json(name = "name") val name: String,
    @field:Json(name = "temperament") val temperament: String?,
    @field:Json(name = "origin") val origin: String?,
    @field:Json(name = "life_span") val lifeSpan: String?,
    @field:Json(name = "description") val description: String?,
    @field:Json(name = "image") val image: ImageDto?
)

data class ImageDto(
    @field:Json(name = "url") val url: String
)

data class DogImageResponse(
    @field:Json(name = "url") val url: String
)

interface DogApi {
    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>

    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 20
    ): List<DogImageResponse>
}