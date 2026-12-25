package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OfferOverride
import com.example.data.SalonCatalog
import com.example.ui.theme.MajdBlushAccent
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdError
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import com.example.util.ProfileImageHelper

enum class MediaEditorTab(val labelAr: String, val labelEn: String) {
    OFFERS("العروض", "Offers"),
    CATEGORIES("الأقسام", "Categories"),
    SERVICES("الخدمات", "Services"),
    GALLERY("المعرض", "Gallery"),
}

private data class OfferSlotMeta(
    val key: String,
    val defaultTitle: String,
    val defaultSubtitle: String,
    val defaultBadge: String,
    @DrawableRes val defaultImageRes: Int,
)

private val defaultOfferSlots = listOf(
    OfferSlotMeta(
        key = "royal_bridal",
        defaultTitle = "باقة العروس الملكية",
        defaultSubtitle = "خصم 20% لفترة محدودة",
        defaultBadge = "احجزي الآن",
        defaultImageRes = R.drawable.img_bridal_banner,
    ),
    OfferSlotMeta(
        key = "besties",
        defaultTitle = "باقات الصديقات • خصم 15%",
        defaultSubtitle = "احجزي لنفسك ولصديقتك أو أختك في نفس الموعد واستمتعا بتجربة متواصلة.",
        defaultBadge = "احجزي",
        defaultImageRes = R.drawable.img_bridal_banner,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaAndOffersEditorSheet(
    mediaOverrides: Map<String, String>,
    offerOverrides: Map<String, OfferOverride>,
    initialTab: MediaEditorTab = MediaEditorTab.CATEGORIES,
    onSaveMedia: (slotKey: String, localImagePath: String) -> Unit,
    onResetMedia: (slotKey: String) -> Unit,
    onResetAllMedia: () -> Unit,
    onSaveOffer: (
        offerKey: String,
        titleAr: String,
        subtitleAr: String,
        badgeText: String,
        localImagePath: String,
    ) -> Unit,
    onResetOffer: (offerKey: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var activeTab by remember { mutableStateOf(initialTab) }
    var pendingSlotKey by remember { mutableStateOf<String?>(null) }
    var editingOffer by remember { mutableStateOf<OfferSlotMeta?>(null) }

    // Zero-permission Android Photo Picker for swapping any category/service/gallery image
    val slotImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val slot = pendingSlotKey
        pendingSlotKey = null
        if (uri != null && slot != null) {
            val savedPath = ProfileImageHelper.copyMediaOverrideToInternalStorage(context, uri, slot)
            if (savedPath != null) {
                onSaveMedia(slot, savedPath)
            }
        }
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
                .padding(bottom = 26.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = MajdGoldPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isEn) "Owner Photos & Offers" else "تبديل الصور والعروض (للمالك)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MajdInkPrimary,
                        )
                        Text(
                            text = if (isEn) {
                                "Replace makeup, nails, gallery or offer photos anytime"
                            } else {
                                "بدّلي أي صورة للمكياج أو الأظافر أو المعرض أو عدّلي العروض من هاتفك"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Section Tabs
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MediaEditorTab.entries) { tab ->
                    val selected = tab == activeTab
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        label = { Text(if (isEn) tab.labelEn else tab.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MajdGoldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("media_editor_tab_${tab.name.lowercase()}"),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.heightIn(max = 420.dp),
            ) {
                when (activeTab) {
                    MediaEditorTab.OFFERS -> {
                        items(defaultOfferSlots, key = { it.key }) { slot ->
                            val ov = offerOverrides[slot.key]
                            val effectiveTitle = ov?.titleAr?.ifBlank { slot.defaultTitle } ?: slot.defaultTitle
                            val effectiveSubtitle = ov?.subtitleAr?.ifBlank { slot.defaultSubtitle } ?: slot.defaultSubtitle
                            val effectivePath = ov?.localImagePath.orEmpty()
                            val isCustom = ov != null
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isCustom) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (isCustom) MajdGoldPrimary else MajdHairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    SalonAsyncImage(
                                        drawableRes = slot.defaultImageRes,
                                        localImagePath = effectivePath,
                                        contentDescription = effectiveTitle,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.LocalOffer,
                                                contentDescription = null,
                                                tint = MajdGoldDeep,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = effectiveTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MajdInkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = effectiveSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MajdInkSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = { editingOffer = slot },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                                                modifier = Modifier
                                                    .height(40.dp)
                                                    .testTag("edit_offer_btn_${slot.key}"),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    if (isEn) "Edit Offer" else "تعديل العرض والصورة",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                )
                                            }
                                            if (isCustom) {
                                                IconButton(onClick = { onResetOffer(slot.key) }) {
                                                    Icon(
                                                        Icons.Rounded.Restore,
                                                        contentDescription = if (isEn) "Restore default" else "استعادة الافتراضي",
                                                        tint = MajdError,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    MediaEditorTab.CATEGORIES -> {
                        items(SalonCatalog.categories, key = { it.id.name }) { category ->
                            val slotKey = "cat_${category.id.name}"
                            val customPath = mediaOverrides[slotKey].orEmpty()
                            ImageSlotEditorRow(
                                title = category.titleAr,
                                subtitle = category.subtitleAr,
                                defaultImageRes = category.imageRes,
                                customImagePath = customPath,
                                testTag = "replace_media_$slotKey",
                                onReplaceClick = {
                                    pendingSlotKey = slotKey
                                    slotImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onResetClick = { onResetMedia(slotKey) },
                            )
                        }
                    }

                    MediaEditorTab.SERVICES -> {
                        items(SalonCatalog.services, key = { it.id }) { service ->
                            val slotKey = "svc_${service.id}"
                            val customPath = mediaOverrides[slotKey].orEmpty()
                            ImageSlotEditorRow(
                                title = service.nameAr,
                                subtitle = SalonCatalog.categoryTitle(service.categoryId),
                                defaultImageRes = service.imageRes,
                                customImagePath = customPath,
                                testTag = "replace_media_$slotKey",
                                onReplaceClick = {
                                    pendingSlotKey = slotKey
                                    slotImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onResetClick = { onResetMedia(slotKey) },
                            )
                        }
                    }

                    MediaEditorTab.GALLERY -> {
                        items(SalonCatalog.galleryItems, key = { it.id }) { item ->
                            val slotKey = "gal_${item.id}"
                            val customPath = mediaOverrides[slotKey].orEmpty()
                            ImageSlotEditorRow(
                                title = item.titleAr,
                                subtitle = "${item.category.titleAr} • ${item.specialistName}",
                                defaultImageRes = item.imageRes,
                                customImagePath = customPath,
                                testTag = "replace_media_$slotKey",
                                onReplaceClick = {
                                    pendingSlotKey = slotKey
                                    slotImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onResetClick = { onResetMedia(slotKey) },
                            )
                        }
                    }
                }
            }

            if (mediaOverrides.isNotEmpty() && activeTab != MediaEditorTab.OFFERS) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onResetAllMedia,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MajdError.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = MajdError)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isEn) "Restore All Default Photos" else "استعادة جميع الصور الافتراضية",
                        color = MajdError,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    editingOffer?.let { slot ->
        val current = offerOverrides[slot.key]
        EditOfferDialog(
            slot = slot,
            existing = current,
            onSave = { title, subtitle, badge, localPath ->
                onSaveOffer(slot.key, title, subtitle, badge, localPath)
                editingOffer = null
            },
            onDismiss = { editingOffer = null },
        )
    }
}

@Composable
private fun ImageSlotEditorRow(
    title: String,
    subtitle: String,
    @DrawableRes defaultImageRes: Int,
    customImagePath: String,
    testTag: String,
    onReplaceClick: () -> Unit,
    onResetClick: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val isCustom = customImagePath.isNotBlank()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isCustom) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isCustom) MajdGoldPrimary else MajdHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SalonAsyncImage(
                drawableRes = defaultImageRes,
                localImagePath = customImagePath,
                contentDescription = title,
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MajdInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isCustom) {
                        if (isEn) "$subtitle • Custom photo" else "$subtitle • صورة مخصّصة"
                    } else {
                        subtitle
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCustom) MajdGoldDeep else MajdInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isCustom) {
                IconButton(onClick = onResetClick) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = if (isEn) "Restore default" else "استعادة الافتراضي",
                        tint = MajdError,
                    )
                }
            }
            Button(
                onClick = onReplaceClick,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isEn) "Change" else "تبديل",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun EditOfferDialog(
    slot: OfferSlotMeta,
    existing: OfferOverride?,
    onSave: (title: String, subtitle: String, badge: String, localImagePath: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val context = LocalContext.current
    var title by remember(slot.key) {
        mutableStateOf(existing?.titleAr?.ifBlank { slot.defaultTitle } ?: slot.defaultTitle)
    }
    var subtitle by remember(slot.key) {
        mutableStateOf(existing?.subtitleAr?.ifBlank { slot.defaultSubtitle } ?: slot.defaultSubtitle)
    }
    var badge by remember(slot.key) {
        mutableStateOf(existing?.badgeText?.ifBlank { slot.defaultBadge } ?: slot.defaultBadge)
    }
    var localPath by remember(slot.key) {
        mutableStateOf(existing?.localImagePath.orEmpty())
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val saved = ProfileImageHelper.copyMediaOverrideToInternalStorage(
                context,
                uri,
                "offer_${slot.key}",
            )
            if (saved != null) {
                localPath = saved
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEn) "Edit Offer & Banner" else "تعديل العرض وصورته")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SalonAsyncImage(
                        drawableRes = slot.defaultImageRes,
                        localImagePath = localPath,
                        contentDescription = title,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(
                            onClick = {
                                picker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                        ) {
                            Icon(
                                Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (isEn) "Pick New Photo" else "اختيار صورة جديدة",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        if (localPath.isNotBlank()) {
                            TextButton(onClick = { localPath = "" }) {
                                Text(
                                    if (isEn) "Use default photo" else "استخدام الصورة الافتراضية",
                                    color = MajdError,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(if (isEn) "Offer Title" else "عنوان العرض") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it.take(180) },
                    label = { Text(if (isEn) "Offer Details / Discount" else "تفاصيل العرض أو الخصم") },
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = badge,
                    onValueChange = { badge = it.take(40) },
                    label = { Text(if (isEn) "Button Label" else "نص الزر") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.ifBlank { slot.defaultTitle },
                        subtitle.ifBlank { slot.defaultSubtitle },
                        badge.ifBlank { slot.defaultBadge },
                        localPath,
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
            ) {
                Text(if (isEn) "Save Offer" else "حفظ العرض", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Cancel" else "إلغاء", color = MajdInkSecondary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    )
}
