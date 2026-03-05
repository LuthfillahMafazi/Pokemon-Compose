package com.code.id.pokemoncodeid.domain.repository

import com.code.id.pokemoncodeid.domain.model.PokemonDetailResponse
import com.code.id.pokemoncodeid.domain.model.PokemonResponse
import com.code.id.pokemoncodeid.utils.Resource

interface IPokemonRepository {
    suspend fun getPokemonList(
        offset: String? = "0",
        limit: String? = "20"
    ): Resource<PokemonResponse>

    suspend fun getDetailPokemon(
        url: String? = ""
    ): Resource<PokemonDetailResponse>
}