// FavoriteDao.kt
package com.gall.my.app.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)
    
    @Query("DELETE FROM favorites WHERE imagePath = :imagePath")
    suspend fun deleteFavorite(imagePath: String)
    

    

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE imagePath = :imagePath)")
    suspend fun isFavorite(imagePath: String): Boolean
}