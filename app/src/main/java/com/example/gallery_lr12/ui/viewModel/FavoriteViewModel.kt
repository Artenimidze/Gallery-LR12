package com.example.gallery_lr12.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gallery_lr12.data.BreedEntity
import com.example.gallery_lr12.data.DogRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FavoriteViewModel(repository: DogRepository) : ViewModel() {
    val favorites: StateFlow<List<BreedEntity>> = repository.favoriteBreeds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        fun factory(repository: DogRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { FavoriteViewModel(repository) }
            }
    }
}