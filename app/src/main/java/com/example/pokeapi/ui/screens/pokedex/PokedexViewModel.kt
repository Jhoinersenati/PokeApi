package com.example.pokeapi.ui.screens.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.domain.model.PokemonItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PokedexViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val allPokemonList = MutableStateFlow<List<PokemonItem>>(emptyList())
    private var offset = 0
    private val limit = 20

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex

    val favoritesFlow = repository.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI State que combina todo: Lista total + Favoritos + Búsqueda + Pestaña seleccionada
    val uiState: StateFlow<PokedexUiState> = combine(
        allPokemonList,
        _searchQuery,
        _selectedTabIndex,
        favoritesFlow
    ) { all, query, tabIndex, favs ->
        // Marcamos cuáles son favoritos en tiempo real
        val favIds = favs.map { it.id }.toSet()
        val allMapped = all.map { it.copy(isFavorite = favIds.contains(it.id)) }
        val favoritesMapped = favs.map { it.copy(isFavorite = true) }

        // Filtramos por la pestaña seleccionada (0: Todos, 1: Favoritos)
        val baseList = if (tabIndex == 1) favoritesMapped else allMapped
        
        val filtered = if (query.isBlank()) {
            baseList
        } else {
            baseList.filter { pokemon ->
                pokemon.name.contains(query, ignoreCase = true) ||
                pokemon.id.toString() == query ||
                pokemon.types.any { it.contains(query, ignoreCase = true) }
            }
        }
        
        if (filtered.isEmpty() && all.isEmpty() && tabIndex == 0) {
            PokedexUiState.Loading
        } else {
            PokedexUiState.Success(filtered)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PokedexUiState.Loading)

    init {
        loadPokemonList()
    }

    fun loadPokemonList() {
        if (_selectedTabIndex.value == 1) return // No paginar en favoritos
        viewModelScope.launch {
            try {
                val newPokemon = repository.getPokemonList(limit, offset)
                allPokemonList.value += newPokemon
                offset += limit
            } catch (e: Exception) { }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedTab(index: Int) {
        _selectedTabIndex.value = index
    }

    fun toggleFavorite(pokemon: PokemonItem) {
        viewModelScope.launch {
            repository.toggleFavorite(pokemon)
        }
    }
}
