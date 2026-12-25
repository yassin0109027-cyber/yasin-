package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.audio.AudioPlaybackState
import com.example.data.MusicTrack
import com.example.data.SalonCatalog
import com.example.data.SalonNotification
import com.example.data.SalonService
import com.example.data.ServiceCategoryId
import com.example.data.ServicePriceOverride
import com.example.ui.MainTab
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import java.io.File

@Composable
fun SalonAsyncImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    localImagePath: String = "",
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val localFile = androidx.compose.runtime.remember(localImagePath) {
        localImagePath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }
    AsyncImage(
        model = localFile ?: drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun MajdBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = MajdHairline, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
                MainTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val label = if (isEn) {
                        when (tab) {
                            MainTab.HOME -> "Home"
                            MainTab.BOOKINGS -> "Bookings"
                            MainTab.GALLERY -> "Gallery"
                            MainTab.ACCOUNT -> "Account"
                        }
                    } else tab.labelAr
                    val icon = when (tab) {
                        MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                        MainTab.BOOKINGS -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                        MainTab.GALLERY -> if (selected) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary
                        MainTab.ACCOUNT -> if (selected) Icons.Rounded.AccountCircle else Icons.Outlined.AccountCircle
                    }
                    val contentColor = if (selected) MajdGoldPrimary else MajdInkSecondary
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag("nav_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = contentColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryServicesSheet(
    categoryId: ServiceCategoryId,
    selectedServiceIds: List<String>,
    priceOverrides: Map<String, ServicePriceOverride>,
    mediaOverrides: Map<String, String> = emptyMap(),
    onToggleService: (String) -> Unit,
    onProceedToBooking: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val category = SalonCatalog.categories.first { it.id == categoryId }
    val services = SalonCatalog.servicesForCategory(categoryId).map { base ->
        val ov = priceOverrides[base.id]
        if (ov != null) {
            base.copy(
                priceSar = ov.priceSar,
                bridalDiscountPercent = ov.discountPercent,
                ownerCustomized = true,
            )
        } else base
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                        text = category.titleAr,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MajdInkPrimary,
                    )
                    Text(
                        text = category.subtitleAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MajdInkSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = MajdInkSecondary)
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.heightIn(max = 420.dp),
            ) {
                items(services, key = { it.id }) { service ->
                    val isSelected = selectedServiceIds.contains(service.id)
                    ServiceListRowCard(
                        service = service,
                        selected = isSelected,
                        customImagePath = mediaOverrides["svc_${service.id}"].orEmpty(),
                        onAction = { onToggleService(service.id) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onProceedToBooking,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_proceed_booking_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
            ) {
                val count = selectedServiceIds.size
                val label = if (count > 0) {
                    "متابعة الحجز ($count خدمة مختارة)"
                } else {
                    "اختاري خدمة للمتابعة"
                }
                Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

@Composable
fun ServiceListRowCard(
    service: SalonService,
    selected: Boolean,
    customImagePath: String = "",
    onAction: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAction() }
            .testTag("service_row_${service.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MajdGoldPrimary else MajdHairline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SalonAsyncImage(
                drawableRes = service.imageRes,
                localImagePath = customImagePath,
                contentDescription = service.nameAr,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MajdInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = service.descriptionAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MajdInkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "${service.priceSar} ر.س",
                        style = MaterialTheme.typography.labelLarge,
                        color = MajdGoldPrimary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MajdInkSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = SalonCatalog.formatArabicDuration(service.durationMinutes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MajdGoldPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${service.rating}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkPrimary,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (selected) MajdGoldPrimary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (selected) "مضافة" else "إضافة",
                    tint = if (selected) Color.White else MajdInkPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<SalonNotification>,
    onMarkRead: (SalonNotification) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MajdGoldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("الإشعارات ومواعيد الجلسات", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Spacer(Modifier.height(12.dp))

            if (notifications.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MajdHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MajdGoldPrimary,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("لا توجد إشعارات حالياً", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "ستصلك تفاصيل مواعيدك ونقاط الولاء هنا تلقائياً.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 420.dp),
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMarkRead(notif) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (notif.readFlag) MaterialTheme.colorScheme.surface else MajdChampagneContainer,
                            border = BorderStroke(1.dp, if (notif.readFlag) MajdHairline else MajdGoldPrimary),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = if (notif.readFlag) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (notif.readFlag) MajdInkSecondary else MajdGoldPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MajdInkPrimary,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        notif.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MajdInkSecondary,
                                    )
                                    if (notif.scheduledLabel.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            notif.scheduledLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MajdGoldPrimary,
                                        )
                                    }
                                }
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
fun MusicPlayerSheet(
    audioState: AudioPlaybackState,
    tracks: List<MusicTrack>,
    onToggleAmbient: () -> Unit,
    onPlayTrack: (MusicTrack) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onVolumeChangeFinished: (Float) -> Unit,
    onAddMusicClick: () -> Unit,
    onDeleteTrack: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = MajdGoldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("موسيقى الصالون والاسترخاء", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Text(
                "أضيفي مقاطعك الموسيقية المفضلة من جهازك لتعمل أثناء تصفحك وجلساتك، أو استمتعي بنغمات السبا الهادئة.",
                style = MaterialTheme.typography.bodySmall,
                color = MajdInkSecondary,
            )

            Spacer(Modifier.height(14.dp))

            // Built-in ambient spa soundscape card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MajdChampagneContainer,
                border = BorderStroke(1.dp, MajdGoldPrimary),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MajdGoldPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (audioState.playing) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audioState.activeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MajdInkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = audioState.activeArtist,
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                            )
                        }
                        IconButton(
                            onClick = onToggleAmbient,
                            modifier = Modifier.testTag("music_toggle_ambient_button"),
                        ) {
                            Icon(
                                imageVector = if (audioState.playing && audioState.ambientMode) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (audioState.playing && audioState.ambientMode) "إيقاف" else "تشغيل",
                                tint = MajdGoldPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("الصوت", style = MaterialTheme.typography.labelSmall, color = MajdInkSecondary)
                        Spacer(Modifier.width(10.dp))
                        Slider(
                            value = audioState.volume,
                            onValueChange = onVolumeChange,
                            onValueChangeFinished = { onVolumeChangeFinished(audioState.volume) },
                            colors = SliderDefaults.colors(
                                thumbColor = MajdGoldPrimary,
                                activeTrackColor = MajdGoldPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    audioState.statusMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = onAddMusicClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_local_music_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, MajdGoldPrimary),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = MajdGoldPrimary)
                Spacer(Modifier.width(6.dp))
                Text("إضافة موسيقى من جهازي", color = MajdInkPrimary, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(12.dp))

            if (tracks.isEmpty()) {
                Text(
                    "قائمتك الخاصة فارغة حالياً. اضغطي على الزر أعلاه لإضافة مقاطعك الصوتية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MajdInkSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 220.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(tracks, key = { it.id }) { track ->
                        val isActive = audioState.playing && audioState.activeTrackId == track.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isActive) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isActive) MajdGoldPrimary else MajdHairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayTrack(track) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isActive) "إيقاف" else "تشغيل",
                                    tint = MajdGoldPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = track.artist.ifBlank { "مكتبتي الخاصة" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MajdInkSecondary,
                                    )
                                }
                                IconButton(onClick = { onDeleteTrack(track.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف المقطع",
                                        tint = MajdInkSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
