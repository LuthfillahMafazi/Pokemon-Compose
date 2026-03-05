package com.code.id.pokemoncodeid.data.repository

import com.code.id.pokemoncodeid.data.local.UserLocalDataSource
import com.code.id.pokemoncodeid.domain.model.UserEntity
import com.code.id.pokemoncodeid.domain.repository.IUserRepository
import com.code.id.pokemoncodeid.utils.Resource
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val localDataSource: UserLocalDataSource
) : IUserRepository {
    override suspend fun registerUser(userEntity: UserEntity): Boolean {
        return localDataSource.registerUser(userEntity)
    }

    override suspend fun loginUser(
        username: String,
        password: String
    ): Resource<UserEntity> {
        return try {

            val user = localDataSource.loginUser(username, password)

            if (user != null) {
                Resource.Success(user)
            } else {
                Resource.Error("Invalid username or password")
            }

        } catch (e: Exception) {
            Resource.Error(e.message ?: "Login failed")
        }
    }
}