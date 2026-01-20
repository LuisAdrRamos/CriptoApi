package com.epn.criptoapi.data.local

import android.content.Context
import android.content.SharedPreferences

class FavoritesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("crypto_favs", Context.MODE_PRIVATE)

    // Guardamos los favoritos como un Set de Strings (lista de IDs)
    fun getFavorites(): Set<String> {
        return prefs.getStringSet("fav_ids", emptySet()) ?: emptySet()
    }

    fun addFavorite(id: String) {
        val current = getFavorites().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet("fav_ids", current).apply()
    }

    fun removeFavorite(id: String) {
        val current = getFavorites().toMutableSet()
        current.remove(id)
        prefs.edit().putStringSet("fav_ids", current).apply()
    }

    fun isFavorite(id: String): Boolean {
        return getFavorites().contains(id)
    }
}