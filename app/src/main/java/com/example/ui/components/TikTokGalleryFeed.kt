package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.GalleryCommentRecord
import com.example.data.GalleryItem
import com.example.data.GalleryLikeRecord
import com.example.data.GalleryRatingRecord
import com.example.data.GalleryViewRecord
import com.example.data.UserProfile
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.ui.theme.MajdRoseDeep
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import java.io.File
import java.util.Locale

private val TikTokWhatsAppGreen = Color(0xFF1F8A5B)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TikTokGalleryFeed(
    items: List<GalleryItem>,
    currentUser: UserProfile,
    likesByItem: Map<String, List<GalleryLikeRecord>>,
    viewsByItem: Map<String, List<GalleryViewRecord>>,
    commentsByItem: Map<String, List<GalleryCommentRecord>>,
    ratingsByItem: Map<String, List<GalleryRatingRecord>>,
    onRecordView: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenComments: (GalleryItem) -> Unit,
    onOpenLikes: (GalleryItem) -> Unit,
    onOpenViews: (GalleryItem) -> Unit,
    onRateItem: (itemId: String, stars: Int) -> Unit,
    onDownloadItem: (GalleryItem) -> Unit,
    onBookService: (String) -> Unit,
    onAskWhatsApp: (String) -> Unit,
    onDeleteCustomStatus: (GalleryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    if (items.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF161311)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (isEn) "No looks in this category yet" else "لا توجد حالات في هذا القسم بعد",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { items.size })
    var ratingDialogItem by remember { mutableStateOf<GalleryItem?>(null) }

    // Automatically record a real view whenever a TikTok page becomes active
    LaunchedEffect(pagerState, items) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { pageIdx ->
                items.getOrNull(pageIdx)?.let { activeItem ->
                    onRecordView(activeItem.id)
                }
            }
    }

    VerticalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF12100E))
            .testTag("tiktok_gallery_pager"),
    ) { pageIndex ->
        val item = items[pageIndex]
        val isActivePage = pagerState.currentPage == pageIndex
        val itemLikes = likesByItem[item.id].orEmpty()
        val itemViews = viewsByItem[item.id].orEmpty()
        val itemComments = commentsByItem[item.id].orEmpty()
        val itemRatings = ratingsByItem[item.id].orEmpty()
        val isLikedByMe = itemLikes.any { it.userKey == currentUser.engagementUserKey }
        val avgRating = if (itemRatings.isNotEmpty()) itemRatings.map { it.stars }.average() else 0.0
        val approvalPercent = when {
            itemRatings.isNotEmpty() -> ((avgRating / 5.0) * 100).toInt().coerceIn(0, 100)
            itemViews.isNotEmpty() -> ((itemLikes.size.toDouble() / itemViews.size.toDouble()) * 100).toInt().coerceIn(0, 100)
            else -> 0
        }

        var showHeartBurst by remember { mutableStateOf(false) }
        var videoPaused by remember { mutableStateOf(false) }

        LaunchedEffect(showHeartBurst) {
            if (showHeartBurst) {
                delay(650)
                showHeartBurst = false
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(item.id, isLikedByMe) {
                    detectTapGestures(
                        onTap = {
                            if (item.isVideo) {
                                videoPaused = !videoPaused
                            }
                        },
                        onDoubleTap = {
                            showHeartBurst = true
                            if (!isLikedByMe) onToggleLike(item.id)
                        },
                    )
                },
        ) {
            // 1. Full-bleed Photo or Looping Video Background
            if (item.isVideo && item.localImagePath.isNotBlank()) {
                val videoFile = remember(item.localImagePath) { File(item.localImagePath) }
                if (videoFile.exists()) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.fromFile(videoFile))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    if (isActivePage && !videoPaused) {
                                        start()
                                    }
                                }
                            }
                        },
                        update = { vv ->
                            if (isActivePage && !videoPaused) {
                                if (!vv.isPlaying) vv.start()
                            } else {
                                if (vv.isPlaying) vv.pause()
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                val localFile = remember(item.localImagePath) {
                    item.localImagePath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                }
                if (localFile != null) {
                    AsyncImage(
                        model = localFile,
                        contentDescription = item.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    SalonAsyncImage(
                        drawableRes = item.imageRes,
                        contentDescription = item.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // 2. Top & Bottom Cinematic Gradient Scrims
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x99000000), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xBB16110D), Color(0xEE120E0B))
                        )
                    )
            )

            // Video Play/Pause Indicator when tapped
            if (item.isVideo && videoPaused) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x88000000),
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "تشغيل",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
            }

            // Double-Tap Heart Burst Animation
            AnimatedVisibility(
                visible = showHeartBurst,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = MajdRoseDeep.copy(alpha = 0.92f),
                    modifier = Modifier.size(106.dp),
                )
            }

            // 3. TikTok Side Floating Action Rail
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Author / Specialist Avatar
                Surface(
                    shape = CircleShape,
                    color = MajdGoldPrimary,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = item.specialistName.replace("أ.", "").trim().take(1).ifBlank { "ش" },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                    }
                }

                // Like Button + Count
                TikTokRailAction(
                    icon = if (isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = "${itemLikes.size}",
                    tint = if (isLikedByMe) MajdRoseDeep else Color.White,
                    testTag = "tiktok_like_${item.id}",
                    onClick = { onToggleLike(item.id) },
                )

                // Comments Button + Count
                TikTokRailAction(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    label = "${itemComments.size}",
                    tint = Color.White,
                    testTag = "tiktok_comments_${item.id}",
                    onClick = { onOpenComments(item) },
                )

                // Star Rating Button + Avg
                TikTokRailAction(
                    icon = Icons.Rounded.Star,
                    label = if (avgRating > 0.0) String.format(Locale.US, "%.1f", avgRating) else if (isEn) "Rate" else "تقييم",
                    tint = MajdGoldPrimary,
                    testTag = "tiktok_rate_${item.id}",
                    onClick = { ratingDialogItem = item },
                )

                // Viewers ("من شاهد") Button + Count
                TikTokRailAction(
                    icon = Icons.Rounded.Visibility,
                    label = "${itemViews.size}",
                    tint = Color.White,
                    testTag = "tiktok_views_${item.id}",
                    onClick = { onOpenViews(item) },
                )

                // Download ("تنزيل") to Device Gallery
                TikTokRailAction(
                    icon = Icons.Rounded.Download,
                    label = if (isEn) "Save" else "تنزيل",
                    tint = Color.White,
                    testTag = "tiktok_download_${item.id}",
                    onClick = { onDownloadItem(item) },
                )

                // Direct WhatsApp Inquiry
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(TikTokWhatsAppGreen)
                        .clickable {
                            onAskWhatsApp("مرحباً صالون شام المجد، أود الاستفسار عن إطلالة: ${item.titleAr} (${item.specialistName})")
                        }
                        .testTag("tiktok_whatsapp_${item.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "واتساب",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp),
                    )
                }

                if (item.isCustomStatus) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .clickable { onDeleteCustomStatus(item) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف الحالة",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            // 4. Bottom-Start Caption, Satisfaction Meter, & Book Button
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 82.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "@${item.specialistName}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MajdGoldPrimary.copy(alpha = 0.85f),
                    ) {
                        Text(
                            text = if (item.isVideo) {
                                if (isEn) "Video" else "فيديو"
                            } else if (item.isCustomStatus) {
                                if (isEn) "New Status" else "حالة جديدة"
                            } else item.category.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = item.titleAr,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (item.caption.isNotBlank()) {
                    Text(
                        text = item.caption,
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Tappable "مدى الإعجاب ومن سجل إعجابه" bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenLikes(item) }
                        .padding(vertical = 2.dp),
                ) {
                    Text(
                        text = if (isEn) "Approval $approvalPercent%" else "مدى الإعجاب $approvalPercent%",
                        color = MajdGoldPrimary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                    LinearProgressIndicator(
                        progress = { approvalPercent / 100f },
                        color = MajdRoseDeep,
                        trackColor = Color.White.copy(alpha = 0.28f),
                        modifier = Modifier
                            .width(86.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onBookService(item.linkedServiceId) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("tiktok_book_${item.id}"),
                    ) {
                        Text(
                            text = if (isEn) "Book Look" else "احجزي الإطلالة",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (item.isVideo && !videoPaused) Icons.Rounded.Pause else Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = if (isEn) "Sham Al Majd" else "صالون شام المجد",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    }
                }
            }
        }
    }

    // Quick 1-5 Star Rating Dialog right over TikTok feed
    ratingDialogItem?.let { item ->
        val myStars = ratingsByItem[item.id]
            .orEmpty()
            .firstOrNull { it.userKey == currentUser.engagementUserKey }
            ?.stars ?: 0
        AlertDialog(
            onDismissRequest = { ratingDialogItem = null },
            title = {
                Text(
                    if (isEn) "Rate this look" else "تقييم الإطلالة",
                    color = MajdInkPrimary,
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        item.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        color = MajdInkSecondary,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            val filled = star <= myStars
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        onRateItem(item.id, star)
                                        ratingDialogItem = null
                                    }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star نجوم",
                                    tint = if (filled) MajdGoldPrimary else MajdInkSecondary,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { ratingDialogItem = null }) {
                    Text(if (isEn) "Close" else "إغلاق")
                }
            },
        )
    }
}

@Composable
private fun TikTokRailAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(30.dp),
        )
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
