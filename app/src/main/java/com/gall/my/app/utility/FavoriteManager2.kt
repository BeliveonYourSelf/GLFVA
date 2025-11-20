// FavoriteManager.kt
package com.gall.my.app.utility

import android.content.Context
import com.gall.my.app.db.AppDatabase
import com.gall.my.app.db.FavoriteEntity

object FavoriteManager2 {
    private fun getDao(context: Context) = AppDatabase.getDatabase(context).favoriteDao()

    suspend fun isFavorite(context: Context, imagePath: String): Boolean {
        return getDao(context).isFavorite(imagePath)
    }

    suspend fun toggleFavorite(context: Context, imagePath: String): Boolean {
        val dao = getDao(context)
        return if (dao.isFavorite(imagePath)) {
            dao.deleteFavorite(imagePath)
            false
        } else {
            dao.insertFavorite(FavoriteEntity(imagePath = imagePath))
            true
        }
    }

}