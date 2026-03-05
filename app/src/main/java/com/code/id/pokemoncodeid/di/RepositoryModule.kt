package com.code.id.pokemoncodeid.di

import com.code.id.pokemoncodeid.data.local.PokemonLocalDataSource
import com.code.id.pokemoncodeid.data.local.UserLocalDataSource
import com.code.id.pokemoncodeid.data.remote.PokemonApiService
import com.code.id.pokemoncodeid.data.repository.PokemonRepositoryImpl
import com.code.id.pokemoncodeid.data.repository.UserRepositoryImpl
import com.code.id.pokemoncodeid.domain.repository.IPokemonRepository
import com.code.id.pokemoncodeid.domain.repository.IUserRepository
import com.code.id.pokemoncodeid.utils.NetworkUtil
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideUserRepository(
        localDataSource: UserLocalDataSource
    ): IUserRepository {
        return UserRepositoryImpl(localDataSource)
    }

    @Provides
    @Singleton
    fun providePokemonRepository(
        apiService: PokemonApiService,
        pokemonLocalDataSource: PokemonLocalDataSource,
        networkUtil: NetworkUtil
    ): IPokemonRepository {
        return PokemonRepositoryImpl(apiService, pokemonLocalDataSource, networkUtil)
    }
}