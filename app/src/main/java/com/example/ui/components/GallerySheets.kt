package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.GalleryCategoryId
import com.example.data.GalleryCommentRecord
import com.example.data.GalleryLikeRecord
import com.example.data.GalleryViewRecord
import com.example.data.UserProfile
import com.example.ui.theme.MajdBlushAccent
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdError
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.ui.theme.MajdRoseDeep
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import com.example.util.ProfileImageHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryEngagementSheet(
    itemTitle: String,
    currentUser: UserProfile,
    comments: List<GalleryCommentRecord>,
    likes: List<GalleryLikeRecord>,
    views: List<GalleryViewRecord>,
    initialTab: Int, // 0 = comments, 1 = likes, 2 = views
    onAddComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var commentDraft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = itemTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MajdInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isEn) "Comments, likes & viewer log" else "التعليقات ومن سجل إعجابه ومن شاهد",
                        style = MaterialTheme.typography.bodySmall,
                        color = MajdInkSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color.Transparent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = MajdGoldPrimary,
                    )
                },
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = {
                        Text(
                            if (isEn) "Comments (${comments.size})" else "التعليقات (${comments.size})",
                            color = if (activeTab == 0) MajdGoldDeep else MajdInkSecondary,
                            fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("engagement_tab_comments"),
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = {
                        Text(
                            if (isEn) "Likes (${likes.size})" else "الإعجابات (${likes.size})",
                            color = if (activeTab == 1) MajdRoseDeep else MajdInkSecondary,
                            fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("engagement_tab_likes"),
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = {
                        Text(
                            if (isEn) "Views (${views.size})" else "من شاهد (${views.size})",
                            color = if (activeTab == 2) MajdGoldDeep else MajdInkSecondary,
                            fontWeight = if (activeTab == 2) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("engagement_tab_views"),
                )
            }

            Spacer(Modifier.height(12.dp))

            when (activeTab) {
                0 -> {
                    if (comments.isEmpty()) {
                        EmptyEngagementBox(
                            icon = Icons.Outlined.ChatBubbleOutline,
                            title = if (isEn) "No comments yet" else "لا توجد تعليقات أو آراء بعد",
                            subtitle = if (isEn) "Share your opinion about this look below." else "شاركينا رأيك في هذه الإطلالة في الأسفل.",
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.heightIn(max = 280.dp),
                        ) {
                            items(comments, key = { it.id }) { comment ->
                                CommentRow(
                                    comment = comment,
                                    canDelete = comment.userKey == currentUser.engagementUserKey,
                                    onDelete = { onDeleteComment(comment.id) },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it.take(400) },
                            placeholder = {
                                Text(if (isEn) "Write your opinion..." else "اكتبي رأيك أو تعليقك...")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MajdGoldPrimary,
                                unfocusedBorderColor = MajdHairline,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gallery_comment_input"),
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (commentDraft.isNotBlank()) MajdGoldPrimary else MajdHairline,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(enabled = commentDraft.isNotBlank()) {
                                    onAddComment(commentDraft)
                                    commentDraft = ""
                                }
                                .testTag("gallery_comment_send_btn"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = if (isEn) "Send" else "إرسال",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                1 -> {
                    if (likes.isEmpty()) {
                        EmptyEngagementBox(
                            icon = Icons.Outlined.FavoriteBorder,
                            title = if (isEn) "No likes yet" else "لم يسجل أحد إعجابه بعد",
                            subtitle = if (isEn) "Tap the heart icon to add your like." else "اضغطي على زر الإعجاب لإضافة اسمك في القائمة.",
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.heightIn(max = 360.dp),
                        ) {
                            items(likes, key = { "${it.itemId}_${it.userKey}" }) { rec ->
                                EngagementPersonRow(
                                    name = rec.userName,
                                    phone = rec.userPhone,
                                    avatarPath = rec.userAvatarPath,
                                    timestampMillis = rec.likedAtMillis,
                                    trailingBadge = if (isEn) "Liked" else "أعجبها",
                                    badgeColor = MajdRoseDeep,
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (views.isEmpty()) {
                        EmptyEngagementBox(
                            icon = Icons.Rounded.Visibility,
                            title = if (isEn) "No views yet" else "لا توجد مشاهدات مسجلة بعد",
                            subtitle = if (isEn) "Open any photo to record a view." else "افتحي أي صورة في المعرض لتسجيل المشاهدة تلقائياً.",
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.heightIn(max = 360.dp),
                        ) {
                            items(views, key = { "${it.itemId}_${it.userKey}" }) { rec ->
                                val countLabel = if (isEn) {
                                    "${rec.viewCount} view${if (rec.viewCount > 1) "s" else ""}"
                                } else {
                                    if (rec.viewCount <= 1L) "مشاهدة واحدة" else "${rec.viewCount} مشاهدات"
                                }
                                EngagementPersonRow(
                                    name = rec.userName,
                                    phone = rec.userPhone,
                                    avatarPath = rec.userAvatarPath,
                                    timestampMillis = rec.lastViewedAtMillis,
                                    trailingBadge = countLabel,
                                    badgeColor = MajdGoldDeep,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishStatusSheet(
    defaultSpecialistName: String,
    onPublish: (
        titleAr: String,
        caption: String,
        category: GalleryCategoryId,
        specialistName: String,
        mediaPath: String,
        isVideo: Boolean,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var specialist by remember(defaultSpecialistName) { mutableStateOf(defaultSpecialistName) }
    var selectedCategory by remember { mutableStateOf(GalleryCategoryId.HIJAB) }
    var mediaPath by remember { mutableStateOf("") }
    var isVideo by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var pendingCaptureIsVideo by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val saved = ProfileImageHelper.copyGalleryMediaToInternalStorage(context, uri)
            if (saved != null) {
                mediaPath = saved.first
                isVideo = saved.second
                errorMsg = null
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCaptureFile?.takeIf { it.exists() }?.let { file ->
                mediaPath = file.absolutePath
                isVideo = false
                errorMsg = null
            }
        }
    }

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success) {
            pendingCaptureFile?.takeIf { it.exists() }?.let { file ->
                mediaPath = file.absolutePath
                isVideo = true
                errorMsg = null
            }
        }
    }

    val launchCameraCapture: (Boolean) -> Unit = { wantVideo ->
        val pair = ProfileImageHelper.createCaptureFileAndUri(context, wantVideo)
        if (pair != null) {
            pendingCaptureFile = pair.first
            pendingCaptureIsVideo = wantVideo
            if (wantVideo) captureVideoLauncher.launch(pair.second)
            else takePictureLauncher.launch(pair.second)
        } else {
            errorMsg = if (isEn) "Unable to open camera right now" else "تعذّر تجهيز الكاميرا حالياً"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture(pendingCaptureIsVideo)
        } else {
            errorMsg = if (isEn) "Camera permission is required to record" else "يرجى السماح بصلاحية الكاميرا للتصوير أو تسجيل الفيديو"
        }
    }

    val requestCameraAction: (Boolean) -> Unit = { wantVideo ->
        pendingCaptureIsVideo = wantVideo
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) launchCameraCapture(wantVideo)
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        if (isEn) "Post / Record Reel Status" else "تسجيل وتنزيل حالة بالمعرض",
                        style = MaterialTheme.typography.titleLarge,
                        color = MajdInkPrimary,
                    )
                    Text(
                        if (isEn) "Upload photo/video or record live like TikTok" else "اختاري صورة أو فيديو، أو صوّري مباشرة بالكاميرا",
                        style = MaterialTheme.typography.bodySmall,
                        color = MajdInkSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            // Pick Image or Video Preview Area
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MajdChampagneContainer,
                border = BorderStroke(1.2.dp, MajdGoldPrimary.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.55f)
                    .clickable {
                        mediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    }
                    .testTag("publish_status_pick_image"),
            ) {
                val file = remember(mediaPath) {
                    mediaPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                }
                if (file != null && !isVideo) {
                    AsyncImage(
                        model = file,
                        contentDescription = "صورة الحالة المختارة",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else if (file != null && isVideo) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.background(Color(0xFF1E1916)),
                    ) {
                        Icon(
                            Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = MajdGoldPrimary,
                            modifier = Modifier.size(46.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (isEn) "Video ready to publish" else "تم اختيار الفيديو وهو جاهز للنشر",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = MajdGoldDeep,
                            modifier = Modifier.size(42.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (isEn) "Tap to pick Photo or Video" else "اضغطي لاختيار صورة أو فيديو من جهازك",
                            style = MaterialTheme.typography.titleSmall,
                            color = MajdInkPrimary,
                        )
                    }
                }
            }

            // Record Video / Take Photo Camera Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { requestCameraAction(true) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MajdRoseDeep),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("record_video_button"),
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = MajdRoseDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isEn) "Record Video" else "تسجيل فيديو", color = MajdRoseDeep, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { requestCameraAction(false) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MajdGoldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("capture_photo_button"),
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = MajdGoldDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isEn) "Take Photo" else "التقاط صورة", color = MajdGoldDeep, style = MaterialTheme.typography.labelMedium)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it.take(80)
                    errorMsg = null
                },
                label = { Text(if (isEn) "Status Title" else "عنوان الحالة أو الإطلالة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("publish_status_title_input"),
            )

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(300) },
                label = { Text(if (isEn) "Description / Note (optional)" else "وصف أو رأي مختصر (اختياري)") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = specialist,
                onValueChange = { specialist = it.take(60) },
                label = { Text(if (isEn) "Specialist Name" else "اسم الأخصائية / المنفذة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                if (isEn) "Category" else "القسم",
                style = MaterialTheme.typography.labelLarge,
                color = MajdInkPrimary,
            )
            val cats = GalleryCategoryId.entries.filter { it != GalleryCategoryId.ALL }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cats, key = { it.name }) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.titleAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MajdGoldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            errorMsg?.let { msg ->
                Text(msg, color = MajdError, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (mediaPath.isBlank()) {
                        errorMsg = if (isEn) "Please select or record a photo/video first" else "يرجى اختيار أو تصوير صورة أو فيديو أولاً"
                        return@Button
                    }
                    if (title.trim().length < 2) {
                        errorMsg = if (isEn) "Please enter a title" else "يرجى إدخال عنوان للحالة"
                        return@Button
                    }
                    onPublish(title.trim(), caption.trim(), selectedCategory, specialist.trim(), mediaPath, isVideo)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_status_submit_button"),
            ) {
                Text(
                    if (isEn) "Publish to Gallery Feed" else "نشر الحالة في المعرض",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun CommentRow(
    comment: GalleryCommentRecord,
    canDelete: Boolean,
    onDelete: () -> Unit,
) {
    val timeLabel = remember(comment.createdAtMillis) {
        SimpleDateFormat("dd/MM • HH:mm", Locale.getDefault()).format(Date(comment.createdAtMillis))
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MajdHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            AvatarBubble(name = comment.userName, avatarPath = comment.userAvatarPath)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = comment.userName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MajdInkPrimary,
                    )
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MajdInkSecondary,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = comment.commentText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MajdInkPrimary,
                )
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف التعليق",
                        tint = MajdInkSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EngagementPersonRow(
    name: String,
    phone: String,
    avatarPath: String,
    timestampMillis: Long,
    trailingBadge: String,
    badgeColor: Color,
) {
    val timeLabel = remember(timestampMillis) {
        SimpleDateFormat("dd/MM • HH:mm", Locale.getDefault()).format(Date(timestampMillis))
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MajdHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarBubble(name = name, avatarPath = avatarPath)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MajdInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (phone.isNotBlank()) {
                        Icon(
                            Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = MajdInkSecondary,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MajdInkSecondary,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeColor.copy(alpha = 0.12f),
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun AvatarBubble(name: String, avatarPath: String) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MajdChampagneContainer),
        contentAlignment = Alignment.Center,
    ) {
        val avatarFile = remember(avatarPath) {
            avatarPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
        }
        if (avatarFile != null) {
            AsyncImage(
                model = avatarFile,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Text(
                text = name.trim().take(1).ifBlank { "ع" },
                style = MaterialTheme.typography.titleMedium,
                color = MajdGoldDeep,
            )
        }
    }
}

@Composable
private fun EmptyEngagementBox(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MajdBlushAccent.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = MajdGoldPrimary, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = MajdInkPrimary)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MajdInkSecondary)
        }
    }
}
