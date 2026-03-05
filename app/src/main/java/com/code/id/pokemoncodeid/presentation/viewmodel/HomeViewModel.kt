package com.code.id.pokemoncodeid.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code.id.pokemoncodeid.domain.repository.IPokemonRepository
import com.code.id.pokemoncodeid.presentation.ui.dashboard.detail.DetailUiState
import com.code.id.pokemoncodeid.presentation.ui.dashboard.home.HomeUiState
import com.code.id.pokemoncodeid.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: IPokemonRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private val _detailUiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val detailUiState = _detailUiState.asStateFlow()

    private var currentOffset = 0
    private val pageSize = 10
    private var isRequestRunning = false

    init {
        getPokemon()
    }

    fun getPokemon() {
        if (isRequestRunning) return
        if (_uiState.value.endReached) return

        viewModelScope.launch {
            isRequestRunning = true

            if (currentOffset == 0) {
                _uiState.value = _uiState.value.copy(isLoading = true)
            } else {
                _uiState.value = _uiState.value.copy(isPaginationLoading = true)
            }

            val result = repository.getPokemonList(
                offset = currentOffset.toString(),
                limit = pageSize.toString()
            )

            when (result) {

                is Resource.Success -> {
                    val newItems = result.data?.results ?: emptyList()

                    val updatedList = _uiState.value.pokemonList + newItems

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isPaginationLoading = false,
                        pokemonList = updatedList,
                        filteredList = updatedList,
                        endReached = newItems.isEmpty(),
                        isFromCached = result.data?.isFromCached
                    )

                    currentOffset += pageSize
                }

                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isPaginationLoading = false,
                        error = result.message
                    )
                }

                else -> Unit
            }

            isRequestRunning = false
        }
    }

    fun onSearchQueryChange(query: String) {
        val baseList = _uiState.value.pokemonList

        val filtered = if (query.isBlank()) {
            baseList
        } else {
            baseList.filter {
                it.name?.contains(query, ignoreCase = true) == true
            }
        }

        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            filteredList = filtered
        )
    }

    fun getDetailPokemon(url: String) {
        viewModelScope.launch {
            _detailUiState.value = DetailUiState.Loading
            val result = repository.getDetailPokemon(url)

            when (result) {
                is Resource.Success -> {
                    _detailUiState.value = DetailUiState.Success(result.data)
                }

                is Resource.Error -> {
                    _detailUiState.value = DetailUiState.Error(result.message)
                }

                else -> Unit
            }
        }
    }
}