package com.example

import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SalonAudioController
import com.example.data.BookingStatus
import com.example.data.SalonRepository
import com.example.data.UiState
import com.example.data.local.SalonDatabase
import com.example.ui.MainTab
import com.example.ui.SalonViewModel
import com.example.ui.components.CategoryServicesSheet
import com.example.ui.components.MajdBottomBar
import com.example.ui.components.MediaAndOffersEditorSheet
import com.example.ui.components.MediaEditorTab
import com.example.ui.components.MusicPlayerSheet
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PricePlanEditorSheet
import com.example.ui.screens.AccountAndMusicScreen
import com.example.ui.screens.AuthSplashScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.BookingsHistoryScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MajdAlShamTheme
import com.example.ui.theme.MajdGoldDeep
import com.example.ui.theme.MajdGoldPrimary
import com.example.util.AppLanguage
import com.example.util.LanguagePrefs
import com.example.util.LocalAppLanguage
import com.example.util.ProfileImageHelper
import com.example.util.WhatsAppHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var appLanguage by remember { mutableStateOf(LanguagePrefs.load(context)) }

            CompositionLocalProvider(
                LocalAppLanguage provides appLanguage,
                LocalLayoutDirection provides appLanguage.layoutDirection,
            ) {
                MajdAlShamTheme {
                    MajdRootApp(
                        currentLanguage = appLanguage,
                        onChangeLanguage = { selected ->
                            LanguagePrefs.save(context, selected)
                            appLanguage = selected
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MajdRootApp(
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
) {
    val context = LocalContext.current
    val audioController = remember(context) { SalonAudioController(context) }
    val audioState by audioController.state.collectAsStateWithLifecycle()

    DisposableEffect(audioController) {
        onDispose { audioController.release() }
    }

    val viewModel: SalonViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = SalonDatabase.getInstance(app)
                SalonViewModel(SalonRepository(db))
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data

    // Keep persisted profile language aligned when available
    LaunchedEffect(profile?.languageCode) {
        val code = profile?.languageCode
        if (code != null) {
            val stored = AppLanguage.fromCode(code)
            if (stored != currentLanguage) {
                LanguagePrefs.save(context, stored)
                onChangeLanguage(stored)
            }
        }
    }

    when (profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MajdGoldPrimary)
            }
        }
        else -> {
            if (profile == null || !profile.registered) {
                AuthSplashScreen(
                    initialUsername = profile?.displayName.orEmpty(),
                    initialPhoneNumber = profile?.phoneNumber.orEmpty(),
                    initialAvatarPath = profile?.avatarPath.orEmpty(),
                    currentLanguage = currentLanguage,
                    onSelectLanguage = { lang ->
                        onChangeLanguage(lang)
                        viewModel.updateLanguageCode(lang.code)
                    },
                    onRegister = { name, phone, avatarPath ->
                        viewModel.registerProfile(name, phone, avatarPath)
                    },
                )
            } else {
                MajdMainScaffold(
                    viewModel = viewModel,
                    profile = profile,
                    currentLanguage = currentLanguage,
                    onSelectLanguage = { lang ->
                        onChangeLanguage(lang)
                        viewModel.updateLanguageCode(lang.code)
                    },
                    audioController = audioController,
                    audioState = audioState,
                )
            }
        }
    }
}

@Composable
private fun MajdMainScaffold(
    viewModel: SalonViewModel,
    profile: com.example.data.UserProfile,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    audioController: SalonAudioController,
    audioState: com.example.audio.AudioPlaybackState,
) {
    val context = LocalContext.current
    val isEn = currentLanguage == AppLanguage.ENGLISH
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val showBookingScreen by viewModel.showBookingScreen.collectAsStateWithLifecycle()
    val activeCategorySheet by viewModel.activeCategorySheet.collectAsStateWithLifecycle()
    val showNotificationsSheet by viewModel.showNotificationsSheet.collectAsStateWithLifecycle()
    val showMusicSheet by viewModel.showMusicSheet.collectAsStateWithLifecycle()
    val selectedGalleryCategory by viewModel.selectedGalleryCategory.collectAsStateWithLifecycle()
    val bookingDraft by viewModel.bookingDraft.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val musicTracksState by viewModel.musicTracksState.collectAsStateWithLifecycle()
    val galleryLikes by viewModel.galleryLikesState.collectAsStateWithLifecycle()
    val galleryViews by viewModel.galleryViewsState.collectAsStateWithLifecycle()
    val galleryComments by viewModel.galleryCommentsState.collectAsStateWithLifecycle()
    val galleryRatings by viewModel.galleryRatingsState.collectAsStateWithLifecycle()
    val customGalleryItems by viewModel.customGalleryItemsState.collectAsStateWithLifecycle()
    val priceOverrides by viewModel.priceOverridesMapState.collectAsStateWithLifecycle()
    val mediaOverrides by viewModel.mediaOverridesMapState.collectAsStateWithLifecycle()
    val offerOverrides by viewModel.offerOverridesMapState.collectAsStateWithLifecycle()

    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val musicTracks = (musicTracksState as? UiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { !it.readFlag }

    var showWhatsAppDialog by remember { mutableStateOf(false) }
    var pendingWhatsAppMessage by remember { mutableStateOf<String?>(null) }
    var showPricePlanSheet by remember { mutableStateOf(false) }
    var mediaOffersSheetTab by remember { mutableStateOf<MediaEditorTab?>(null) }

    val effectiveSalonPhone = profile.salonWhatsappNumber
        .ifBlank { WhatsAppHelper.DEFAULT_SALON_PHONE }

    val openWhatsAppWithFallback: (String?) -> Unit = { customMessage ->
        val defaultMsg = customMessage ?: if (isEn) {
            "Hello Sham Al Majd Salon, my name is ${profile.displayName}. I would like to inquire about booking."
        } else {
            "مرحباً صالون شام المجد، أنا ${profile.displayName}. أود الاستفسار عن الخدمات والمواعيد."
        }
        val launched = WhatsAppHelper.openWhatsAppChat(context, effectiveSalonPhone, defaultMsg)
        if (!launched) {
            viewModel.showMessage(
                if (isEn) "Could not open WhatsApp. Check the installed app."
                else "تعذّر فتح واتساب. تأكدي من تثبيت التطبيق على جهازك."
            )
        }
    }

    val callSalon: () -> Unit = {
        val launched = WhatsAppHelper.openPhoneDialer(context, effectiveSalonPhone)
        if (!launched) {
            viewModel.showMessage(
                if (isEn) "Could not open phone dialer."
                else "تعذّر فتح تطبيق الاتصال على الجهاز."
            )
        }
    }

    val openLocation: () -> Unit = {
        val launched = WhatsAppHelper.openSalonLocation(context)
        if (!launched) {
            viewModel.showMessage(
                if (isEn) "Could not open Google Maps."
                else "تعذّر فتح خرائط جوجل حالياً."
            )
        }
    }

    LaunchedEffect(profile.preferredVolume) {
        audioController.setVolume(profile.preferredVolume.toFloat())
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    val musicPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: Exception) {}
            val title = queryDisplayName(context, uri) ?: "مقطع موسيقي جديد"
            val durationSec = queryDurationSec(context, uri)
            viewModel.addLocalMusicTrack(title, uri.toString(), durationSec)
            viewModel.setMusicSheetVisible(true)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!showBookingScreen) {
                MajdBottomBar(
                    activeTab = activeTab,
                    onSelectTab = viewModel::selectTab,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (showBookingScreen) {
                BookingScreen(
                    draft = bookingDraft,
                    mediaOverrides = mediaOverrides,
                    onBack = viewModel::closeBookingScreen,
                    onToggleService = viewModel::toggleServiceInDraft,
                    onAddMoreFromCategory = viewModel::openCategorySheet,
                    onSelectDate = viewModel::selectDateIndex,
                    onSelectStartTime = viewModel::selectStartTime,
                    onSelectSpecialist = viewModel::selectSpecialist,
                    onToggleBesties = viewModel::toggleBesties,
                    onFriendNameChange = viewModel::updateFriendName,
                    onNotesChange = viewModel::updateNotes,
                    onConfirmBooking = viewModel::confirmBooking,
                )
            } else {
                when (activeTab) {
                    MainTab.HOME -> HomeScreen(
                        clientName = profile.displayName,
                        avatarPath = profile.avatarPath,
                        loyaltyPoints = profile.loyaltyPoints,
                        unreadNotifications = unreadCount,
                        musicPlaying = audioState.playing,
                        salonContactNumber = effectiveSalonPhone,
                        draft = bookingDraft,
                        mediaOverrides = mediaOverrides,
                        offerOverrides = offerOverrides,
                        onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) },
                        onOpenMusicSheet = { viewModel.setMusicSheetVisible(true) },
                        onOpenWhatsApp = openWhatsAppWithFallback,
                        onCallSalon = callSalon,
                        onOpenLocation = openLocation,
                        onOpenMediaOffersEditor = { tab -> mediaOffersSheetTab = tab },
                        onCategoryClick = viewModel::openCategorySheet,
                        onBookRoyalBridal = { viewModel.openBookingWithService("bridal_royal") },
                        onBookBesties = { viewModel.openBookingScreen(enableBesties = true) },
                        onToggleService = viewModel::toggleServiceInDraft,
                        onOpenBooking = { viewModel.openBookingScreen() },
                    )
                    MainTab.BOOKINGS -> BookingsHistoryScreen(
                        bookingsState = bookingsState,
                        onBookNewClick = { viewModel.openBookingScreen() },
                        onMarkCompleted = { viewModel.markBookingStatus(it, BookingStatus.COMPLETED) },
                        onCancelBooking = { viewModel.markBookingStatus(it, BookingStatus.CANCELLED) },
                        onDeleteBooking = viewModel::deleteBooking,
                    )
                    MainTab.GALLERY -> GalleryScreen(
                        currentUser = profile,
                        selectedCategory = selectedGalleryCategory,
                        customItems = customGalleryItems,
                        allLikes = galleryLikes,
                        allViews = galleryViews,
                        allComments = galleryComments,
                        allRatings = galleryRatings,
                        mediaOverrides = mediaOverrides,
                        onSelectCategory = viewModel::selectGalleryCategory,
                        onToggleLike = { itemId -> viewModel.toggleGalleryLike(itemId, profile) },
                        onRecordView = { itemId -> viewModel.recordGalleryView(itemId, profile) },
                        onAddComment = { itemId, text -> viewModel.addGalleryComment(itemId, text, profile) },
                        onDeleteComment = viewModel::deleteGalleryComment,
                        onRateItem = { itemId, stars -> viewModel.rateGalleryItem(itemId, stars, profile) },
                        onPublishStatus = { title, caption, cat, spec, mediaPath, isVideo ->
                            viewModel.publishGalleryStatus(
                                titleAr = title,
                                caption = caption,
                                category = cat,
                                specialistName = spec,
                                linkedServiceId = "bridal_royal",
                                imagePath = mediaPath,
                                isVideo = isVideo,
                                profile = profile,
                            )
                        },
                        onDownloadItem = { item ->
                            val saved = ProfileImageHelper.saveGalleryItemToDevice(context, item)
                            viewModel.showMessage(
                                if (saved) {
                                    if (isEn) "Saved to device gallery!" else "تم تنزيل الحالة وحفظها في معرض الجهاز!"
                                } else {
                                    if (isEn) "Could not save media on this device." else "تعذّر تنزيل الملف على هذا الجهاز."
                                }
                            )
                        },
                        onDeleteCustomStatus = viewModel::deleteCustomGalleryItem,
                        onBookService = { serviceId -> viewModel.openBookingWithService(serviceId) },
                        onAskWhatsApp = { msg -> openWhatsAppWithFallback(msg) },
                    )
                    MainTab.ACCOUNT -> AccountAndMusicScreen(
                        displayName = profile.displayName,
                        phoneNumber = profile.phoneNumber,
                        avatarPath = profile.avatarPath,
                        profile = profile,
                        unreadNotifications = unreadCount,
                        tracksCount = musicTracks.size,
                        customizedPricesCount = priceOverrides.size,
                        customizedMediaOffersCount = mediaOverrides.size + offerOverrides.size,
                        audioState = audioState,
                        currentLanguage = currentLanguage,
                        onSelectLanguage = onSelectLanguage,
                        onUpdateContactInfo = viewModel::updateContactInfo,
                        onUpdateAvatarPath = viewModel::updateAvatarPath,
                        onOpenWhatsApp = { openWhatsAppWithFallback(null) },
                        onCallSalon = callSalon,
                        onOpenLocation = openLocation,
                        onEditWhatsAppNumber = {
                            pendingWhatsAppMessage = null
                            showWhatsAppDialog = true
                        },
                        onOpenPricePlanEditor = { showPricePlanSheet = true },
                        onOpenMediaOffersEditor = { mediaOffersSheetTab = MediaEditorTab.CATEGORIES },
                        onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) },
                        onOpenMusicSheet = { viewModel.setMusicSheetVisible(true) },
                        onToggleAmbientMusic = { audioController.toggleAmbient() },
                        onAddMusicClick = { musicPickerLauncher.launch(arrayOf("audio/*")) },
                        onSignOut = {
                            audioController.stopAll()
                            viewModel.signOut()
                        },
                    )
                }
            }
        }
    }

    if (showWhatsAppDialog) {
        var waInput by remember(effectiveSalonPhone) {
            mutableStateOf(effectiveSalonPhone)
        }
        AlertDialog(
            onDismissRequest = {
                showWhatsAppDialog = false
                pendingWhatsAppMessage = null
            },
            title = {
                Text(if (isEn) "Salon WhatsApp Number" else "رقم واتساب الصالون")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (isEn) {
                            "Enter the salon WhatsApp number with country code (e.g. +966501234567) to start chatting directly."
                        } else {
                            "أدخلي رقم واتساب الصالون مع رمز الدولة (مثال: +966501234567 أو +2010XXXXXXXX) لفتح الدردشة مباشرة."
                        }
                    )
                    OutlinedTextField(
                        value = waInput,
                        onValueChange = { raw ->
                            waInput = raw.filter { it.isDigit() || it == '+' }.take(20)
                        },
                        label = { Text(if (isEn) "WhatsApp Number" else "رقم الواتساب") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pending = pendingWhatsAppMessage
                        viewModel.updateSalonWhatsappNumber(waInput) {
                            showWhatsAppDialog = false
                            pendingWhatsAppMessage = null
                            if (pending != null) {
                                val launched = WhatsAppHelper.openWhatsAppChat(context, waInput, pending)
                                if (!launched) {
                                    viewModel.showMessage(
                                        if (isEn) "Number saved. Install WhatsApp to start chatting."
                                        else "تم حفظ الرقم بنجاح. تأكدي من توفر تطبيق واتساب لبدء الدردشة."
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        if (pendingWhatsAppMessage != null) {
                            if (isEn) "Save & Open Chat" else "حفظ وفتح واتساب"
                        } else {
                            if (isEn) "Save" else "حفظ"
                        },
                        color = MajdGoldDeep,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showWhatsAppDialog = false
                        pendingWhatsAppMessage = null
                    }
                ) {
                    Text(if (isEn) "Cancel" else "إلغاء")
                }
            },
        )
    }

    if (showPricePlanSheet) {
        PricePlanEditorSheet(
            priceOverrides = priceOverrides,
            ownerName = profile.displayName.ifBlank { "المالك" },
            onSaveOverride = viewModel::saveOwnerPriceOverride,
            onResetService = viewModel::resetOwnerServicePrice,
            onResetAll = viewModel::resetAllOwnerPrices,
            onDismiss = { showPricePlanSheet = false },
        )
    }

    mediaOffersSheetTab?.let { initialTab ->
        MediaAndOffersEditorSheet(
            mediaOverrides = mediaOverrides,
            offerOverrides = offerOverrides,
            initialTab = initialTab,
            onSaveMedia = viewModel::saveOwnerMediaOverride,
            onResetMedia = viewModel::resetOwnerMediaOverride,
            onResetAllMedia = { viewModel.resetAllOwnerMedia(context) },
            onSaveOffer = viewModel::saveOwnerOfferOverride,
            onResetOffer = viewModel::resetOwnerOfferOverride,
            onDismiss = { mediaOffersSheetTab = null },
        )
    }

    activeCategorySheet?.let { categoryId ->
        CategoryServicesSheet(
            categoryId = categoryId,
            selectedServiceIds = bookingDraft.selectedServiceIds,
            priceOverrides = priceOverrides,
            mediaOverrides = mediaOverrides,
            onToggleService = viewModel::toggleServiceInDraft,
            onProceedToBooking = {
                viewModel.openCategorySheet(null)
                viewModel.openBookingScreen()
            },
            onDismiss = { viewModel.openCategorySheet(null) },
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notifications = notifications,
            onMarkRead = viewModel::markNotificationRead,
            onDismiss = { viewModel.setNotificationsSheetVisible(false) },
        )
    }

    if (showMusicSheet) {
        MusicPlayerSheet(
            audioState = audioState,
            tracks = musicTracks,
            onToggleAmbient = { audioController.toggleAmbient() },
            onPlayTrack = { track ->
                audioController.playUserTrack(
                    trackId = track.id,
                    title = track.title,
                    artist = track.artist,
                    uriString = track.contentUri,
                )
            },
            onVolumeChange = { audioController.setVolume(it) },
            onVolumeChangeFinished = { viewModel.savePreferredVolume(it) },
            onAddMusicClick = { musicPickerLauncher.launch(arrayOf("audio/*")) },
            onDeleteTrack = viewModel::deleteMusicTrack,
            onDismiss = { viewModel.setMusicSheetVisible(false) },
        )
    }
}

private fun queryDisplayName(context: android.content.Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                cursor.getString(idx)?.substringBeforeLast(".")
            } else {
                null
            }
        }
    } catch (_: Exception) {
        null
    }
}

private fun queryDurationSec(context: android.content.Context, uri: Uri): Long {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        ms / 1000L
    } catch (_: Exception) {
        0L
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }
}
