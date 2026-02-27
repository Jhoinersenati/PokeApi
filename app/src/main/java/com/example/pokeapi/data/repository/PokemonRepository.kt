package com.example.pokeapi.data.repository

import com.example.pokeapi.data.local.dao.FavoritePokemonDao
import com.example.pokeapi.data.local.entity.FavoritePokemonEntity
import com.example.pokeapi.data.remote.RetrofitClient
import com.example.pokeapi.domain.model.PokemonDetail
import com.example.pokeapi.domain.model.PokemonItem
import com.example.pokeapi.domain.model.Stat
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PokemonRepository(private val favoriteDao: FavoritePokemonDao) {
    private val api = RetrofitClient.api

    private val typeTranslations = mapOf(
        "normal" to "Normal",
        "fire" to "Fuego",
        "water" to "Agua",
        "electric" to "Eléctrico",
        "grass" to "Planta",
        "ice" to "Hielo",
        "fighting" to "Lucha",
        "poison" to "Veneno",
        "ground" to "Tierra",
        "flying" to "Volador",
        "psychic" to "Psíquico",
        "bug" to "Bicho",
        "rock" to "Roca",
        "ghost" to "Fantasma",
        "dragon" to "Dragón",
        "dark" to "Siniestro",
        "steel" to "Acero",
        "fairy" to "Hada"
    )

    private val statTranslations = mapOf(
        "hp" to "PS",
        "attack" to "Ataque",
        "defense" to "Defensa",
        "special-attack" to "At. Esp.",
        "special-defense" to "Def. Esp.",
        "speed" to "Velocidad"
    )

    suspend fun getPokemonList(limit: Int, offset: Int): List<PokemonItem> = coroutineScope {
        val response = api.getPokemonList(limit, offset)
        response.results.map { entry ->
            val id = entry.url.trimEnd('/').split("/").last().toInt()
            // Para el ejercicio 3 y 5 (color por tipo y búsqueda por tipo) 
            // necesitamos los tipos ya en la lista. 
            // Hacemos una llamada rápida por cada uno (en paralelo)
            async {
                val detail = api.getPokemonDetail(id)
                PokemonItem(
                    id = id,
                    name = entry.name.replaceFirstChar { it.uppercase() },
                    imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png",
                    types = detail.types.map { 
                        typeTranslations[it.type.name] ?: it.type.name.replaceFirstChar { c -> c.uppercase() } 
                    }
                )
            }
        }.map { it.await() }
    }

    suspend fun getPokemonDetail(id: Int): PokemonDetail = coroutineScope {
        val detailDeferred = async { api.getPokemonDetail(id) }
        val speciesDeferred = async { api.getPokemonSpecies(id) }
        
        val response = detailDeferred.await()
        val species = speciesDeferred.await()

        val spanishName = species.names
            .firstOrNull { it.language.name == "es" }?.name
            ?: response.name.replaceFirstChar { it.uppercase() }

        val genus = species.genera
            .firstOrNull { it.language.name == "es" }?.genus
            ?: ""

        val description = species.flavorTextEntries
            .lastOrNull { it.language.name == "es" }
            ?.flavorText
            ?.replace("\n", " ")
            ?.replace("\u000c", " ")
            ?: ""

        PokemonDetail(
            id = response.id,
            name = spanishName,
            height = response.height,
            weight = response.weight,
            types = response.types.map { typeSlot ->
                typeTranslations[typeSlot.type.name]
                    ?: typeSlot.type.name.replaceFirstChar { it.uppercase() }
            },
            imageUrl = response.sprites.other?.officialArtwork?.frontDefault
                ?: response.sprites.frontDefault ?: "",
            stats = response.stats.map { statSlot ->
                Stat(
                    name = statTranslations[statSlot.stat.name] ?: statSlot.stat.name,
                    value = statSlot.baseStat
                )
            },
            genus = genus,
            description = description
        )
    }

    // --- Favoritos (Room) ---
    fun getAllFavorites(): Flow<List<PokemonItem>> {
        return favoriteDao.getAllFavorites().map { entities ->
            entities.map { entity ->
                PokemonItem(
                    id = entity.id,
                    name = entity.name,
                    imageUrl = entity.imageUrl
                    // Nota: Aquí no guardamos tipos por simplicidad, pero se podría
                )
            }
        }
    }

    suspend fun isFavorite(id: Int): Boolean = favoriteDao.isFavorite(id)

    suspend fun toggleFavorite(pokemon: PokemonItem) {
        if (isFavorite(pokemon.id)) {
            favoriteDao.removeFavorite(FavoritePokemonEntity(pokemon.id, pokemon.name, pokemon.imageUrl))
        } else {
            favoriteDao.addFavorite(FavoritePokemonEntity(pokemon.id, pokemon.name, pokemon.imageUrl))
        }
    }
}
