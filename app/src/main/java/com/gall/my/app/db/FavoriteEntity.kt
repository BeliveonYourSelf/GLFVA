// FavoriteEntity.kt
package com.gall.my.app.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val imagePath: String,
    val timestamp: Long = System.currentTimeMillis()
)