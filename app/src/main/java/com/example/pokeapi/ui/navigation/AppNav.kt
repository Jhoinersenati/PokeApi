package com.example.pokeapi.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pokeapi.data.local.PokemonDatabase
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.ui.screens.detail.PokemonDetailScreen
import com.example.pokeapi.ui.screens.detail.PokemonDetailViewModel
import com.example.pokeapi.ui.screens.pokedex.PokedexScreen
import com.example.pokeapi.ui.screens.pokedex.PokedexViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

@Composable
fun AppNav() {
    val context = LocalContext.current
    val database = PokemonDatabase.getDatabase(context)
    val repository = PokemonRepository(database.favoriteDao())

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "pokedex",
        enterTransition = { fadeIn(animationSpec = tween(500)) },
        exitTransition = { fadeOut(animationSpec = tween(500)) }
    ) {
        composable("pokedex") {
            val viewModel: PokedexViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PokedexViewModel(repository) as T
                    }
                }
            )
            PokedexScreen(
                onPokemonClick = { id -> navController.navigate("detail/$id") },
                viewModel = viewModel
            )
        }
        composable(
            route = "detail/{pokemonId}",
            arguments = listOf(navArgument("pokemonId") { type = NavType.IntType }),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(500)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(500)
                )
            }
        ) { backStackEntry ->
            val pokemonId = backStackEntry.arguments?.getInt("pokemonId") ?: 1
            val viewModel: PokemonDetailViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PokemonDetailViewModel(repository) as T
                    }
                }
            )
            PokemonDetailScreen(
                pokemonId = pokemonId,
                onBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}
