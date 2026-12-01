package com.example.gallery_lr12.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ListRoute: NavKey
@Serializable
data class DetailRoute(val breedId: Int): NavKey
@Serializable
data object FavoriteRoute: NavKey