package com.code.id.pokemoncodeid.presentation.ui.dashboard.home

import com.code.id.pokemoncodeid.domain.model.PokemonItem

data class HomeUiState(
    val isLoading: Boolean = false,
    val isPaginationLoading: Boolean = false,
    val pokemonList: List<PokemonItem> = emptyList(),
    val filteredList: List<PokemonItem> = emptyList(),
    val searchQuery: String = "",
    val error: String? = null,
    val endReached: Boolean = false,
    val isFromCached: Boolean? = false
)
