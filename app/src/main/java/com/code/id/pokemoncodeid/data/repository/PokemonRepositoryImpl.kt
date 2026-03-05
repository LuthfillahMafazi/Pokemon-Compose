package com.code.id.pokemoncodeid.data.repository

import com.code.id.pokemoncodeid.data.local.PokemonLocalDataSource
import com.code.id.pokemoncodeid.data.remote.PokemonApiService
import com.code.id.pokemoncodeid.domain.model.PokemonDetailResponse
import com.code.id.pokemoncodeid.domain.model.PokemonResponse
import com.code.id.pokemoncodeid.domain.repository.IPokemonRepository
import com.code.id.pokemoncodeid.utils.NetworkUtil
import com.code.id.pokemoncodeid.utils.Resource
import javax.inject.Inject

class PokemonRepositoryImpl @Inject constructor(
    private val apiService: PokemonApiService,
    private val pokemonLocalDataSource: PokemonLocalDataSource,
    private val networkUtil: NetworkUtil
) : IPokemonRepository {
    override suspend fun getPokemonList(
        offset: String?,
        limit: String?
    ): Resource<PokemonResponse> {
        return try {
            if (networkUtil.isOnline()) {
                val response = apiService.getPokemonList(offset, limit)

                if (response.isSuccessful) {
                    val data = response.body()?.results ?: emptyList()

                    pokemonLocalDataSource.insertPokemon(data)
                    Resource.Success(response.body())
                } else {
                    Resource.Error(response.message() ?: "error")
                }
            } else {
                val cached = PokemonResponse(
                    isFromCached = true,
                    results = pokemonLocalDataSource.getPokemonList()
                )
                Resource.Success(cached)
            }
        } catch (_: Exception) {
            val cached = PokemonResponse(
                isFromCached = true,
                results = pokemonLocalDataSource.getPokemonList()
            )
            Resource.Success(cached)
        }
    }

    override suspend fun getDetailPokemon(url: String?): Resource<PokemonDetailResponse> {
        return try {
            if (networkUtil.isOnline()) {
                val response = apiService.getDetailPokemon(url.toString())

                if (response.isSuccessful) {
                    Resource.Success(response.body())
                } else {
                    Resource.Error(response.message() ?: "Network error")
                }
            } else {
                Resource.Error("Network error")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error")
        }
    }
}