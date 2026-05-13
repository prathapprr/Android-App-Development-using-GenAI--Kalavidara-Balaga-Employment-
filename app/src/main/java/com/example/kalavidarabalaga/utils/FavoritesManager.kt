package com.example.kalavidarabalaga.utils

import android.content.Context
import android.content.SharedPreferences

class FavoritesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)

    fun toggleFavorite(artistId: String) {
        val favorites = getFavorites().toMutableSet()
        if (favorites.contains(artistId)) {
            favorites.remove(artistId)
        } else {
            favorites.add(artistId)
        }
        prefs.edit().putStringSet("fav_ids", favorites).apply()
    }

    fun isFavorite(artistId: String): Boolean {
        return getFavorites().contains(artistId)
    }

    fun getFavorites(): Set<String> {
        return prefs.getStringSet("fav_ids", emptySet()) ?: emptySet()
    }
}
