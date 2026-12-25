package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SalonCatalog
import com.example.data.ServiceCategoryId
import com.example.data.Specialist
import com.example.ui.BookingDraft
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(
    draft: BookingDraft,
    mediaOverrides: Map<String, String> = emptyMap(),
    onBack: () -> Unit,
    onToggleService: (String) -> Unit,
    onAddMoreFromCategory: (ServiceCategoryId) -> Unit,
    onSelectDate: (Int) -> Unit,
    onSelectStartTime: (Int) -> Unit,
    onSelectSpecialist: (String) -> Unit,
    onToggleBesties: (Boolean) -> Unit,
    onFriendNameChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onConfirmBooking: () -> Unit,
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top Header Bar matching Mockup Phone #3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("booking_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    tint = MajdInkPrimary,
                )
            }
            Text(
                text = "حجز موعد جديد",
                style = MaterialTheme.typography.headlineMedium,
                color = MajdInkPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.size(48.dp))
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Selected Services Summary Card matching Mockup Phone #3
            item {
                val firstService = draft.selectedServices.firstOrNull()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MajdHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (firstService != null) {
                                SalonAsyncImage(
                                    drawableRes = firstService.imageRes,
                                    localImagePath = mediaOverrides["svc_${firstService.id}"].orEmpty(),
                                    contentDescription = firstService.nameAr,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (draft.selectedServices.isEmpty()) {
                                        "لم يتم اختيار خدمات بعد"
                                    } else {
                                        draft.selectedServices.joinToString(" + ") { it.nameAr }
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MajdInkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${draft.totalPrice} ر.س • ${draft.loyaltyPointsPreview} نقطة ولاء",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MajdGoldDeep,
                                )
                            }
                        }

                        if (draft.selectedServices.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                draft.selectedServices.forEach { svc ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MajdChampagneContainer,
                                        border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.45f)),
                                        modifier = Modifier.clickable { onToggleService(svc.id) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                "${svc.nameAr} (${svc.durationMinutes} د)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MajdInkPrimary,
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "إزالة",
                                                tint = MajdInkSecondary,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SalonCatalog.categories, key = { it.id }) { cat ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clickable { onAddMoreFromCategory(cat.id) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = MajdGoldDeep,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            cat.titleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MajdInkPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Automatic Duration Calculator Banner (حاسبة الوقت التلقائية)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MajdChampagneContainer,
                    border = BorderStroke(1.dp, MajdGoldPrimary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("duration_calculator_card"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MajdGoldPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "حاسبة الوقت التلقائية",
                                style = MaterialTheme.typography.titleSmall,
                                color = MajdInkPrimary,
                            )
                            Text(
                                text = if (draft.selectedServices.isNotEmpty()) {
                                    "إجمالي المدة: ${SalonCatalog.formatArabicDuration(draft.totalDurationMinutes)} متواصلة (${draft.startTimeLabel} ← ${draft.endTimeLabel}) دون انتظار."
                                } else {
                                    "اختاري خدماتك ليتم حساب المدة المتواصلة تلقائياً."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MajdInkSecondary,
                            )
                        }
                    }
                }
            }

            // 3. Date Strip ("اختر التاريخ") matching Mockup Phone #3
            item {
                Column {
                    Text(
                        text = "اختاري التاريخ",
                        style = MaterialTheme.typography.titleMedium,
                        color = MajdInkPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(SalonCatalog.upcomingDates, key = { _, d -> d.isoDate }) { index, date ->
                            val selected = index == draft.selectedDateIndex
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MajdGoldPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) MajdGoldPrimary else MajdHairline,
                                ),
                                modifier = Modifier
                                    .width(70.dp)
                                    .clickable { onSelectDate(index) }
                                    .testTag("date_pill_$index"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = date.dayNameAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) Color.White else MajdInkSecondary,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = date.dayNumber,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (selected) Color.White else MajdInkPrimary,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = date.monthNameAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White.copy(alpha = 0.9f) else MajdInkSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Available Time Slots Grid ("الوقت المتاح") matching Mockup Phone #3
            item {
                Column {
                    Text(
                        text = "الوقت المتاح (فترة متواصلة)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MajdInkPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    val slots = draft.availableSlots
                    val rows = slots.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowSlots.forEach { slot ->
                                    val selected = slot.minutesFromMidnight == draft.effectiveStartMinutes && slot.available
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            !slot.available -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            selected -> MajdGoldPrimary
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (selected) MajdGoldPrimary else MajdHairline,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable(enabled = slot.available) {
                                                onSelectStartTime(slot.minutesFromMidnight)
                                            }
                                            .testTag("time_slot_${slot.minutesFromMidnight}"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = slot.labelAr,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = when {
                                                    !slot.available -> MajdInkSecondary.copy(alpha = 0.45f)
                                                    selected -> Color.White
                                                    else -> MajdInkPrimary
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Choose Specialist ("اختيار المتخصصة") matching Mockup Phone #3
            item {
                Column {
                    Text(
                        text = "اختاري الأخصائية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MajdInkPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(SalonCatalog.specialists, key = { it.id }) { spec ->
                            val selected = spec.id == draft.selectedSpecialistId
                            SpecialistChoiceCard(
                                specialist = spec,
                                selected = selected,
                                onClick = { onSelectSpecialist(spec.id) },
                            )
                        }
                    }
                }
            }

            // 6. Besties Offer Toggle ("باقة الصديقات")
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (draft.bestiesEnabled) MajdBlushSurface else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (draft.bestiesEnabled) 1.5.dp else 1.dp,
                        color = if (draft.bestiesEnabled) MajdRoseDeep else MajdHairline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = MajdRoseDeep,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "باقة الصديقات (خصم 15%)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MajdInkPrimary,
                                )
                                Text(
                                    text = "احجزي لنفسك ولصديقتك أو أختك في نفس الموعد",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MajdInkSecondary,
                                )
                            }
                            Switch(
                                checked = draft.bestiesEnabled,
                                onCheckedChange = onToggleBesties,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MajdRoseDeep,
                                ),
                                modifier = Modifier.testTag("besties_toggle_switch"),
                            )
                        }
                        AnimatedVisibility(visible = draft.bestiesEnabled) {
                            Column {
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = draft.friendName,
                                    onValueChange = onFriendNameChange,
                                    label = { Text("اسم صديقتك أو أختك") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MajdRoseDeep,
                                        unfocusedBorderColor = MajdBlushAccent,
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("besties_friend_name_input"),
                                )
                            }
                        }
                    }
                }
            }

            // 7. Optional Notes
            item {
                OutlinedTextField(
                    value = draft.notes,
                    onValueChange = onNotesChange,
                    label = { Text("ملاحظات إضافية للأخصائية (اختياري)") },
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MajdGoldPrimary,
                        unfocusedBorderColor = MajdHairline,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_notes_input"),
                )
            }
        }

        // Bottom Confirmation Bar matching Mockup Phone #3
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .fillMaxWidth(),
            ) {
                HorizontalDivider(color = MajdHairline)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "الإجمالي: ${draft.totalPrice} ر.س",
                                style = MaterialTheme.typography.titleLarge,
                                color = MajdInkPrimary,
                            )
                            if (draft.totalDiscount > 0) {
                                Text(
                                    text = "وفّرتِ ${draft.totalDiscount} ر.س خصم باقات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MajdGoldDeep,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MajdChampagneContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MajdGoldDeep,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "+${draft.loyaltyPointsPreview} نقطة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MajdGoldDeep,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = onConfirmBooking,
                        enabled = !draft.isSubmitting && draft.selectedServices.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_booking_button"),
                    ) {
                        if (draft.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = Color.White,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "تأكيد الحجز",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialistChoiceCard(
    specialist: Specialist,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MajdGoldPrimary else MajdHairline,
        ),
        modifier = Modifier
            .width(156.dp)
            .clickable { onClick() }
            .testTag("specialist_${specialist.id}"),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (specialist.portraitRes != null) {
                SalonAsyncImage(
                    drawableRes = specialist.portraitRes,
                    contentDescription = specialist.nameAr,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MajdBlushSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        specialist.initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = MajdRoseDeep,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = specialist.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MajdInkPrimary,
                    maxLines = 1,
                )
                Text(
                    text = specialist.titleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MajdInkSecondary,
                    maxLines = 1,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MajdGoldPrimary,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "${specialist.rating} (${specialist.reviewCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MajdInkSecondary,
                    )
                }
            }
        }
    }
}
