package com.epn.criptoapi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.epn.criptoapi.ui.viewmodel.CryptoUiState
import com.epn.criptoapi.ui.viewmodel.CryptoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: CryptoViewModel = viewModel(), // Reutilizamos el mismo ViewModel
    onCryptoClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("❤️ Mis Favoritos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = uiState) {
                is CryptoUiState.Loading -> LoadingContent() // Reutilizamos de CryptoListScreen
                is CryptoUiState.Error -> ErrorContent(state.message) { viewModel.loadCryptos() }
                is CryptoUiState.Success -> {
                    // FILTRAMOS LA LISTA REAL
                    val favoriteCryptos = state.cryptos.filter { favoriteIds.contains(it.id) }

                    if (favoriteCryptos.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Aún no tienes favoritos guardados")
                        }
                    } else {
                        // Reutilizamos la lista que ya creamos (asegúrate que CryptoList sea public)
                        CryptoList(
                            cryptos = favoriteCryptos,
                            favoriteIds = favoriteIds,
                            onCryptoClick = onCryptoClick,
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )
                    }
                }
            }
        }
    }
}