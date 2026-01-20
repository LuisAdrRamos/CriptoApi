package com.epn.criptoapi.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.epn.criptoapi.ui.screens.CryptoDetailScreen
import com.epn.criptoapi.ui.screens.CryptoListScreen
import com.epn.criptoapi.ui.screens.TrendingScreen
import com.epn.criptoapi.ui.viewmodel.CryptoDetailViewModel
import com.epn.criptoapi.ui.screens.FavoritesScreen

// Definimos las rutas de navegación
sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    object Market : Screen("market", "Mercado", Icons.Filled.Home)
    object Trending : Screen("trending", "Trending", Icons.Filled.Star)
    object Detail : Screen("detail/{cryptoId}", "Detalle") {
        fun createRoute(cryptoId: String) = "detail/$cryptoId"
    }

    object Favorites : Screen("favorites", "Favoritos", Icons.Filled.Favorite) // Nuevo
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    // Lista de pantallas para la barra inferior
    val items = listOf(
        Screen.Market,
        Screen.Favorites,
        Screen.Trending
    )

    Scaffold(
        bottomBar = {
            // Solo mostramos la barra de navegación si no estamos en el detalle
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val isDetailScreen = currentDestination?.route?.startsWith("detail") == true

            if (!isDetailScreen) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Market.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Ruta 1: Lista de Mercado
            composable(Screen.Market.route) {
                CryptoListScreen(
                    onCryptoClick = { cryptoId ->
                        navController.navigate(Screen.Detail.createRoute(cryptoId))
                    }
                )
            }

            // Ruta 2: Trending
            composable(Screen.Trending.route) {
                TrendingScreen(
                    onCryptoClick = { cryptoId ->
                        navController.navigate(Screen.Detail.createRoute(cryptoId))
                    }
                )
            }

            // Ruta 3: Detalle
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("cryptoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val cryptoId = backStackEntry.arguments?.getString("cryptoId") ?: return@composable
                // Usamos viewModel() para obtener o crear la instancia
                val detailViewModel: CryptoDetailViewModel = viewModel()

                CryptoDetailScreen(
                    cryptoId = cryptoId,
                    viewModel = detailViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Ruta 4: Favoritos
            composable (Screen.Favorites.route) {
                FavoritesScreen(
                    onCryptoClick = { cryptoId ->
                        navController.navigate(Screen.Detail.createRoute(cryptoId))
                    }
                )
            }
        }
    }
}