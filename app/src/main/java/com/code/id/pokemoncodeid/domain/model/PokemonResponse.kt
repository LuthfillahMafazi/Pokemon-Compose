package com.code.id.pokemoncodeid.domain.model

data class PokemonResponse (
    val count: Int? = 0,
    val next: String? = null,
    val results: List<PokemonItem>? = null,
    val isFromCached: Boolean? = false
)

data class PokemonItem (
    val name: String? = null,
    val url: String? = null
)
