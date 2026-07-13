package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteWallpaper(
    @PrimaryKey val id: String,
    val timestamp: Long = System.currentTimeMillis()
)
