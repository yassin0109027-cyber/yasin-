package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.audio.AudioPlaybackState
import com.example.data.UserProfile
import com.example.util.ProfileImageHelper
import java.io.File
import com.example.ui.theme.MajdBlushSurface
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdError
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.util.AppLanguage
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults

@Composable
fun AccountAndMusicScreen(
    displayName: String,
    phoneNumber: String,
    avatarPath: String,
    profile: UserProfile?,
    unreadNotifications: Int,
    tracksCount: Int,
    customizedPricesCount: Int,
    customizedMediaOffersCount: Int,
    audioState: AudioPlaybackState,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateContactInfo: (String, String) -> Unit,
    onUpdateAvatarPath: (String) -> Unit,
    onOpenWhatsApp: () -> Unit,
    onCallSalon: () -> Unit,
    onOpenLocation: () -> Unit,
    onEditWhatsAppNumber: () -> Unit,
    onOpenPricePlanEditor: () -> Unit,
    onOpenMediaOffersEditor: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenMusicSheet: () -> Unit,
    onToggleAmbientMusic: () -> Unit,
    onAddMusicClick: () -> Unit,
    onSignOut: () -> Unit,
) {
    val isEn = currentLanguage == AppLanguage.ENGLISH
    val context = LocalContext.current
    var showEditContactDialog by remember { mutableStateOf(false) }
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val saved = ProfileImageHelper.copyAvatarToInternalStorage(context, uri)
            if (saved != null) onUpdateAvatarPath(saved)
        }
    }
    val points = profile?.loyaltyPoints ?: 0L
    val totalBookings = profile?.totalBookings ?: 0L
    val (tierName, nextGoal) = when {
        points >= 1000L -> "العضوية الملكية" to 1500L
        points >= 500L -> "العضوية الذهبية" to 1000L
        else -> "العضوية الفضية" to 500L
    }
    val progress = (points.toFloat() / nextGoal.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                if (isEn) "My Account" else "حسابي",
                style = MaterialTheme.typography.headlineLarge,
                color = MajdInkPrimary,
            )
        }

        // Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MajdHairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clickable {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("account_avatar_picker"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MajdBlushSurface,
                            border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            val avatarFile = remember(avatarPath) {
                                avatarPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                            }
                            if (avatarFile != null) {
                                AsyncImage(
                                    model = avatarFile,
                                    contentDescription = "صورة $displayName",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = displayName.trim().take(1).ifBlank { "س" },
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MajdGoldDeep,
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MajdGoldPrimary,
                            border = BorderStroke(1.5.dp, Color.White),
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.BottomEnd),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.AddAPhoto,
                                    contentDescription = "تغيير الصورة",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName.ifBlank { if (isEn) "Sham Al Majd Guest" else "عميلة شام المجد" },
                            style = MaterialTheme.typography.titleLarge,
                            color = MajdInkPrimary,
                        )
                        if (phoneNumber.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Phone,
                                    contentDescription = null,
                                    tint = MajdGoldPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = phoneNumber,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MajdInkPrimary,
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$totalBookings حجز سابق • $tierName",
                            style = MaterialTheme.typography.labelMedium,
                            color = MajdGoldDeep,
                        )
                    }
                    IconButton(
                        onClick = { showEditContactDialog = true },
                        modifier = Modifier.testTag("edit_contact_button"),
                    ) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "تعديل الاسم ورقم الهاتف",
                            tint = MajdGoldDeep,
                        )
                    }
                }
            }
        }

        // Loyalty Points Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFCFA946), Color(0xFFA88329))
                            )
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "نظام نقاط الولاء",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                            Text(
                                text = "$points نقطة",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.height(8.dp))
                    val remaining = (nextGoal - points).coerceAtLeast(0L)
                    Text(
                        text = if (remaining > 0L) {
                            if (isEn) "$remaining points away from a complimentary care session"
                            else "متبقي $remaining نقطة للترقية والحصول على جلسة عناية مجانية"
                        } else {
                            if (isEn) "Congratulations! Top loyalty tier reached at Sham Al Majd"
                            else "مبروك! وصلتِ إلى أعلى مستويات الولاء في شام المجد"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.95f),
                    )
                }
            }
        }

        // WhatsApp, Call & Salon Location Card
        item {
            val savedWa = profile?.salonWhatsappNumber.orEmpty()
                .ifBlank { com.example.util.WhatsAppHelper.DEFAULT_SALON_PHONE }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFEDF8F2),
                border = BorderStroke(1.dp, Color(0xFFB7E1CC)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_whatsapp_card"),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1F8A5B)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isEn) "Contact & Salon Location" else "التواصل والموقع على الخريطة",
                                style = MaterialTheme.typography.titleMedium,
                                color = MajdInkPrimary,
                            )
                            Text(
                                if (isEn) "Phone / WhatsApp: $savedWa" else "واتساب / اتصال: $savedWa",
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                            )
                        }
                        IconButton(
                            onClick = onEditWhatsAppNumber,
                            modifier = Modifier.testTag("account_edit_whatsapp_button"),
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = if (isEn) "Edit number" else "تعديل الرقم",
                                tint = Color(0xFF1F8A5B),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenWhatsApp,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F8A5B)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_open_whatsapp_button"),
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (isEn) "WhatsApp" else "واتساب",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                        Button(
                            onClick = onCallSalon,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_call_salon_button"),
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (isEn) "Call" else "اتصال",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenLocation,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            border = BorderStroke(1.dp, MajdGoldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("account_open_location_button"),
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MajdGoldDeep, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (isEn) "Map" else "الموقع",
                                color = MajdInkPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Owner Pricing Plan Manager Card ("خطة الأسعار حسب تعديل المالك")
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MajdChampagneContainer,
                border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPricePlanEditor() }
                    .testTag("account_owner_price_plan_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MajdGoldPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.PriceChange, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isEn) "Owner Price Plan Manager" else "إدارة خطة الأسعار (للمالك)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MajdInkPrimary,
                        )
                        Text(
                            if (customizedPricesCount > 0) {
                                if (isEn) "$customizedPricesCount customized prices active"
                                else "$customizedPricesCount سعر معدّل مفعّل حالياً"
                            } else {
                                if (isEn) "Tap to customize any service price or discount"
                                else "اضغطي لتعديل أسعار الخدمات أو نسب الخصم في أي وقت"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = MajdGoldDeep)
                }
            }
        }

        // Owner Photos & Offers Manager Card ("تبديل صور المكياج والأظافر والمعرض والعروض")
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MajdBlushSurface,
                border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMediaOffersEditor() }
                    .testTag("account_owner_media_offers_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MajdGoldDeep),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isEn) "Owner Photos & Offers" else "تبديل الصور والعروض (للمالك)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MajdInkPrimary,
                        )
                        Text(
                            if (customizedMediaOffersCount > 0) {
                                if (isEn) "$customizedMediaOffersCount custom photos/offers active"
                                else "$customizedMediaOffersCount صورة/عرض مخصّص مفعّل حالياً"
                            } else {
                                if (isEn) "Replace makeup, nails, gallery & offer photos"
                                else "بدّلي صور المكياج والأظافر والخدمات والمعرض والعروض من هاتفك"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = MajdGoldDeep)
                }
            }
        }

        // Optional Language Selector Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MajdHairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MajdGoldPrimary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (isEn) "Language (Optional)" else "اللغة (اختياري)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MajdInkPrimary,
                            )
                            Text(
                                if (isEn) "Arabic is default • switch anytime"
                                else "العربية افتراضية ويمكنكِ التبديل في أي وقت",
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = lang == currentLanguage,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MajdGoldPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier.testTag("lang_chip_${lang.code}"),
                            )
                        }
                    }
                }
            }
        }

        // Salon Music Player Card ("تطبيق أضع به الموسيقى")
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MajdChampagneContainer,
                border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMusicSheet() }
                    .testTag("account_music_card"),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MajdGoldPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (audioState.playing) Icons.Rounded.GraphicEq else Icons.Rounded.LibraryMusic,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "موسيقى الصالون والاسترخاء",
                                style = MaterialTheme.typography.titleMedium,
                                color = MajdInkPrimary,
                            )
                            Text(
                                if (audioState.playing) {
                                    "قيد التشغيل: ${audioState.activeTitle}"
                                } else {
                                    "$tracksCount مقطع في قائمتك • نغمات سبا جاهزة"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = onToggleAmbientMusic) {
                            Icon(
                                imageVector = if (audioState.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (audioState.playing) "إيقاف" else "تشغيل",
                                tint = MajdGoldDeep,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onAddMusicClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("إضافة موسيقى", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onOpenMusicSheet,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MajdGoldPrimary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("فتح المشغل", color = MajdInkPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Notifications Shortcut
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MajdHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNotifications() }
                    .testTag("account_notifications_row"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MajdGoldPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الإشعارات التفصيلية للمواعيد", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "تأكيد الجلسات، التنبيهات، ومكافآت الولاء",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                    if (unreadNotifications > 0) {
                        Badge(containerColor = MajdGoldPrimary) {
                            Text("$unreadNotifications", color = Color.White)
                        }
                    }
                }
            }
        }

        // Privacy Info
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MajdHairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MajdGoldPrimary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الخصوصية وأمان البيانات", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "بياناتك وحجوزاتك محفوظة بشكل خاص وآمن لحسابك فقط، ولا تُنشر أي صور دون موافقة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MajdError.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MajdError)
                Spacer(Modifier.width(8.dp))
                Text("تسجيل الخروج", color = MajdError, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showEditContactDialog) {
        var editedName by remember(displayName) { mutableStateOf(displayName) }
        var editedPhone by remember(phoneNumber) { mutableStateOf(phoneNumber) }
        AlertDialog(
            onDismissRequest = { showEditContactDialog = false },
            title = { Text("تعديل بيانات التواصل") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it.take(80) },
                        label = { Text("اسم المستخدم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editedPhone,
                        onValueChange = { raw ->
                            editedPhone = raw.filter { it.isDigit() || it == '+' }.take(20)
                        },
                        label = { Text("رقم الهاتف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateContactInfo(editedName, editedPhone)
                        showEditContactDialog = false
                    }
                ) {
                    Text("حفظ", color = MajdGoldDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditContactDialog = false }) {
                    Text("إلغاء")
                }
            },
        )
    }
}
