package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.SalonAsyncImage
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.GreatVibesFontFamily
import com.example.ui.theme.MajdBlushAccent
import com.example.ui.theme.MajdChampagneContainer
import com.example.ui.theme.MajdError
import com.example.ui.theme.MajdErrorBg
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.ui.theme.MajdGoldSoft
import com.example.ui.theme.MajdInkPrimary
import com.example.ui.theme.MajdInkSecondary
import com.example.ui.theme.MajdRoseDeep
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.util.AppLanguage
import com.example.util.ProfileImageHelper
import java.io.File

@Composable
fun AuthSplashScreen(
    initialUsername: String,
    initialPhoneNumber: String,
    initialAvatarPath: String,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRegister: (displayName: String, phoneNumber: String, avatarPath: String) -> Unit,
) {
    val isEn = currentLanguage == AppLanguage.ENGLISH
    val context = LocalContext.current
    var username by remember(initialUsername) { mutableStateOf(initialUsername) }
    var phoneNumber by remember(initialPhoneNumber) { mutableStateOf(initialPhoneNumber) }
    var avatarPath by remember(initialAvatarPath) { mutableStateOf(initialAvatarPath) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contentVisible = true
    }

    // Zero-permission Android Photo Picker for optional profile photo
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = ProfileImageHelper.copyAvatarToInternalStorage(context, uri)
            if (savedPath != null) {
                avatarPath = savedPath
            }
        }
    }

    val goldSignatureBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF9C7622),
                Color(0xFFC9A441),
                Color(0xFF8C661A),
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed champagne silk drapery & Damask roses background
        SalonAsyncImage(
            drawableRes = R.drawable.img_cover_bg_luxury_1798209059420,
            contentDescription = "خلفية صالون شام المجد",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Delicate luminous pearl veil to ensure crisp legibility over the silk backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x66FBF6F0),
                            0.35f to Color(0x55FFFBF7),
                            0.72f to Color(0x66F7ECE4),
                            1.0f to Color(0x88F3E5DB),
                        )
                    )
                )
        )

        // Main safe-area scrollable cover content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Minimal whisper-light language toggle row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xB8FFFDF9),
                        border = BorderStroke(0.75.dp, MajdGoldSoft.copy(alpha = 0.75f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = MajdGoldDeep,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = lang == currentLanguage,
                                    onClick = { onSelectLanguage(lang) },
                                    border = null,
                                    label = {
                                        Text(
                                            text = lang.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MajdGoldPrimary.copy(alpha = 0.9f),
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.Transparent,
                                        labelColor = MajdInkSecondary,
                                    ),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .testTag("splash_lang_${lang.code}"),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(700, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(700, easing = FastOutSlowInEasing)) { it / 10 },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // Refined double-halo circular crest
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(0.75.dp, MajdGoldPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier.size(104.dp),
                            ) {}
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF6EFE6),
                                border = BorderStroke(1.2.dp, MajdGoldPrimary.copy(alpha = 0.72f)),
                                shadowElevation = 8.dp,
                                modifier = Modifier.size(88.dp),
                            ) {
                                SalonAsyncImage(
                                    drawableRes = R.drawable.img_ic_salon,
                                    contentDescription = "شعار صالون شام المجد",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(3.dp)
                                        .clip(CircleShape),
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Delicate small Arabic Ruq'ah calligraphy brand line
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "شام المجد",
                                fontFamily = ArefRuqaaFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 24.sp,
                                lineHeight = 32.sp,
                                color = Color(0xFF6E5019),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("cover_arabic_ruqaa_title"),
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        // Ornamental gold hairline rule with center diamond flourish
                        ChicOrnamentDivider(
                            color = MajdGoldPrimary,
                            modifier = Modifier
                                .fillMaxWidth(0.56f)
                                .height(10.dp),
                        )

                        Spacer(Modifier.height(2.dp))

                        // English handwritten couture signature
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "Sham Al Majd",
                                fontFamily = GreatVibesFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 31.sp,
                                lineHeight = 38.sp,
                                color = MajdInkPrimary.copy(alpha = 0.90f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .graphicsLayer { rotationZ = -2.2f }
                                    .testTag("cover_english_signature_title"),
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        // Whisper-soft atelier descriptor
                        Text(
                            text = if (isEn) "BEAUTY  •  BRIDAL  •  ATELIER" else "دار التجميل والعناية الملكية",
                            fontFamily = if (isEn) PlayfairDisplayFontFamily else null,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            letterSpacing = if (isEn) 2.2.sp else 0.6.sp,
                            color = MajdRoseDeep.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(800, delayMillis = 120, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(800, delayMillis = 120, easing = FastOutSlowInEasing)) { it / 8 },
                ) {
                    // Frosted pearl glass profile activation card
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xDEFFFDF9),
                        border = BorderStroke(1.dp, MajdGoldSoft.copy(alpha = 0.78f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(13.dp),
                        ) {
                            Text(
                                text = if (isEn) "Welcome, Activate Your Profile" else "أهلاً بكِ • فعّلي ملفك الشخصي",
                                style = MaterialTheme.typography.titleMedium,
                                color = MajdInkPrimary,
                                textAlign = TextAlign.Center,
                            )

                            // Optional Profile Photo Picker with slender gold halo
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("pick_profile_photo_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MajdChampagneContainer.copy(alpha = 0.85f),
                                        border = BorderStroke(1.4.dp, MajdGoldPrimary.copy(alpha = 0.85f)),
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        val avatarFile = remember(avatarPath) {
                                            avatarPath.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
                                        }
                                        if (avatarFile != null) {
                                            AsyncImage(
                                                model = avatarFile,
                                                contentDescription = "الصورة الشخصية المختارة",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape),
                                            )
                                        } else {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = "اختيار صورة شخصية",
                                                    tint = MajdGoldDeep,
                                                    modifier = Modifier.size(38.dp),
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = MajdGoldDeep,
                                        border = BorderStroke(2.dp, Color(0xFFFFFDF9)),
                                        modifier = Modifier
                                            .size(28.dp)
                                            .align(Alignment.BottomEnd),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AddAPhoto,
                                                contentDescription = "إضافة صورة",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (avatarPath.isNotBlank()) {
                                        if (isEn) "Photo selected • Tap to change" else "تم اختيار الصورة • اضغطي للتغيير"
                                    } else {
                                        if (isEn) "Add profile photo (optional)" else "إضافة صورة شخصية (اختياري)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MajdInkSecondary,
                                )
                                if (avatarPath.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            ProfileImageHelper.clearSavedAvatar(context)
                                            avatarPath = ""
                                        },
                                    ) {
                                        Text(
                                            text = if (isEn) "Remove photo" else "إزالة الصورة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MajdError,
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = username,
                                onValueChange = {
                                    username = it.take(80)
                                    errorMessage = null
                                },
                                label = { Text(if (isEn) "Full Name" else "الاسم الكامل") },
                                placeholder = { Text(if (isEn) "Example: Sara Ahmad" else "مثال: سارة أحمد") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MajdGoldDeep,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MajdGoldPrimary,
                                    unfocusedBorderColor = MajdBlushAccent,
                                    focusedContainerColor = Color(0xECFFFFFF),
                                    unfocusedContainerColor = Color(0xC8FFFFFF),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("entry_username_input"),
                            )

                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { raw ->
                                    phoneNumber = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20)
                                    errorMessage = null
                                },
                                label = { Text(if (isEn) "Phone Number" else "رقم الهاتف") },
                                placeholder = { Text(if (isEn) "Example: 010XXXXXXXX" else "مثال: 010XXXXXXXX") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = null,
                                        tint = MajdGoldDeep,
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MajdGoldPrimary,
                                    unfocusedBorderColor = MajdBlushAccent,
                                    focusedContainerColor = Color(0xECFFFFFF),
                                    unfocusedContainerColor = Color(0xC8FFFFFF),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("entry_phone_input"),
                            )

                            errorMessage?.let { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MajdErrorBg,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MajdError,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }

                            // Metallic champagne-gold gradient pill button
                            Button(
                                onClick = {
                                    val cleanName = username.trim()
                                    val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' }
                                    if (cleanName.length < 2) {
                                        errorMessage = if (isEn) {
                                            "Please enter your name first"
                                        } else {
                                            "يرجى إدخال الاسم أولاً"
                                        }
                                        return@Button
                                    }
                                    if (cleanPhone.count { it.isDigit() } < 8) {
                                        errorMessage = if (isEn) {
                                            "Please enter a valid phone number (8+ digits)"
                                        } else {
                                            "يرجى إدخال رقم هاتف صحيح (8 أرقام على الأقل)"
                                        }
                                        return@Button
                                    }
                                    errorMessage = null
                                    onRegister(cleanName, cleanPhone, avatarPath)
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(0.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(goldSignatureBrush)
                                    .testTag("activate_profile_button"),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isEn) "Enter the Salon" else "تفعيل الملف ودخول الصالون",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Soft poetic footer signature line
                Text(
                    text = if (isEn) "Your beauty, our delicate signature" else "جمالك وإطلالتك.. توقيعنا الخاص",
                    fontFamily = if (isEn) PlayfairDisplayFontFamily else ArefRuqaaFontFamily,
                    fontSize = if (isEn) 12.sp else 15.sp,
                    color = MajdRoseDeep.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun ChicOrnamentDivider(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val diamondHalf = 3.5.dp.toPx()
        val gap = 10.dp.toPx()

        // Left tapering line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color.copy(alpha = 0.78f)),
                startX = 0f,
                endX = midX - gap,
            ),
            start = Offset(0f, midY),
            end = Offset(midX - gap, midY),
            strokeWidth = 0.9.dp.toPx(),
        )

        // Right tapering line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(color.copy(alpha = 0.78f), Color.Transparent),
                startX = midX + gap,
                endX = size.width,
            ),
            start = Offset(midX + gap, midY),
            end = Offset(size.width, midY),
            strokeWidth = 0.9.dp.toPx(),
        )

        // Tiny center diamond emblem
        val diamond = Path().apply {
            moveTo(midX, midY - diamondHalf)
            lineTo(midX + diamondHalf, midY)
            lineTo(midX, midY + diamondHalf)
            lineTo(midX - diamondHalf, midY)
            close()
        }
        drawPath(path = diamond, color = color)

        // Flanking whisper dots
        val dotOffset = gap * 0.55f
        val dotRadius = 1.1.dp.toPx()
        drawCircle(
            color = color.copy(alpha = 0.65f),
            radius = dotRadius,
            center = Offset(midX - dotOffset, midY),
        )
        drawCircle(
            color = color.copy(alpha = 0.65f),
            radius = dotRadius,
            center = Offset(midX + dotOffset, midY),
        )
    }
}
