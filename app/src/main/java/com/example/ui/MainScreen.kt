package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.Wallpaper
import com.example.ui.theme.BorderGrey
import com.example.ui.theme.CardBackground
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RichBlack
import com.example.ui.theme.SoftGrey
import com.example.ui.theme.WhitePrimary
import com.example.ui.theme.WhiteSecondary
import com.example.viewmodel.WallpaperUiState
import com.example.viewmodel.WallpaperViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: WallpaperViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val filteredWallpapers by viewModel.filteredWallpapers.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterFavoritesOnly by viewModel.filterFavoritesOnly.collectAsState()
    val activeWallpaper by viewModel.activeWallpaper.collectAsState()
    val settingState by viewModel.settingState.collectAsState()

    var showApplyBottomSheet by remember { mutableStateOf(false) }
    val applySheetState = rememberModalBottomSheetState()

    // Safe drawing top padding to support full-bleed design correctly
    val topBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RichBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topBarPadding)
        ) {
            // === HEADER ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ULTRA 4K",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.5.sp
                    )
                    Text(
                        text = "WALLPAPERS",
                        color = WhitePrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                // Favorite filter button
                IconButton(
                    onClick = { viewModel.filterFavoritesOnly.value = !filterFavoritesOnly },
                    modifier = Modifier
                        .background(
                            if (filterFavoritesOnly) GoldPrimary.copy(alpha = 0.15f) else SoftGrey,
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (filterFavoritesOnly) GoldPrimary else Color.Transparent,
                            CircleShape
                        )
                        .testTag("favorites_filter_button")
                ) {
                    Icon(
                        imageVector = if (filterFavoritesOnly) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Show favorites",
                        tint = if (filterFavoritesOnly) GoldPrimary else WhiteSecondary
                    )
                }
            }

            // === SEARCH BAR ===
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("search_input"),
                placeholder = {
                    Text(
                        "Search mountains, neon, wildlife...",
                        color = WhiteSecondary,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search icon",
                        tint = GoldPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = WhiteSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WhitePrimary,
                    unfocusedTextColor = WhitePrimary,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = SoftGrey,
                    focusedContainerColor = SoftGrey.copy(alpha = 0.5f),
                    unfocusedContainerColor = SoftGrey.copy(alpha = 0.3f)
                )
            )

            // === CATEGORIES HORIZONTAL ROW ===
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) GoldPrimary else SoftGrey.copy(alpha = 0.5f)
                            )
                            .clickable { viewModel.selectedCategory.value = category }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("category_pill_${category.replace(" ", "_")}")
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) RichBlack else WhitePrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // === WALLPAPER GRID ===
            if (filteredWallpapers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FilterList,
                            contentDescription = "No result",
                            tint = GoldDark,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Premium Artworks Found",
                            color = WhitePrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "We couldn't find any wallpapers matching your search. Try resetting filters or changing your query.",
                            color = WhiteSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("wallpaper_grid"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredWallpapers, key = { it.id }) { wp ->
                        val isFav = favorites.contains(wp.id)
                        WallpaperCard(
                            wallpaper = wp,
                            isFavorite = isFav,
                            onToggleFavorite = { viewModel.toggleFavorite(wp.id) },
                            onTap = { viewModel.selectWallpaper(wp) }
                        )
                    }
                }
            }
        }

        // === IMMERSIVE DETAIL PREVIEW OVERLAY ===
        AnimatedVisibility(
            visible = activeWallpaper != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.fillMaxSize()
        ) {
            activeWallpaper?.let { wp ->
                ImmersivePreviewOverlay(
                    wallpaper = wp,
                    isFavorite = favorites.contains(wp.id),
                    onClose = { viewModel.selectWallpaper(null) },
                    onToggleFavorite = { viewModel.toggleFavorite(wp.id) },
                    onApplyClick = { showApplyBottomSheet = true },
                    onDownloadClick = { viewModel.downloadWallpaper(context, wp) },
                    settingState = settingState
                )
            }
        }

        // === SET WALLPAPER ACTION SHEET ===
        if (showApplyBottomSheet && activeWallpaper != null) {
            ModalBottomSheet(
                onDismissRequest = { showApplyBottomSheet = false },
                sheetState = applySheetState,
                containerColor = CardBackground,
                contentColor = WhitePrimary,
                scrimColor = Color.Black.copy(alpha = 0.7f),
                modifier = Modifier.testTag("apply_bottom_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SET WALLPAPER",
                        color = GoldAccent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Apply this 4K artwork to your smartphone",
                        color = WhiteSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Option 1: Home Screen
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                applySheetState.hide()
                                showApplyBottomSheet = false
                                activeWallpaper?.let {
                                    viewModel.applyWallpaper(context, it, WallpaperViewModel.FLAG_HOME)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftGrey),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("apply_home_screen_btn"),
                        border = BorderStroke(1.dp, BorderGrey)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Home, "Home Screen", tint = GoldAccent)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Apply to Home Screen", color = WhitePrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Option 2: Lock Screen
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                applySheetState.hide()
                                showApplyBottomSheet = false
                                activeWallpaper?.let {
                                    viewModel.applyWallpaper(context, it, WallpaperViewModel.FLAG_LOCK)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftGrey),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("apply_lock_screen_btn"),
                        border = BorderStroke(1.dp, BorderGrey)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Lock, "Lock Screen", tint = GoldAccent)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Apply to Lock Screen", color = WhitePrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Option 3: Both
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                applySheetState.hide()
                                showApplyBottomSheet = false
                                activeWallpaper?.let {
                                    viewModel.applyWallpaper(context, it, WallpaperViewModel.FLAG_BOTH)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("apply_both_screens_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Wallpaper, "Both", tint = RichBlack)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Apply to Both Screens", color = RichBlack, fontWeight = FontWeight.Black)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun WallpaperCard(
    wallpaper: Wallpaper,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onTap: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clickable { onTap() }
            .testTag("wallpaper_card_${wallpaper.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, BorderGrey)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main image
            AsyncImage(
                model = wallpaper.thumbnailUrl,
                contentDescription = wallpaper.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic vignette background for titles
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Favorite Overlay Button
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .size(36.dp)
                    .testTag("favorite_button_${wallpaper.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint = if (isFavorite) GoldPrimary else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Metadata card text
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = wallpaper.title,
                    color = WhitePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "by ${wallpaper.author}",
                    color = GoldAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ImmersivePreviewOverlay(
    wallpaper: Wallpaper,
    isFavorite: Boolean,
    onClose: () -> Unit,
    onToggleFavorite: () -> Unit,
    onApplyClick: () -> Unit,
    onDownloadClick: () -> Unit,
    settingState: WallpaperUiState
) {
    // Interactive Tab preview options
    var selectedPreviewTab by remember { mutableStateOf("Original") }
    
    // Dynamic Filter effects
    var softBlurEnabled by remember { mutableStateOf(false) }
    var noirFilterEnabled by remember { mutableStateOf(false) }

    val formattedTime = remember { SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()) }
    val formattedDate = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RichBlack)
    ) {
        // === FULL SCREEN WALLPAPER CANVAS ===
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                }
        ) {
            AsyncImage(
                model = wallpaper.previewUrl,
                contentDescription = wallpaper.title,
                contentScale = ContentScale.Crop,
                colorFilter = if (noirFilterEnabled) {
                    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
                } else null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(if (softBlurEnabled) 12.dp else 0.dp)
            )

            // Dynamic radial dark shading for optimal contrast overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.5f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
        }

        // === SIMULATED LOCK SCREEN LAYOUT OVERLAY ===
        if (selectedPreviewTab == "Lock Screen") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Lock icon",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = formattedTime,
                    color = Color.White,
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Thin,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = formattedDate,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(48.dp))
                
                // Mock notification bubble card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(GoldPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Wallpaper, "System Notify", tint = RichBlack, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("System Manager", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Applying premium 4K design asset is ready", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // === SIMULATED HOME SCREEN LAYOUT OVERLAY ===
        if (selectedPreviewTab == "Home Screen") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(36.dp))
                
                // Minimalist clock widget
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(formattedTime, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text(formattedDate, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "Themes",
                            tint = GoldAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Grid of typical mockup app icons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MockAppIcon(name = "Phone", iconColor = Color(0xFF4CAF50))
                        MockAppIcon(name = "Messages", iconColor = Color(0xFF2196F3))
                        MockAppIcon(name = "Camera", iconColor = Color(0xFF9C27B0))
                        MockAppIcon(name = "Wallpapers", iconColor = GoldPrimary)
                    }
                }
            }
        }

        // === TOP FLOATING ACTION BAR ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .testTag("preview_back_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = wallpaper.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Shot by ${wallpaper.author} • 4K UHD",
                    color = GoldAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .testTag("preview_favorite_toggle")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite toggle",
                    tint = if (isFavorite) GoldPrimary else Color.White
                )
            }
        }

        // === IMMERSIVE CONTROLS BOTTOM PANEL ===
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // === PREVIEW TABS ROW ===
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .border(1.dp, BorderGrey, RoundedCornerShape(20.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf("Original", "Lock Screen", "Home Screen")
                tabs.forEach { tab ->
                    val isSelected = selectedPreviewTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) SoftGrey else Color.Transparent)
                            .clickable { selectedPreviewTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("preview_tab_$tab")
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.6f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === CUSTOMIZATION FILTERS ROW ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Soft Blur Toggle
                FilterChipButton(
                    label = "Soft Blur",
                    active = softBlurEnabled,
                    onClick = { softBlurEnabled = !softBlurEnabled },
                    icon = Icons.Filled.BlurOn,
                    tag = "filter_blur"
                )

                // Noir Filter Toggle
                FilterChipButton(
                    label = "Noir Filter",
                    active = noirFilterEnabled,
                    onClick = { noirFilterEnabled = !noirFilterEnabled },
                    icon = Icons.Filled.Palette,
                    tag = "filter_noir"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // === MAIN CTA BUTTON BAR ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Download source 4K image
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier
                        .size(56.dp)
                        .background(SoftGrey, RoundedCornerShape(16.dp))
                        .border(1.dp, BorderGrey, RoundedCornerShape(16.dp))
                        .testTag("download_4k_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = "Download ultra quality",
                        tint = GoldPrimary
                    )
                }

                // 2. Set Wallpaper button
                Button(
                    onClick = onApplyClick,
                    enabled = settingState !is WallpaperUiState.Setting,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("apply_wallpaper_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        disabledContainerColor = GoldDark
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (settingState is WallpaperUiState.Setting) {
                        CircularProgressIndicator(
                            color = RichBlack,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Wallpaper, "Wallpaper", tint = RichBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "APPLY WALLPAPER",
                                color = RichBlack,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) GoldPrimary.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.5f))
            .border(
                1.dp,
                if (active) GoldPrimary else BorderGrey,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) GoldPrimary else Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (active) GoldPrimary else Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            if (active) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Active",
                    tint = GoldPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun MockAppIcon(
    name: String,
    iconColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Palette,
                contentDescription = name,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// Insets support helper
@Composable
fun Modifier.statusBarsPadding(): Modifier {
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return this.padding(top = topPadding)
}
