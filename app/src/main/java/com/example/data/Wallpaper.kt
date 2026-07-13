package com.example.data

data class Wallpaper(
    val id: String,
    val title: String,
    val category: String,
    val tags: List<String>,
    val author: String,
    val unsplashId: String
) {
    // Optimized vertical aspect ratio preview URLs
    val thumbnailUrl: String
        get() = "https://images.unsplash.com/$unsplashId?auto=format&fit=crop&w=400&h=711&q=80"

    val previewUrl: String
        get() = "https://images.unsplash.com/$unsplashId?auto=format&fit=crop&w=1080&h=1920&q=85"

    val fullUrl: String
        get() = "https://images.unsplash.com/$unsplashId?auto=format&fit=crop&w=2160&h=3840&q=90"
}
