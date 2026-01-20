package com.epn.criptoapi.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.epn.criptoapi.data.model.Crypto
import com.epn.criptoapi.data.repository.CryptoRepository
import com.epn.criptoapi.data.local.FavoritesManager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estados posibles de la UI
 */
sealed class CryptoUiState {
    object Loading : CryptoUiState()
    data class Success(val cryptos: List<Crypto>) : CryptoUiState()
    data class Error(val message: String) : CryptoUiState()
}

/**
 * ViewModel que maneja la lógica de negocio y estado de la UI
 *
 * ¿Por qué ViewModel?
 * - Sobrevive a cambios de configuración (rotación de pantalla)
 * - Separa la lógica de negocio de la UI
 * - Maneja el ciclo de vida correctamente
 */
class CryptoViewModel(application : Application) : AndroidViewModel(application) {

    private val repository = CryptoRepository()

    private val favoritesManager = FavoritesManager(application) // Inicializamos el manager

    // Estado de la UI usando StateFlow
    private val _uiState = MutableStateFlow<CryptoUiState>(CryptoUiState.Loading)
    val uiState: StateFlow<CryptoUiState> = _uiState.asStateFlow()

    // Estado para los IDs favoritos
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    // Lista completa para búsqueda local
    private var allCryptos: List<Crypto> = emptyList()

    // Query de búsqueda
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        // Cargar datos al iniciar
        loadFavorites()
        loadCryptos()
    }

    private fun loadFavorites() {
        _favoriteIds.value = favoritesManager.getFavorites()
    }

    fun toggleFavorite(cryptoId: String) {
        if (favoritesManager.isFavorite(cryptoId)) {
            favoritesManager.removeFavorite(cryptoId)
        } else {
            favoritesManager.addFavorite(cryptoId)
        }
        // Actualizamos el flujo para que la UI reaccione
        _favoriteIds.value = favoritesManager.getFavorites()
    }

    /**
     * Carga la lista de criptomonedas desde la API
     */
    fun loadCryptos() {
        viewModelScope.launch {
            _uiState.value = CryptoUiState.Loading

            repository.getCryptoList()
                .onSuccess { cryptos ->
                    allCryptos = cryptos
                    _uiState.value = CryptoUiState.Success(cryptos)
                }
                .onFailure { error ->
                    _uiState.value = CryptoUiState.Error(
                        error.message ?: "Error desconocido al cargar datos"
                    )
                }
        }
    }

    /**
     * Filtra las criptomonedas por nombre o símbolo
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query

        if (query.isEmpty()) {
            _uiState.value = CryptoUiState.Success(allCryptos)
        } else {
            val filtered = allCryptos.filter { crypto ->
                crypto.name.contains(query, ignoreCase = true) ||
                        crypto.symbol.contains(query, ignoreCase = true)
            }
            _uiState.value = CryptoUiState.Success(filtered)
        }
    }

    /**
     * Refresca los datos desde la API
     */
    fun refresh() {
        _searchQuery.value = ""
        loadCryptos()
    }
}

