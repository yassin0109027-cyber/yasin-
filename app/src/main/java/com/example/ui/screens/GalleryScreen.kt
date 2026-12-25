package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.GalleryCategoryId
import com.example.data.GalleryCommentRecord
import com.example.data.GalleryItem
import com.example.data.GalleryLikeRecord
import com.example.data.GalleryRatingRecord
import com.example.data.GalleryViewRecord
import com.example.data.SalonCatalog
import com.example.data.UserProfile
import com.example.ui.components.GalleryEngagementSheet
import com.example.ui.components.PublishStatusSheet
import com.example.ui.components.SalonAsyncImage
import com.example.ui.components.TikTokGalleryFeed
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.ui.theme.MajdRoseDeep
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import java.io.File
import java.util.Locale

private data class EngagementSheetRequest(
    val item: GalleryItem,
    val initialTab: Int, // 0 = comments, 1 = likes, 2 = views
)

@Composable
fun GalleryScreen(
    currentUser: UserProfile,
    selectedCategory: GalleryCategoryId,
    customItems: List<GalleryItem>,
    allLikes: List<GalleryLikeRecord>,
    allViews: List<GalleryViewRecord>,
    allComments: List<GalleryCommentRecord>,
    allRatings: List<GalleryRatingRecord>,
    mediaOverrides: Map<String, String> = emptyMap(),
    onSelectCategory: (GalleryCategoryId) -> Unit,
    onToggleLike: (String) -> Unit,
    onRecordView: (String) -> Unit,
    onAddComment: (itemId: String, text: String) -> Unit,
    onDeleteComment: (commentId: String) -> Unit,
    onRateItem: (itemId: String, stars: Int) -> Unit,
    onPublishStatus: (
        titleAr: String,
        caption: String,
        category: GalleryCategoryId,
        specialistName: String,
        mediaPath: String,
        isVideo: Boolean,
    ) -> Unit,
    onDownloadItem: (GalleryItem) -> Unit,
    onDeleteCustomStatus: (GalleryItem) -> Unit,
    onBookService: (String) -> Unit,
    onAskWhatsApp: (String) -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    // Default to immersive TikTok-style vertical swipe feed!
    var isTikTokMode by remember { mutableStateOf(true) }
    var engagementSheet by remember { mutableStateOf<EngagementSheetRequest?>(null) }
    var showPublishSheet by remember { mutableStateOf(false) }

    val combinedItems = remember(customItems, selectedCategory, mediaOverrides) {
        val overriddenCatalog = SalonCatalog.galleryItems.map { item ->
            val customPath = mediaOverrides["gal_${item.id}"].orEmpty()
            if (customPath.isNotBlank()) item.copy(localImagePath = customPath) else item
        }
        val all = customItems + overriddenCatalog
        if (selectedCategory == GalleryCategoryId.ALL) all
        else all.filter { it.category == selectedCategory }
    }

    val likesByItem = remember(allLikes) { allLikes.groupBy { it.itemId } }
    val viewsByItem = remember(allViews) { allViews.groupBy { it.itemId } }
    val commentsByItem = remember(allComments) { allComments.groupBy { it.itemId } }
    val ratingsByItem = remember(allRatings) { allRatings.groupBy { it.itemId } }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isTikTokMode) {
            TikTokGalleryFeed(
                items = combinedItems,
                currentUser = currentUser,
                likesByItem = likesByItem,
                viewsByItem = viewsByItem,
                commentsByItem = commentsByItem,
                ratingsByItem = ratingsByItem,
                onRecordView = onRecordView,
                onToggleLike = onToggleLike,
                onOpenComments = { engagementSheet = EngagementSheetRequest(it, 0) },
                onOpenLikes = { engagementSheet = EngagementSheetRequest(it, 1) },
                onOpenViews = { engagementSheet = EngagementSheetRequest(it, 2) },
                onRateItem = onRateItem,
                onDownloadItem = onDownloadItem,
                onBookService = onBookService,
                onAskWhatsApp = onAskWhatsApp,
                onDeleteCustomStatus = onDeleteCustomStatus,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp)
                    .padding(top = 66.dp),
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(combinedItems, key = { it.id }) { item ->
                        val itemLikes = likesByItem[item.id].orEmpty()
                        val itemViews = viewsByItem[item.id].orEmpty()
                        val itemComments = commentsByItem[item.id].orEmpty()
                        val itemRatings = ratingsByItem[item.id].orEmpty()
                        val avgRating = if (itemRatings.isNotEmpty()) itemRatings.map { it.stars }.average() else 0.0
                        val isLikedByMe = itemLikes.any { it.userKey == currentUser.engagementUserKey }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MajdHairline),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onRecordView(item.id)
                                    isTikTokMode = true
                                }
                                .testTag("gallery_item_${item.id}"),
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.9f),
                                ) {
                                    val file = remember(item.localImagePath) {
                                        item.localImagePath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                                    }
                                    if (item.isVideo && file != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFF1F1A17)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                Icons.Rounded.PlayArrow,
                                                contentDescription = "فيديو",
                                                tint = MajdGoldPrimary,
                                                modifier = Modifier.size(46.dp),
                                            )
                                        }
                                    } else if (file != null) {
                                        AsyncImage(
                                            model = file,
                                            contentDescription = item.titleAr,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        SalonAsyncImage(
                                            drawableRes = item.imageRes,
                                            contentDescription = item.titleAr,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(42.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA2D2520))))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .background(Color(0xCCFFFFFF))
                                            .clickable { onToggleLike(item.id) }
                                            .padding(6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (isLikedByMe) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "إعجاب",
                                            tint = if (isLikedByMe) MajdRoseDeep else MajdInkPrimary,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                    if (avgRating > 0.0) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xCC2D2520),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(6.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(Icons.Rounded.Star, contentDescription = null, tint = MajdGoldPrimary, modifier = Modifier.size(11.dp))
                                                Spacer(Modifier.width(2.dp))
                                                Text(String.format(Locale.US, "%.1f", avgRating), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                            }
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        item.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MajdInkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MajdGoldPrimary, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text(item.specialistName, style = MaterialTheme.typography.bodySmall, color = MajdInkSecondary, maxLines = 1)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        GridMiniCount(Icons.Outlined.ChatBubbleOutline, itemComments.size, MajdInkPrimary) {
                                            engagementSheet = EngagementSheetRequest(item, 0)
                                        }
                                        GridMiniCount(Icons.Rounded.Favorite, itemLikes.size, MajdRoseDeep) {
                                            engagementSheet = EngagementSheetRequest(item, 1)
                                        }
                                        GridMiniCount(Icons.Rounded.Visibility, itemViews.size, MajdGoldDeep) {
                                            engagementSheet = EngagementSheetRequest(item, 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Floating Bar (Mode Switcher + Category Chips + Record/Upload "+" Button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Switch TikTok / Grid
            Surface(
                shape = CircleShape,
                color = if (isTikTokMode) Color(0x99000000) else Color.White,
                border = BorderStroke(1.dp, if (isTikTokMode) Color.White.copy(alpha = 0.35f) else MajdHairline),
                modifier = Modifier
                    .size(44.dp)
                    .clickable { isTikTokMode = !isTikTokMode }
                    .testTag("gallery_mode_toggle_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isTikTokMode) Icons.Rounded.GridView else Icons.Rounded.SwipeVertical,
                        contentDescription = if (isTikTokMode) "عرض الشبكة" else "عرض تيك توك",
                        tint = if (isTikTokMode) Color.White else MajdInkPrimary,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            // Scrollable Category Filter Chips
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(GalleryCategoryId.entries, key = { it.name }) { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = {
                            Text(
                                cat.titleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    selected -> Color.White
                                    isTikTokMode -> Color.White
                                    else -> MajdInkPrimary
                                },
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MajdGoldPrimary,
                            containerColor = if (isTikTokMode) Color(0x66000000) else Color.White,
                        ),
                        modifier = Modifier.testTag("gallery_chip_${cat.name.lowercase()}"),
                    )
                }
            }

            // "+" Button to Record Video / Photo / Upload Status
            Surface(
                shape = CircleShape,
                color = MajdGoldPrimary,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(44.dp)
                    .clickable { showPublishSheet = true }
                    .testTag("gallery_publish_status_fab"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = if (isEn) "Record or upload status" else "تسجيل وتنزيل حالة",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }

    engagementSheet?.let { req ->
        GalleryEngagementSheet(
            itemTitle = req.item.titleAr,
            currentUser = currentUser,
            comments = commentsByItem[req.item.id].orEmpty(),
            likes = likesByItem[req.item.id].orEmpty(),
            views = viewsByItem[req.item.id].orEmpty(),
            initialTab = req.initialTab,
            onAddComment = { text -> onAddComment(req.item.id, text) },
            onDeleteComment = onDeleteComment,
            onDismiss = { engagementSheet = null },
        )
    }

    if (showPublishSheet) {
        PublishStatusSheet(
            defaultSpecialistName = currentUser.displayName.ifBlank { "فريق شام المجد" },
            onPublish = { title, caption, cat, spec, mediaPath, isVideo ->
                onPublishStatus(title, caption, cat, spec, mediaPath, isVideo)
                showPublishSheet = false
            },
            onDismiss = { showPublishSheet = false },
        )
    }
}

@Composable
private fun GridMiniCount(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 3.dp, vertical = 2.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(2.dp))
        Text("$count", style = MaterialTheme.typography.labelSmall, color = MajdInkPrimary, fontWeight = FontWeight.SemiBold)
    }
}
