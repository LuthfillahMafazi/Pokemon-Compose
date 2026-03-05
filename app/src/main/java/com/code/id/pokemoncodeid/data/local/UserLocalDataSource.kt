package com.code.id.pokemoncodeid.data.local

import com.code.id.pokemoncodeid.domain.model.UserEntity
import com.couchbase.lite.DataSource
import com.couchbase.lite.Database
import com.couchbase.lite.Expression
import com.couchbase.lite.Meta
import com.couchbase.lite.MutableDocument
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserLocalDataSource @Inject constructor(
    private val database: Database
) {
    fun registerUser(userEntity: UserEntity): Boolean {
        return try {
            val document = MutableDocument()
                .setString("type", "user")
                .setString("username", userEntity.userName)
                .setString("password", hashPassword(userEntity.password))
            database.save(document)

            return true
        } catch (_: Exception) {
            false
        }
    }

    fun loginUser(username: String, password: String): UserEntity? {
        val query = QueryBuilder
            .select(
                SelectResult.expression(Meta.id),
                SelectResult.property("username"),
                SelectResult.property("password")
            )
            .from(DataSource.database(database))
            .where(
                Expression.property("type").equalTo(Expression.string("user"))
                    .and(Expression.property("username").equalTo(Expression.string(username)))
            )
        val result = query.execute()

        val row = result.allResults().firstOrNull() ?: return null

        val storedPassword = row.getString("password") ?: return null

        return if (verifyPassword(password, storedPassword)) {
            UserEntity(
                id = row.getString("id")?.hashCode() ?: 0,
                userName = row.getString("username") ?: "",
                password = ""
            )
        } else null
    }

    private fun hashPassword(password: String): String {
        return password.hashCode().toString()
    }

    private fun verifyPassword(
        input: String,
        stored: String
    ): Boolean {
        return hashPassword(input) == stored
    }
}