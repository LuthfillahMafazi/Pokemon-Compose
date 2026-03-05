package com.code.id.pokemoncodeid.presentation.ui.dashboard.detail

import com.code.id.pokemoncodeid.domain.model.PokemonDetailResponse

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val data: PokemonDetailResponse?) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}