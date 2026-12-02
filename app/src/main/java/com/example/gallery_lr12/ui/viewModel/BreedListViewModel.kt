package com.example.gallery_lr12.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gallery_lr12.data.BreedEntity
import com.example.gallery_lr12.data.DogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class BreedListUiState(
    val breeds: List<BreedEntity> = emptyList(),
    val query: String = "",
    val isRefreshing: Boolean = false,
    val isInitialLoading: Boolean = false,
    val error: String? = null
)

class BreedListViewModel(private val repository: DogRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val refreshing = MutableStateFlow(false)
    private val initialLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<BreedListUiState> =
        combine(
            query.debounce(300.milliseconds).flatMapLatest(repository::searchBreeds),
            query,
            refreshing,
            initialLoading,
            error
        ) { breeds, q, isRefreshing, isInitialLoading, err ->
            BreedListUiState(breeds, q, isRefreshing, isInitialLoading, err)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BreedListUiState())

    init {
        viewModelScope.launch {
            runCatching { repository.ensureInitialized() }
                .onFailure { error.value = it.message }
            initialLoading.value = false
        }
    }

    fun onQueryChange(value: String) { query.value = value }

    fun refresh() {
        viewModelScope.launch {
            refreshing.value = true
            error.value = null
            runCatching { repository.refresh() }
                .onFailure { error.value = it.message }
            refreshing.value = false
        }
    }

    companion object {
        fun factory(repository: DogRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { BreedListViewModel(repository) }
            }
    }
}