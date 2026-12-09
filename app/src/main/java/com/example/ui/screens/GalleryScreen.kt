package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.R
import com.example.data.model.GalleryItem
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.SkeletonShimmerBox
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RichGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.viewmodel.MasjidViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    viewModel: MasjidViewModel,
    userProfile: UserProfile?,
    onShowMessage: (String) -> Unit
) {
    val categoriesState by viewModel.galleryCategoriesState.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryItemsState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var viewerStartIndex by remember { mutableStateOf<Int?>(null) }

    val favourites = userProfile?.favouriteImageIds.orEmpty()
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshAll() },
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header + Search + Category Filter Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Islamic Gallery",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search wallpapers, architecture, verses...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = EmeraldPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = RichGold.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gallery_search_input")
                )

                val chipNames = remember(categories) {
                    listOf("All", "Featured", "Favourites") + categories.map { it.name }.distinct()
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chipNames) { chip ->
                        FilterChip(
                            selected = selectedCategory == chip,
                            onClick = { selectedCategory = chip },
                            label = { Text(chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }
            }

            when (val state = galleryState) {
                is UiState.Loading -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SkeletonShimmerBox(height = 190.dp)
                        SkeletonShimmerBox(height = 190.dp)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        ErrorStateCard(message = state.message)
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(state.data, searchQuery, selectedCategory, favourites) {
                        state.data.filter { item ->
                            val matchesSearch = searchQuery.isBlank() ||
                                item.title.contains(searchQuery, ignoreCase = true) ||
                                item.description.contains(searchQuery, ignoreCase = true) ||
                                item.categoryName.contains(searchQuery, ignoreCase = true)
                            val matchesCategory = when (selectedCategory) {
                                "All" -> true
                                "Featured" -> item.featured
                                "Favourites" -> item.id in favourites
                                else -> item.categoryName.equals(selectedCategory, ignoreCase = true)
                            }
                            matchesSearch && matchesCategory
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Filled.Collections,
                                title = "No Wallpapers Found",
                                message = if (state.data.isEmpty()) {
                                    "Admins can add external HTTPS wallpaper URLs and categories from the Admin Panel."
                                } else {
                                    "Try clearing your search or selecting another category."
                                }
                            )
                        }
                    } else {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val columns = if (maxWidth >= 600.dp) 3 else 2
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(filtered, key = { _, item -> item.id }) { idx, item ->
                                    val isFav = item.id in favourites
                                    GalleryGridCard(
                                        item = item,
                                        isFavourite = isFav,
                                        onClick = { viewerStartIndex = idx },
                                        onToggleFav = {
                                            scope.launch {
                                                viewModel.toggleFavouriteImage(item.id, favourites)
                                                    .onFailure { onShowMessage(it.localizedMessage ?: "Failed to update favourite") }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    viewerStartIndex?.let { startIndex ->
                        if (filtered.isNotEmpty()) {
                            FullScreenGalleryViewer(
                                items = filtered,
                                initialIndex = startIndex.coerceIn(0, filtered.lastIndex),
                                favourites = favourites,
                                onToggleFav = { id ->
                                    scope.launch {
                                        viewModel.toggleFavouriteImage(id, favourites)
                                    }
                                },
                                onShowMessage = onShowMessage,
                                onDismiss = { viewerStartIndex = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryGridCard(
    item: GalleryItem,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                placeholder = painterResource(R.drawable.img_hero_banner),
                error = painterResource(R.drawable.img_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, DeepForestGreen.copy(alpha = 0.9f))
                        )
                    )
                    .padding(10.dp)
            ) {
                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        maxLines = 1
                    )
                }
            }
            if (item.featured) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RichGold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(12.dp))
                        Text("Featured", style = MaterialTheme.typography.labelSmall, color = DeepForestGreen)
                    }
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.38f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favourite",
                        tint = if (isFavourite) Color(0xFFFF6B6B) else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenGalleryViewer(
    items: List<GalleryItem>,
    initialIndex: Int,
    favourites: List<String>,
    onToggleFav: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { items.size })

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val item = items[page]
                var scale by remember(page) { mutableFloatStateOf(1f) }
                var offset by remember(page) { mutableStateOf(Offset.Zero) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTapGestures(
                                onDoubleTap = {
                                    scale = if (scale > 1.2f) 1f else 2.2f
                                    offset = Offset.Zero
                                }
                            )
                        }
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                                scale = newScale
                                offset = if (newScale > 1f) offset + pan else Offset.Zero
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        placeholder = painterResource(R.drawable.img_hero_banner),
                        error = painterResource(R.drawable.img_hero_banner),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }
            }

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val current = items[pagerState.currentPage]
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = current.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Bottom action bar: Favourite, Share, Download
            val currentItem = items[pagerState.currentPage]
            val isFav = currentItem.id in favourites
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DeepForestGreen.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, RichGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onToggleFav(currentItem.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Toggle Favourite",
                            tint = if (isFav) Color(0xFFFF6B6B) else Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                shareGalleryImage(context, currentItem, onShowMessage)
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share Wallpaper", tint = SoftGold)
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                downloadGalleryImage(context, currentItem, onShowMessage)
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Download Wallpaper", tint = Color.White)
                    }
                }
            }
        }
    }
}

private suspend fun fetchBitmapForGallery(context: Context, imageUrl: String): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val loader = ImageLoader(context)
        val req = ImageRequest.Builder(context)
            .data(imageUrl)
            .allowHardware(false)
            .build()
        val result = loader.execute(req) as? SuccessResult
        (result?.drawable as? BitmapDrawable)?.bitmap
    }.getOrNull()
}

private suspend fun shareGalleryImage(
    context: Context,
    item: GalleryItem,
    onShowMessage: (String) -> Unit
) {
    val bmp = fetchBitmapForGallery(context, item.imageUrl)
    if (bmp != null) {
        val uri = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "shared_gallery").apply { mkdirs() }
            val file = File(dir, "masjid_wallpaper_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "${item.title} — Masjid-e-Ahlebaith")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Islamic Wallpaper"))
    } else {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${item.title}\n${item.imageUrl}")
        }
        context.startActivity(Intent.createChooser(intent, "Share Wallpaper Link"))
        onShowMessage("Shared wallpaper link")
    }
}

private suspend fun downloadGalleryImage(
    context: Context,
    item: GalleryItem,
    onShowMessage: (String) -> Unit
) {
    val bmp = fetchBitmapForGallery(context, item.imageUrl)
    if (bmp == null) {
        onShowMessage("Unable to download image. Check internet connection.")
        return
    }
    val saved = withContext(Dispatchers.IO) {
        runCatching {
            val filename = "Masjid_${item.title.replace(Regex("[^a-zA-Z0-9]"), "_").take(24)}_${System.currentTimeMillis()}.jpg"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MasjidAhlebaith")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
            resolver.openOutputStream(uri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }
    onShowMessage(if (saved) "Saved to Pictures/MasjidAhlebaith" else "Could not save image on this device")
}
