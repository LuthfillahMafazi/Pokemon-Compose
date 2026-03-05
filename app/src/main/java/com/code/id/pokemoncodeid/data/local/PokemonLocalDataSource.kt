package com.code.id.pokemoncodeid.data.local

import com.code.id.pokemoncodeid.domain.model.PokemonItem
import com.couchbase.lite.DataSource
import com.couchbase.lite.Database
import com.couchbase.lite.Expression
import com.couchbase.lite.MutableDocument
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PokemonLocalDataSource @Inject constructor(
    private val database: Database
) {
    fun insertPokemon(data: List<PokemonItem>) {
        data.forEach { pokemon ->

            val document = MutableDocument("pokemon_${pokemon.name}")

            document.setString("type", "pokemon")
            document.setString("name", pokemon.name)
            document.setString("url", pokemon.url)

            database.save(document)
        }
    }

    fun getPokemonList(): List<PokemonItem> {
        val query = QueryBuilder
            .select(
                SelectResult.property("name"),
                SelectResult.property("url")
            )
            .from(DataSource.database(database))
            .where(
                Expression.property("type")
                    .equalTo(Expression.string("pokemon"))
            )

        val result = query.execute()

        return result.allResults().map {

            PokemonItem(
                name = it.getString("name"),
                url = it.getString("url")
            )
        }
    }
}