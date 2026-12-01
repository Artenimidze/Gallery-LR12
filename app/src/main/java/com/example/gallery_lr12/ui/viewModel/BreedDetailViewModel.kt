package com.example.gallery_lr12.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gallery_lr12.data.BreedEntity
import com.example.gallery_lr12.data.DogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BreedDetailUiState(
    val breed: BreedEntity? = null,
    val images: List<String> = emptyList(),
    val isLoadingImages: Boolean = false
)

class BreedDetailViewModel(
    private val repository: DogRepository,
    private val breedId: Int
) : ViewModel() {

    private val images = MutableStateFlow<List<String>>(emptyList())
    private val loadingImages = MutableStateFlow(false)

    val uiState: StateFlow<BreedDetailUiState> =
        combine(repository.getBreedById(breedId), images, loadingImages) { breed, imgs, loading ->
            BreedDetailUiState(breed, imgs, loading)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BreedDetailUiState())

    init { loadImages() }

    private fun loadImages() {
        viewModelScope.launch {
            loadingImages.value = true
            images.value = runCatching { repository.getBreedImages(breedId) }.getOrDefault(emptyList())
            loadingImages.value = false
        }
    }

    fun toggleFavorite() {
        val current = uiState.value.breed ?: return
        viewModelScope.launch {
            repository.toggleFavorite(breedId, !current.isFavorite)
        }
    }
    companion object {
        fun factory(repository: DogRepository, breedId: Int): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { BreedDetailViewModel(repository, breedId) }
            }
    }
}