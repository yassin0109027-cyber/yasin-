package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import java.io.File
import com.example.data.OfferOverride
import com.example.data.SalonCatalog
import com.example.data.SalonService
import com.example.data.ServiceCategory
import com.example.data.ServiceCategoryId
import com.example.ui.BookingDraft
import com.example.ui.components.MediaEditorTab
import com.example.ui.components.SalonAsyncImage
import com.example.ui.theme.MajdBlushAccent
import com.example.ui.theme.MajdBlushSurface
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.ui.theme.MajdRoseDeep
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage

private val WhatsAppGreen = Color(0xFF1F8A5B)
private val WhatsAppSurface = Color(0xFFEDF8F2)
private val WhatsAppBorder = Color(0xFFB7E1CC)

@Composable
fun HomeScreen(
    clientName: String,
    avatarPath: String,
    loyaltyPoints: Long,
    unreadNotifications: Int,
    musicPlaying: Boolean,
    salonContactNumber: String,
    draft: BookingDraft,
    mediaOverrides: Map<String, String> = emptyMap(),
    offerOverrides: Map<String, OfferOverride> = emptyMap(),
    onOpenNotifications: () -> Unit,
    onOpenMusicSheet: () -> Unit,
    onOpenWhatsApp: (String?) -> Unit,
    onCallSalon: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenMediaOffersEditor: (MediaEditorTab) -> Unit,
    onCategoryClick: (ServiceCategoryId) -> Unit,
    onBookRoyalBridal: () -> Unit,
    onBookBesties: () -> Unit,
    onToggleService: (String) -> Unit,
    onOpenBooking: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val firstName = clientName.trim().split(" ").firstOrNull().orEmpty().ifBlank { if (isEn) "Guest" else "عزيزتي" }
    val popularServices = SalonCatalog.services.filter { it.popular }.map { base ->
        val ov = draft.priceOverrides[base.id]
        if (ov != null) {
            base.copy(
                priceSar = ov.priceSar,
                bridalDiscountPercent = ov.discountPercent,
                ownerCustomized = true,
            )
        } else base
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = if (draft.selectedServices.isNotEmpty()) 96.dp else 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Top Greeting Header matching Mockup Phone #2
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MajdChampagneContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            val avatarFile = avatarPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                            if (avatarFile != null) {
                                AsyncImage(
                                    model = avatarFile,
                                    contentDescription = "صورة $firstName",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                )
                            } else {
                                Text(
                                    text = firstName.take(1),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MajdGoldDeep,
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isEn) "Welcome, $firstName" else "أهلاً بكِ، $firstName",
                                style = MaterialTheme.typography.titleLarge,
                                color = MajdInkPrimary,
                            )
                            Text(
                                text = if (isEn) {
                                    "$loyaltyPoints points • Sham Al Majd Salon"
                                } else {
                                    "$loyaltyPoints نقطة ولاء • صالون شام المجد"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenLocation,
                            modifier = Modifier.testTag("home_location_icon_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = if (isEn) "Salon Location" else "موقع الصالون",
                                tint = MajdGoldDeep,
                            )
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button"),
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifications > 0) {
                                        Badge(containerColor = MajdGoldPrimary) {
                                            Text("$unreadNotifications", color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = if (isEn) "Notifications" else "الإشعارات",
                                    tint = MajdInkPrimary,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenMusicSheet,
                            modifier = Modifier.testTag("home_music_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = if (isEn) "Salon Music" else "موسيقى الصالون",
                                tint = if (musicPlaying) MajdGoldPrimary else MajdInkPrimary,
                            )
                        }
                    }
                }
            }

            // 2. Royal Bridal Package Hero Banner (Owner-editable image & offer copy)
            item {
                val royalOffer = offerOverrides["royal_bridal"]
                val royalTitle = royalOffer?.titleAr?.ifBlank { "باقة العروس الملكية" } ?: "باقة العروس الملكية"
                val royalSubtitle = royalOffer?.subtitleAr?.ifBlank { "خصم 20% لفترة محدودة" } ?: "خصم 20% لفترة محدودة"
                val royalBadge = royalOffer?.badgeText?.ifBlank { "احجزي الآن" } ?: "احجزي الآن"
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                        .clickable { onBookRoyalBridal() }
                        .testTag("royal_bridal_banner"),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SalonAsyncImage(
                            drawableRes = R.drawable.img_bridal_banner,
                            localImagePath = royalOffer?.localImagePath.orEmpty(),
                            contentDescription = royalTitle,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xF5F6E9D0),
                                            Color(0xCCF3E6CE),
                                            Color.Transparent,
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(18.dp)
                                .widthIn(max = 220.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = royalTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MajdInkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = royalSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MajdGoldDeep,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onBookRoyalBridal,
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                                modifier = Modifier.testTag("bridal_book_now_button"),
                            ) {
                                Text(
                                    royalBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                        // Quick owner edit pill for swapping offer image/text
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCCFFFFFF),
                            border = BorderStroke(0.75.dp, MajdGoldPrimary.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .testTag("home_edit_offer_royal"),
                        ) {
                            IconButton(
                                onClick = { onOpenMediaOffersEditor(MediaEditorTab.OFFERS) },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = if (isEn) "Edit offer & photo" else "تبديل صورة العرض وتعديله",
                                    tint = MajdGoldDeep,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 3. Five Clear Service Categories Section
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isEn) "Our Services" else "خدماتنا",
                            style = MaterialTheme.typography.titleLarge,
                            color = MajdInkPrimary,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MajdChampagneContainer,
                            border = BorderStroke(0.75.dp, MajdGoldPrimary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .clickable { onOpenMediaOffersEditor(MediaEditorTab.CATEGORIES) }
                                .testTag("home_swap_photos_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    tint = MajdGoldDeep,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isEn) "Change Photos" else "تبديل الصور",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MajdGoldDeep,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    val cats = SalonCatalog.categories
                    // First 4 categories in crisp 2x2 grid (exact match to mockup)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CategoryTile(
                                category = cats[0],
                                customImagePath = mediaOverrides["cat_${cats[0].id.name}"].orEmpty(),
                                modifier = Modifier.weight(1f),
                                onClick = { onCategoryClick(cats[0].id) },
                            )
                            CategoryTile(
                                category = cats[1],
                                customImagePath = mediaOverrides["cat_${cats[1].id.name}"].orEmpty(),
                                modifier = Modifier.weight(1f),
                                onClick = { onCategoryClick(cats[1].id) },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CategoryTile(
                                category = cats[2],
                                customImagePath = mediaOverrides["cat_${cats[2].id.name}"].orEmpty(),
                                modifier = Modifier.weight(1f),
                                onClick = { onCategoryClick(cats[2].id) },
                            )
                            CategoryTile(
                                category = cats[3],
                                customImagePath = mediaOverrides["cat_${cats[3].id.name}"].orEmpty(),
                                modifier = Modifier.weight(1f),
                                onClick = { onCategoryClick(cats[3].id) },
                            )
                        }
                        // 5th Category: Bridal Packages full-width highlight tile
                        BridalCategoryWideTile(
                            category = cats[4],
                            customImagePath = mediaOverrides["cat_${cats[4].id.name}"].orEmpty(),
                            onClick = { onCategoryClick(cats[4].id) },
                        )
                    }
                }
            }

            // 4. Besties Offer Card (Owner-editable image & copy)
            item {
                val bestiesOffer = offerOverrides["besties"]
                val bestiesTitle = bestiesOffer?.titleAr?.ifBlank { "باقات الصديقات • خصم 15%" } ?: "باقات الصديقات • خصم 15%"
                val bestiesSubtitle = bestiesOffer?.subtitleAr?.ifBlank {
                    "احجزي لنفسك ولصديقتك أو أختك في نفس الموعد واستمتعا بتجربة متواصلة."
                } ?: "احجزي لنفسك ولصديقتك أو أختك في نفس الموعد واستمتعا بتجربة متواصلة."
                val bestiesBadge = bestiesOffer?.badgeText?.ifBlank { if (isEn) "Book" else "احجزي" }
                    ?: if (isEn) "Book" else "احجزي"
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MajdBlushSurface,
                    border = BorderStroke(1.dp, MajdBlushAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onBookBesties() }
                        .testTag("besties_offer_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val bestiesImg = bestiesOffer?.localImagePath.orEmpty()
                        if (bestiesImg.isNotBlank() && File(bestiesImg).exists()) {
                            SalonAsyncImage(
                                drawableRes = R.drawable.img_bridal_banner,
                                localImagePath = bestiesImg,
                                contentDescription = bestiesTitle,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = MajdRoseDeep,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bestiesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MajdInkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = bestiesSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MajdRoseDeep,
                        ) {
                            Text(
                                text = bestiesBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            // 4b. Direct Contact & Location Card (WhatsApp, Call, Google Maps Location Pin)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = WhatsAppSurface,
                    border = BorderStroke(1.dp, WhatsAppBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_whatsapp_chat_card"),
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
                                    .background(WhatsAppGreen),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = if (isEn) "WhatsApp Chat" else "دردشة واتساب",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Contact & Directions" else "دردشة واتساب والوصول للصالون",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MajdInkPrimary,
                                )
                                Text(
                                    text = if (isEn) {
                                        "Phone / WhatsApp: $salonContactNumber"
                                    } else {
                                        "للحجز والدردشة أو الاتصال: $salonContactNumber"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MajdInkSecondary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onOpenWhatsApp(null) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_whatsapp_btn"),
                            ) {
                                Icon(
                                    Icons.Rounded.Chat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (isEn) "WhatsApp" else "واتساب",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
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
                                    .height(48.dp)
                                    .testTag("home_call_btn"),
                            ) {
                                Icon(
                                    Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (isEn) "Call" else "اتصال",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MajdGoldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { onOpenLocation() }
                                    .testTag("home_location_btn"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MajdGoldDeep,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (isEn) "Location" else "الموقع",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MajdInkPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Most Popular Services ("الأكثر طلباً")
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "الأكثر طلباً",
                        style = MaterialTheme.typography.titleLarge,
                        color = MajdInkPrimary,
                    )
                    Text(
                        text = "حاسبة الوقت التلقائية",
                        style = MaterialTheme.typography.bodySmall,
                        color = MajdGoldDeep,
                    )
                }
            }

            items(popularServices, key = { it.id }) { service ->
                val isAdded = draft.selectedServiceIds.contains(service.id)
                PopularServiceCard(
                    service = service,
                    added = isAdded,
                    customImagePath = mediaOverrides["svc_${service.id}"].orEmpty(),
                    onToggle = { onToggleService(service.id) },
                )
            }
        }

        // Floating Continuous-Time Booking Bar when user has selected services
        AnimatedVisibility(
            visible = draft.selectedServices.isNotEmpty(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 600.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MajdInkPrimary,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBooking() }
                    .testTag("floating_booking_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${draft.selectedServices.size} خدمات مختارة • ${draft.totalPrice} ر.س",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                        )
                        Text(
                            text = "المدة المتواصلة: ${SalonCatalog.formatArabicDuration(draft.totalDurationMinutes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdGoldPrimary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MajdGoldPrimary,
                    ) {
                        Text(
                            text = "إكمال الحجز",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: ServiceCategory,
    customImagePath: String = "",
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MajdHairline),
        shadowElevation = 1.dp,
        modifier = modifier
            .height(82.dp)
            .clickable { onClick() }
            .testTag("category_${category.id.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SalonAsyncImage(
                drawableRes = category.imageRes,
                localImagePath = customImagePath,
                contentDescription = category.titleAr,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MajdInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = category.subtitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MajdInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BridalCategoryWideTile(
    category: ServiceCategory,
    customImagePath: String = "",
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MajdChampagneContainer,
        border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clickable { onClick() }
            .testTag("category_bridal"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SalonAsyncImage(
                drawableRes = category.imageRes,
                localImagePath = customImagePath,
                contentDescription = category.titleAr,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MajdInkPrimary,
                )
                Text(
                    text = "تجهيز متكامل قبل الفرح ويوم الزفاف + لفات طرح ملكية",
                    style = MaterialTheme.typography.bodySmall,
                    color = MajdGoldDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MajdGoldPrimary,
            )
        }
    }
}

@Composable
private fun PopularServiceCard(
    service: SalonService,
    added: Boolean,
    customImagePath: String = "",
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (added) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (added) 1.5.dp else 1.dp,
            color = if (added) MajdGoldPrimary else MajdHairline,
        ),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .testTag("popular_service_${service.id}"),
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
                    .size(76.dp)
                    .clip(RoundedCornerShape(14.dp)),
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${service.priceSar} ر.س",
                    style = MaterialTheme.typography.labelLarge,
                    color = MajdGoldDeep,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MajdGoldPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${service.rating} (${service.reviewCount})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MajdInkSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = SalonCatalog.formatArabicDuration(service.durationMinutes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (added) MajdGoldPrimary else MajdChampagneContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (added) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (added) "مضافة للحجز" else "إضافة للحجز",
                    tint = if (added) Color.White else MajdGoldDeep,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
