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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.SalonCatalog
import com.example.data.UiState
import com.example.ui.theme.MajdBlushSurface
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdError
import com.example.ui.theme.MajdErrorBg
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.ui.theme.MajdRoseDeep
import com.example.ui.theme.MajdSuccess
import com.example.ui.theme.MajdSuccessBg

private enum class BookingFilter(val labelAr: String) {
    ALL("الكل"),
    CONFIRMED("القادمة"),
    COMPLETED("المكتملة"),
    CANCELLED("الملغاة"),
}

@Composable
fun BookingsHistoryScreen(
    bookingsState: UiState<List<Booking>>,
    onBookNewClick: () -> Unit,
    onMarkCompleted: (Booking) -> Unit,
    onCancelBooking: (Booking) -> Unit,
    onDeleteBooking: (String) -> Unit,
) {
    var filter by remember { mutableStateOf(BookingFilter.ALL) }
    var deleteCandidate by remember { mutableStateOf<Booking?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("حجوزاتي", style = MaterialTheme.typography.headlineLarge, color = MajdInkPrimary)
                Text(
                    "مواعيدك المتواصلة وتفاصيل الأخصائيات",
                    style = MaterialTheme.typography.bodySmall,
                    color = MajdInkSecondary,
                )
            }
            Button(
                onClick = onBookNewClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                modifier = Modifier.testTag("bookings_new_button"),
            ) {
                Text("حجز جديد", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BookingFilter.entries, key = { it.name }) { item ->
                val selected = filter == item
                FilterChip(
                    selected = selected,
                    onClick = { filter = item },
                    label = { Text(item.labelAr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MajdGoldPrimary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        when (bookingsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MajdGoldPrimary)
                }
            }
            is UiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MajdErrorBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = bookingsState.message,
                        color = MajdError,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            is UiState.Success -> {
                val filtered = bookingsState.data.filter { booking ->
                    when (filter) {
                        BookingFilter.ALL -> true
                        BookingFilter.CONFIRMED -> booking.parsedStatus == BookingStatus.CONFIRMED
                        BookingFilter.COMPLETED -> booking.parsedStatus == BookingStatus.COMPLETED
                        BookingFilter.CANCELLED -> booking.parsedStatus == BookingStatus.CANCELLED
                    }
                }
                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MajdHairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = MajdGoldPrimary,
                                    modifier = Modifier.size(48.dp),
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    "لا توجد حجوزات في هذا القسم",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MajdInkPrimary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "اختاري خدماتك وسنحسب لك المدة المتواصلة تلقائياً دون أي انتظار.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MajdInkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = onBookNewClick,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                                ) {
                                    Text("احجزي موعدك الأول", color = Color.White)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(filtered, key = { it.id }) { booking ->
                            BookingItemCard(
                                booking = booking,
                                onComplete = { onMarkCompleted(booking) },
                                onCancel = { onCancelBooking(booking) },
                                onDelete = { deleteCandidate = booking },
                            )
                        }
                    }
                }
            }
        }
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("حذف سجل الحجز") },
            text = { Text("هل ترغبين في حذف حجز (${target.serviceSummary}) نهائياً؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteBooking(target.id)
                        deleteCandidate = null
                    }
                ) {
                    Text("حذف", color = MajdError)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("إلغاء")
                }
            },
        )
    }
}

@Composable
private fun BookingItemCard(
    booking: Booking,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = booking.parsedStatus
    val (statusBg, statusFg) = when (status) {
        BookingStatus.CONFIRMED -> MajdChampagneContainer to MajdGoldDeep
        BookingStatus.COMPLETED -> MajdSuccessBg to MajdSuccess
        BookingStatus.CANCELLED -> MajdErrorBg to MajdError
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MajdHairline),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = statusBg) {
                    Text(
                        text = status.labelAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (booking.bestiesIncluded) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MajdBlushSurface,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = MajdRoseDeep,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (booking.friendName.isNotBlank()) "مع ${booking.friendName}" else "باقة الصديقات",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MajdRoseDeep,
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف الحجز",
                            tint = MajdInkSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = booking.serviceSummary,
                style = MaterialTheme.typography.titleMedium,
                color = MajdInkPrimary,
            )

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MajdGoldPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(booking.dateDisplay, style = MaterialTheme.typography.bodySmall, color = MajdInkSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MajdGoldPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(booking.specialistName, style = MaterialTheme.typography.bodySmall, color = MajdInkSecondary)
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MajdGoldPrimary,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "${booking.startTimeLabel} ← ${booking.endTimeLabel} (${SalonCatalog.formatArabicDuration(booking.totalDurationMinutes.toInt())})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MajdInkPrimary,
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${booking.totalPrice} ر.س",
                    style = MaterialTheme.typography.titleMedium,
                    color = MajdGoldDeep,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MajdGoldPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "+${booking.loyaltyPointsEarned} نقطة ولاء",
                        style = MaterialTheme.typography.bodySmall,
                        color = MajdInkSecondary,
                    )
                }
            }

            if (status == BookingStatus.CONFIRMED) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onComplete,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MajdGoldPrimary),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("إتمام", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MajdError.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("إلغاء الموعد", color = MajdError, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
