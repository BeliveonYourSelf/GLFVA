// FavoriteManager.kt
package com.gall.my.app.utility

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object FavoriteManager {
    private const val PREF_NAME = "favorites"
    private const val KEY_FAVORITES = "favorite_images"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isFavorite(context: Context, imagePath: String): Boolean {
        val favorites = getFavorites(context)
        return favorites.contains(imagePath)
    }

    fun toggleFavorite(context: Context, imagePath: String): Boolean {
        val favorites = getFavorites(context).toMutableSet()
        val isFav = if (favorites.contains(imagePath)) {
            favorites.remove(imagePath)
            false
        } else {
            favorites.add(imagePath)
            true
        }
        saveFavorites(context, favorites)
        return isFav
    }

    private fun getFavorites(context: Context): Set<String> {
        return getPreferences(context).getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    private fun saveFavorites(context: Context, favorites: Set<String>) {
        getPreferences(context).edit { putStringSet(KEY_FAVORITES, favorites) }
    }
}