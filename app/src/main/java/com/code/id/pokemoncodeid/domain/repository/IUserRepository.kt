package com.code.id.pokemoncodeid.domain.repository

import com.code.id.pokemoncodeid.domain.model.UserEntity
import com.code.id.pokemoncodeid.utils.Resource

interface IUserRepository {
    suspend fun registerUser(userEntity: UserEntity): Boolean
    suspend fun loginUser(username: String, password: String): Resource<UserEntity>
}