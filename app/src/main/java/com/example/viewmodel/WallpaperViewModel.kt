package com.example.viewmodel

import android.app.Application
import android.app.DownloadManager
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.data.AppDatabase
import com.example.data.FavoriteWallpaper
import com.example.data.Wallpaper
import com.example.data.WallpaperRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class WallpaperUiState {
    object Idle : WallpaperUiState()
    object Setting : WallpaperUiState()
    data class Success(val message: String) : WallpaperUiState()
    data class Error(val error: String) : WallpaperUiState()
}

class WallpaperViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val favoriteDao = db.favoriteDao()

    // UI state inputs
    val categories = WallpaperRegistry.categories
    val selectedCategory = MutableStateFlow("All Wallpapers")
    val searchQuery = MutableStateFlow("")
    val filterFavoritesOnly = MutableStateFlow(false)

    // Current operating wallpaper in detail/preview
    val activeWallpaper = MutableStateFlow<Wallpaper?>(null)

    // Wallpaper setting progress state
    private val _settingState = MutableStateFlow<WallpaperUiState>(WallpaperUiState.Idle)
    val settingState: StateFlow<WallpaperUiState> = _settingState

    // Favorites fetched reactively from Room database
    val favorites: StateFlow<Set<String>> = favoriteDao.getAllFavorites()
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    // Combined filtered list based on search, category, and favorite filter
    val filteredWallpapers: StateFlow<List<Wallpaper>> = combine(
        selectedCategory,
        searchQuery,
        filterFavoritesOnly,
        favorites
    ) { category, query, favOnly, favSet ->
        WallpaperRegistry.wallpapers.filter { wp ->
            val matchesCategory = category == "All Wallpapers" || wp.category == category
            val matchesSearch = query.isEmpty() || 
                    wp.title.contains(query, ignoreCase = true) || 
                    wp.tags.any { it.contains(query, ignoreCase = true) } ||
                    wp.category.contains(query, ignoreCase = true)
            val matchesFavorites = !favOnly || favSet.contains(wp.id)
            
            matchesCategory && matchesSearch && matchesFavorites
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WallpaperRegistry.wallpapers
    )

    fun toggleFavorite(wallpaperId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val isFav = favorites.value.contains(wallpaperId)
            if (isFav) {
                favoriteDao.deleteFavorite(wallpaperId)
            } else {
                favoriteDao.insertFavorite(FavoriteWallpaper(wallpaperId))
            }
        }
    }

    fun selectWallpaper(wallpaper: Wallpaper?) {
        activeWallpaper.value = wallpaper
        _settingState.value = WallpaperUiState.Idle
    }

    fun resetSettingState() {
        _settingState.value = WallpaperUiState.Idle
    }

    // Natively set the wallpaper using WallpaperManager
    fun applyWallpaper(context: Context, wallpaper: Wallpaper, destination: Int) {
        viewModelScope.launch {
            _settingState.value = WallpaperUiState.Setting
            val result = withContext(Dispatchers.IO) {
                try {
                    val loader = ImageLoader(context)
                    val request = ImageRequest.Builder(context)
                        .data(wallpaper.fullUrl)
                        .allowHardware(false) // Required to convert to bitmap for WallpaperManager
                        .build()
                    
                    val imageResult = loader.execute(request)
                    if (imageResult is SuccessResult) {
                        val bitmap = (imageResult.drawable as BitmapDrawable).bitmap
                        val wallpaperManager = WallpaperManager.getInstance(context)
                        
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            val flag = when (destination) {
                                FLAG_HOME -> WallpaperManager.FLAG_SYSTEM
                                FLAG_LOCK -> WallpaperManager.FLAG_LOCK
                                else -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                            }
                            wallpaperManager.setBitmap(bitmap, null, true, flag)
                        } else {
                            // On older Android, fallback to setting both
                            wallpaperManager.setBitmap(bitmap)
                        }
                        WallpaperUiState.Success("Wallpaper applied successfully!")
                    } else {
                        WallpaperUiState.Error("Failed to download wallpaper artwork.")
                    }
                } catch (e: Exception) {
                    WallpaperUiState.Error("Failed to set wallpaper: ${e.localizedMessage}")
                }
            }
            _settingState.value = result
            if (result is WallpaperUiState.Success) {
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
            } else if (result is WallpaperUiState.Error) {
                Toast.makeText(context, result.error, Toast.LENGTH_LONG).show()
            }
        }
    }

    // Natively enqueue download of the 4K wallpaper using system DownloadManager
    fun downloadWallpaper(context: Context, wallpaper: Wallpaper) {
        try {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(wallpaper.fullUrl))
                .setTitle(wallpaper.title)
                .setDescription("Downloading premium 4K wallpaper by ${wallpaper.author}")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "Wallpapers/${wallpaper.title.replace(" ", "_")}.jpg")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            downloadManager.enqueue(request)
            Toast.makeText(context, "Download started! Swipe down notification drawer to view progress.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Download failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val FLAG_HOME = 1
        const val FLAG_LOCK = 2
        const val FLAG_BOTH = 3
    }
}
