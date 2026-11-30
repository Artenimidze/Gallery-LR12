package com.example.gallery_lr12.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gallery_lr12.BreedEntity
import com.example.gallery_lr12.DogRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FavoriteViewModel(repository: DogRepository) : ViewModel() {
    val favorites: StateFlow<List<BreedEntity>> = repository.favoriteBreeds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}