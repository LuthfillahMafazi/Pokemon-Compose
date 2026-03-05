package com.code.id.pokemoncodeid.domain.model

data class PokemonDetailResponse (
    val abilities: List<AbilitiesData>? = null,
    val forms: List<FormsItem>? = null,
    val sprites: SpritesItem? = null
)

data class AbilitiesData (
    val ability: AbilityItem? = null
)

data class AbilityItem (
    val name: String? = null,
    val url: String? = null
)
data class FormsItem (
    val name: String? = null,
)

data class SpritesItem (
    val front_default: String? = null
)