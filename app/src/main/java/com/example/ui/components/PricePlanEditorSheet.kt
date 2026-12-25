package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PriceChange
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.SalonCatalog
import com.example.data.SalonService
import com.example.data.ServiceCategoryId
import com.example.data.ServicePriceOverride
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdError
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdHairline
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricePlanEditorSheet(
    priceOverrides: Map<String, ServicePriceOverride>,
    ownerName: String,
    onSaveOverride: (serviceId: String, priceSar: Int, discountPercent: Int, ownerName: String) -> Unit,
    onResetService: (serviceId: String) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isEn = LocalAppLanguage.current == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCat by remember { mutableStateOf<ServiceCategoryId?>(null) }
    var editingService by remember { mutableStateOf<SalonService?>(null) }

    val displayedServices = remember(selectedCat) {
        if (selectedCat == null) SalonCatalog.services
        else SalonCatalog.services.filter { it.categoryId == selectedCat }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.PriceChange, contentDescription = null, tint = MajdGoldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            if (isEn) "Owner Price Plan" else "خطة الأسعار (تعديل المالك)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MajdInkPrimary,
                        )
                        Text(
                            if (isEn) "Changes apply instantly across Home & Booking"
                            else "أي تعديل ينعكس فوراً في الرئيسية وحاسبة الحجز",
                            style = MaterialTheme.typography.bodySmall,
                            color = MajdInkSecondary,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }

            Spacer(Modifier.height(10.dp))

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCat == null,
                        onClick = { selectedCat = null },
                        label = { Text(if (isEn) "All" else "الكل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MajdGoldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                items(SalonCatalog.categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCat == cat.id,
                        onClick = { selectedCat = cat.id },
                        label = { Text(cat.titleAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MajdGoldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.heightIn(max = 390.dp),
            ) {
                items(displayedServices, key = { it.id }) { baseSvc ->
                    val override = priceOverrides[baseSvc.id]
                    val activePrice = override?.priceSar ?: baseSvc.priceSar
                    val activeDiscount = override?.discountPercent ?: baseSvc.bridalDiscountPercent
                    val isCustomized = override != null

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isCustomized) MajdChampagneContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isCustomized) MajdGoldPrimary else MajdHairline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editingService = baseSvc }
                            .testTag("price_edit_row_${baseSvc.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = baseSvc.nameAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MajdInkPrimary,
                                )
                                Spacer(Modifier.height(3.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "$activePrice ر.س",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MajdGoldDeep,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (isCustomized && override?.priceSar != baseSvc.priceSar) {
                                        Text(
                                            text = "${baseSvc.priceSar} ر.س",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MajdInkSecondary,
                                            textDecoration = TextDecoration.LineThrough,
                                        )
                                    }
                                    if (activeDiscount > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MajdGoldPrimary.copy(alpha = 0.16f),
                                        ) {
                                            Text(
                                                text = if (isEn) "-$activeDiscount%" else "خصم $activeDiscount%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MajdGoldDeep,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                if (isCustomized) {
                                    Text(
                                        text = if (isEn) "Updated by owner" else "تم التعديل بواسطة المالك",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MajdGoldDeep,
                                    )
                                }
                            }
                            if (isCustomized) {
                                IconButton(onClick = { onResetService(baseSvc.id) }) {
                                    Icon(
                                        Icons.Rounded.Restore,
                                        contentDescription = "استعادة السعر الافتراضي",
                                        tint = MajdInkSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            IconButton(onClick = { editingService = baseSvc }) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = "تعديل السعر",
                                    tint = MajdGoldDeep,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (priceOverrides.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onResetAll,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MajdError.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_all_prices_button"),
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = MajdError, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isEn) "Restore All Default Prices" else "استعادة جميع الأسعار الافتراضية",
                        color = MajdError,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    editingService?.let { baseSvc ->
        val currentOverride = priceOverrides[baseSvc.id]
        var priceText by remember(baseSvc.id) {
            mutableStateOf((currentOverride?.priceSar ?: baseSvc.priceSar).toString())
        }
        var discountText by remember(baseSvc.id) {
            mutableStateOf((currentOverride?.discountPercent ?: baseSvc.bridalDiscountPercent).toString())
        }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editingService = null },
            title = { Text(baseSvc.nameAr) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { raw ->
                            priceText = raw.filter { it.isDigit() }.take(6)
                            error = null
                        },
                        label = { Text(if (isEn) "Price (SAR)" else "السعر الجديد (ر.س)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_price_input"),
                    )
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { raw ->
                            discountText = raw.filter { it.isDigit() }.take(2)
                        },
                        label = { Text(if (isEn) "Discount % (optional)" else "نسبة الخصم % (اختياري)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    error?.let {
                        Text(it, color = MajdError, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsedPrice = priceText.toIntOrNull()
                        if (parsedPrice == null || parsedPrice <= 0) {
                            error = if (isEn) "Enter a valid price" else "يرجى إدخال سعر صحيح"
                            return@TextButton
                        }
                        val parsedDiscount = (discountText.toIntOrNull() ?: 0).coerceIn(0, 90)
                        onSaveOverride(baseSvc.id, parsedPrice, parsedDiscount, ownerName)
                        editingService = null
                    },
                    modifier = Modifier.testTag("save_price_override_button"),
                ) {
                    Text(if (isEn) "Save Price" else "حفظ السعر", color = MajdGoldDeep, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingService = null }) {
                    Text(if (isEn) "Cancel" else "إلغاء")
                }
            },
        )
    }
}
