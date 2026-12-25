package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.DateOption
import com.example.data.GalleryCategoryId
import com.example.data.GalleryCommentRecord
import com.example.data.GalleryItem
import com.example.data.GalleryLikeRecord
import com.example.data.GalleryRatingRecord
import com.example.data.GalleryViewRecord
import com.example.data.MusicTrack
import com.example.data.OfferOverride
import com.example.data.SalonCatalog
import com.example.data.SalonNotification
import com.example.data.SalonRepository
import com.example.data.SalonService
import com.example.data.ServiceCategoryId
import com.example.data.ServicePriceOverride
import com.example.data.Specialist
import com.example.data.TimeSlotOption
import com.example.data.UiState
import com.example.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val labelAr: String) {
    HOME("الرئيسية"),
    BOOKINGS("الحجوزات"),
    GALLERY("المعرض"),
    ACCOUNT("حسابي"),
}

data class BookingDraft(
    val selectedServiceIds: List<String> = emptyList(),
    val selectedSpecialistId: String = SalonCatalog.specialists.first().id,
    val selectedDateIndex: Int = 1,
    val selectedStartMinutes: Int = 16 * 60 + 30,
    val bestiesEnabled: Boolean = false,
    val friendName: String = "",
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val priceOverrides: Map<String, ServicePriceOverride> = emptyMap(),
) {
    val selectedServices: List<SalonService>
        get() = selectedServiceIds.mapNotNull { id ->
            val base = SalonCatalog.findService(id) ?: return@mapNotNull null
            val ov = priceOverrides[id]
            if (ov != null) {
                base.copy(
                    priceSar = ov.priceSar,
                    bridalDiscountPercent = ov.discountPercent,
                    ownerCustomized = true,
                )
            } else base
        }

    val selectedSpecialist: Specialist
        get() = SalonCatalog.specialists.firstOrNull { it.id == selectedSpecialistId }
            ?: SalonCatalog.specialists.first()

    val selectedDate: DateOption
        get() = SalonCatalog.upcomingDates.getOrElse(selectedDateIndex) { SalonCatalog.upcomingDates.first() }

    val totalDurationMinutes: Int
        get() = selectedServices.sumOf { it.durationMinutes }

    val availableSlots: List<TimeSlotOption>
        get() = SalonCatalog.buildAvailableSlots(totalDurationMinutes)

    val effectiveStartMinutes: Int
        get() {
            val slots = availableSlots
            val chosen = slots.firstOrNull { it.minutesFromMidnight == selectedStartMinutes && it.available }
            return chosen?.minutesFromMidnight
                ?: slots.firstOrNull { it.available }?.minutesFromMidnight
                ?: selectedStartMinutes
        }

    val startTimeLabel: String
        get() = SalonCatalog.formatTimeAr(effectiveStartMinutes)

    val endTimeLabel: String
        get() = SalonCatalog.formatTimeAr(effectiveStartMinutes + totalDurationMinutes.coerceAtLeast(30))

    val baseSubtotal: Int
        get() = selectedServices.sumOf { it.priceSar }

    val bridalDiscount: Int
        get() = selectedServices.sumOf { (it.priceSar * it.bridalDiscountPercent) / 100 }

    val subtotalBeforeBesties: Int
        get() = (baseSubtotal - bridalDiscount).coerceAtLeast(0)

    val bestiesDiscount: Int
        get() = if (bestiesEnabled) (subtotalBeforeBesties * 15) / 100 else 0

    val totalPrice: Int
        get() = if (bestiesEnabled) {
            (subtotalBeforeBesties * 2) - bestiesDiscount
        } else {
            subtotalBeforeBesties
        }

    val originalPrice: Int
        get() = if (bestiesEnabled) baseSubtotal * 2 else baseSubtotal

    val totalDiscount: Int
        get() = if (bestiesEnabled) (bridalDiscount * 2) + bestiesDiscount else bridalDiscount

    val loyaltyPointsPreview: Int
        get() = (totalPrice / 10).coerceAtLeast(if (selectedServices.isNotEmpty()) 15 else 0)
}

class SalonViewModel(
    private val repository: SalonRepository,
) : ViewModel() {

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _showBookingScreen = MutableStateFlow(false)
    val showBookingScreen: StateFlow<Boolean> = _showBookingScreen.asStateFlow()

    private val _activeCategorySheet = MutableStateFlow<ServiceCategoryId?>(null)
    val activeCategorySheet: StateFlow<ServiceCategoryId?> = _activeCategorySheet.asStateFlow()

    private val _showNotificationsSheet = MutableStateFlow(false)
    val showNotificationsSheet: StateFlow<Boolean> = _showNotificationsSheet.asStateFlow()

    private val _showMusicSheet = MutableStateFlow(false)
    val showMusicSheet: StateFlow<Boolean> = _showMusicSheet.asStateFlow()

    private val _selectedGalleryCategory = MutableStateFlow(GalleryCategoryId.ALL)
    val selectedGalleryCategory: StateFlow<GalleryCategoryId> = _selectedGalleryCategory.asStateFlow()

    private val _bookingDraft = MutableStateFlow(BookingDraft())
    val bookingDraft: StateFlow<BookingDraft> = _bookingDraft.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { emit(UiState.Error(it.localizedMessage ?: "تعذّر تحميل الملف الشخصي")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookingsState: StateFlow<UiState<List<Booking>>> = repository.observeBookings()
        .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
        .catch { emit(UiState.Error(it.localizedMessage ?: "تعذّر تحميل الحجوزات")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<SalonNotification>>> =
        repository.observeNotifications()
            .map<List<SalonNotification>, UiState<List<SalonNotification>>> { UiState.Success(it) }
            .catch { emit(UiState.Error(it.localizedMessage ?: "تعذّر تحميل الإشعارات")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val musicTracksState: StateFlow<UiState<List<MusicTrack>>> =
        repository.observeMusicTracks()
            .map<List<MusicTrack>, UiState<List<MusicTrack>>> { UiState.Success(it) }
            .catch { emit(UiState.Error(it.localizedMessage ?: "تعذّر تحميل المقاطع")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val galleryLikesState: StateFlow<List<GalleryLikeRecord>> =
        repository.observeGalleryLikes()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val galleryViewsState: StateFlow<List<GalleryViewRecord>> =
        repository.observeGalleryViews()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val galleryCommentsState: StateFlow<List<GalleryCommentRecord>> =
        repository.observeGalleryComments()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val galleryRatingsState: StateFlow<List<GalleryRatingRecord>> =
        repository.observeGalleryRatings()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customGalleryItemsState: StateFlow<List<GalleryItem>> =
        repository.observeCustomGalleryItems()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val priceOverridesMapState: StateFlow<Map<String, ServicePriceOverride>> =
        repository.observeServicePriceOverrides()
            .map { list -> list.associateBy { it.serviceId } }
            .catch { emit(emptyMap()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val mediaOverridesMapState: StateFlow<Map<String, String>> =
        repository.observeMediaOverrides()
            .catch { emit(emptyMap()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val offerOverridesMapState: StateFlow<Map<String, OfferOverride>> =
        repository.observeOfferOverrides()
            .catch { emit(emptyMap()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    init {
        viewModelScope.launch {
            priceOverridesMapState.collect { overrides ->
                _bookingDraft.update { it.copy(priceOverrides = overrides) }
            }
        }
    }

    fun registerProfile(displayName: String, phoneNumber: String, avatarPath: String) {
        viewModelScope.launch {
            repository.registerOrSignIn(displayName, phoneNumber, avatarPath)
                .onSuccess {
                    _activeTab.value = MainTab.HOME
                    _showBookingScreen.value = false
                    _toastMessage.value = "أهلاً بكِ يا $displayName في صالون شام المجد!"
                }
                .onFailure {
                    _toastMessage.value = "تعذّر حفظ بيانات الملف الشخصي"
                }
        }
    }

    fun updateContactInfo(displayName: String, phoneNumber: String) {
        if (displayName.isBlank()) {
            _toastMessage.value = "يرجى إدخال اسم المستخدم"
            return
        }
        val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' }
        if (cleanPhone.count { it.isDigit() } < 8) {
            _toastMessage.value = "يرجى إدخال رقم هاتف صحيح"
            return
        }
        viewModelScope.launch {
            repository.updateContactInfo(displayName.trim(), cleanPhone)
                .onSuccess { _toastMessage.value = "تم تحديث الاسم ورقم الهاتف بنجاح" }
                .onFailure { _toastMessage.value = "تعذّر تحديث البيانات" }
        }
    }

    fun updateAvatarPath(avatarPath: String) {
        viewModelScope.launch {
            repository.updateAvatarPath(avatarPath)
                .onSuccess {
                    _toastMessage.value = if (avatarPath.isBlank()) {
                        "تمت إزالة الصورة الشخصية"
                    } else {
                        "تم تحديث الصورة الشخصية بنجاح"
                    }
                }
        }
    }

    fun updateSalonWhatsappNumber(number: String, onSaved: () -> Unit = {}) {
        val digits = number.filter { it.isDigit() }
        if (digits.length < 8) {
            _toastMessage.value = "يرجى إدخال رقم واتساب صحيح مع رمز الدولة"
            return
        }
        viewModelScope.launch {
            repository.updateSalonWhatsappNumber(number)
                .onSuccess {
                    _toastMessage.value = "تم حفظ رقم واتساب الصالون بنجاح"
                    onSaved()
                }
                .onFailure {
                    _toastMessage.value = "تعذّر حفظ رقم واتساب"
                }
        }
    }

    fun toggleGalleryLike(itemId: String, profile: UserProfile) {
        viewModelScope.launch {
            repository.toggleGalleryLike(itemId, profile)
        }
    }

    fun recordGalleryView(itemId: String, profile: UserProfile) {
        viewModelScope.launch {
            repository.recordGalleryView(itemId, profile)
        }
    }

    fun addGalleryComment(itemId: String, text: String, profile: UserProfile) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addGalleryComment(itemId, text, profile)
                .onSuccess { _toastMessage.value = "تمت إضافة تعليقك بنجاح" }
                .onFailure { _toastMessage.value = "تعذّر حفظ التعليق" }
        }
    }

    fun deleteGalleryComment(commentId: String) {
        viewModelScope.launch {
            repository.deleteGalleryComment(commentId)
                .onSuccess { _toastMessage.value = "تم حذف التعليق" }
        }
    }

    fun rateGalleryItem(itemId: String, stars: Int, profile: UserProfile) {
        viewModelScope.launch {
            repository.rateGalleryItem(itemId, stars, profile)
                .onSuccess { _toastMessage.value = "شكراً لتقييمك ($stars/5)!" }
        }
    }

    fun publishGalleryStatus(
        titleAr: String,
        caption: String,
        category: GalleryCategoryId,
        specialistName: String,
        linkedServiceId: String,
        imagePath: String,
        isVideo: Boolean,
        profile: UserProfile,
    ) {
        viewModelScope.launch {
            repository.publishGalleryStatus(
                titleAr = titleAr,
                caption = caption,
                category = category,
                specialistName = specialistName,
                linkedServiceId = linkedServiceId,
                imagePath = imagePath,
                isVideo = isVideo,
                profile = profile,
            ).onSuccess {
                _toastMessage.value = if (isVideo) {
                    "تم تنزيل الفيديو في المعرض بنجاح!"
                } else {
                    "تم تنزيل الحالة في المعرض بنجاح!"
                }
            }.onFailure {
                _toastMessage.value = "تعذّر نشر الحالة في المعرض"
            }
        }
    }

    fun deleteCustomGalleryItem(item: GalleryItem) {
        viewModelScope.launch {
            repository.deleteCustomGalleryItem(item.id)
                .onSuccess {
                    com.example.util.ProfileImageHelper.deleteGalleryImage(item.localImagePath)
                    _toastMessage.value = "تم حذف الحالة من المعرض"
                }
        }
    }

    fun saveOwnerPriceOverride(
        serviceId: String,
        priceSar: Int,
        discountPercent: Int,
        ownerName: String,
    ) {
        viewModelScope.launch {
            repository.saveServicePriceOverride(serviceId, priceSar, discountPercent, ownerName)
                .onSuccess { _toastMessage.value = "تم تحديث خطة السعر بنجاح" }
                .onFailure { _toastMessage.value = "تعذّر حفظ السعر الجديد" }
        }
    }

    fun resetOwnerServicePrice(serviceId: String) {
        viewModelScope.launch {
            repository.resetServicePrice(serviceId)
                .onSuccess { _toastMessage.value = "تمت استعادة السعر الافتراضي" }
        }
    }

    fun resetAllOwnerPrices() {
        viewModelScope.launch {
            repository.resetAllServicePrices()
                .onSuccess { _toastMessage.value = "تمت استعادة جميع الأسعار الافتراضية" }
        }
    }

    fun saveOwnerMediaOverride(slotKey: String, localImagePath: String) {
        viewModelScope.launch {
            repository.saveMediaOverride(slotKey, localImagePath)
                .onSuccess { _toastMessage.value = "تم تبديل الصورة بنجاح!" }
                .onFailure { _toastMessage.value = "تعذّر حفظ الصورة الجديدة" }
        }
    }

    fun resetOwnerMediaOverride(slotKey: String) {
        viewModelScope.launch {
            repository.resetMediaOverride(slotKey)
                .onSuccess { oldPath ->
                    if (!oldPath.isNullOrBlank()) {
                        com.example.util.ProfileImageHelper.deleteGalleryImage(oldPath)
                    }
                    _toastMessage.value = "تمت استعادة الصورة الافتراضية"
                }
        }
    }

    fun resetAllOwnerMedia(context: android.content.Context) {
        viewModelScope.launch {
            repository.resetAllMediaOverrides()
                .onSuccess {
                    com.example.util.ProfileImageHelper.clearAllOwnerMedia(context)
                    _toastMessage.value = "تمت استعادة جميع الصور الافتراضية"
                }
        }
    }

    fun saveOwnerOfferOverride(
        offerKey: String,
        titleAr: String,
        subtitleAr: String,
        badgeText: String,
        localImagePath: String,
    ) {
        viewModelScope.launch {
            repository.saveOfferOverride(offerKey, titleAr, subtitleAr, badgeText, localImagePath)
                .onSuccess { _toastMessage.value = "تم تحديث العرض بنجاح!" }
                .onFailure { _toastMessage.value = "تعذّر حفظ تعديل العرض" }
        }
    }

    fun resetOwnerOfferOverride(offerKey: String) {
        viewModelScope.launch {
            repository.resetOfferOverride(offerKey)
                .onSuccess { oldPath ->
                    if (!oldPath.isNullOrBlank()) {
                        com.example.util.ProfileImageHelper.deleteGalleryImage(oldPath)
                    }
                    _toastMessage.value = "تمت استعادة العرض الافتراضي"
                }
        }
    }

    fun updateLanguageCode(languageCode: String) {
        viewModelScope.launch {
            repository.updateLanguageCode(languageCode)
        }
    }

    fun showMessage(message: String) {
        _toastMessage.value = message
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOutLocally()
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        _showBookingScreen.value = false
    }

    fun openCategorySheet(categoryId: ServiceCategoryId?) {
        _activeCategorySheet.value = categoryId
    }

    fun setNotificationsSheetVisible(visible: Boolean) {
        _showNotificationsSheet.value = visible
    }

    fun setMusicSheetVisible(visible: Boolean) {
        _showMusicSheet.value = visible
    }

    fun selectGalleryCategory(category: GalleryCategoryId) {
        _selectedGalleryCategory.value = category
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun toggleServiceInDraft(serviceId: String) {
        _bookingDraft.update { draft ->
            val current = draft.selectedServiceIds
            val updated = if (current.contains(serviceId)) {
                current.filterNot { it == serviceId }
            } else if (current.size < 15) {
                current + serviceId
            } else {
                _toastMessage.value = "الحد الأقصى 15 خدمة في الحجز الواحد"
                current
            }
            val service = SalonCatalog.findService(serviceId)
            val suggestedSpecialist = if (updated.size == 1 && service != null) {
                SalonCatalog.specialists.firstOrNull { it.primaryCategory == service.categoryId }?.id
                    ?: draft.selectedSpecialistId
            } else {
                draft.selectedSpecialistId
            }
            draft.copy(selectedServiceIds = updated, selectedSpecialistId = suggestedSpecialist)
        }
    }

    fun openBookingWithService(serviceId: String, enableBesties: Boolean = false) {
        val service = SalonCatalog.findService(serviceId)
        _bookingDraft.update { draft ->
            val ids = if (draft.selectedServiceIds.contains(serviceId)) {
                draft.selectedServiceIds
            } else if (draft.selectedServiceIds.size < 15) {
                draft.selectedServiceIds + serviceId
            } else {
                draft.selectedServiceIds
            }
            val specialistId = service?.let { s ->
                SalonCatalog.specialists.firstOrNull { it.primaryCategory == s.categoryId }?.id
            } ?: draft.selectedSpecialistId
            draft.copy(
                selectedServiceIds = ids,
                selectedSpecialistId = specialistId,
                bestiesEnabled = enableBesties || draft.bestiesEnabled,
            )
        }
        _activeCategorySheet.value = null
        _showBookingScreen.value = true
    }

    fun openBookingScreen(enableBesties: Boolean = false) {
        _bookingDraft.update { draft ->
            val ids = if (draft.selectedServiceIds.isEmpty()) {
                listOf("hair_cut_style")
            } else {
                draft.selectedServiceIds
            }
            draft.copy(
                selectedServiceIds = ids,
                bestiesEnabled = enableBesties || draft.bestiesEnabled,
            )
        }
        _showBookingScreen.value = true
    }

    fun closeBookingScreen() {
        _showBookingScreen.value = false
    }

    fun selectSpecialist(specialistId: String) {
        _bookingDraft.update { it.copy(selectedSpecialistId = specialistId) }
    }

    fun selectDateIndex(index: Int) {
        _bookingDraft.update { it.copy(selectedDateIndex = index.coerceIn(0, SalonCatalog.upcomingDates.lastIndex)) }
    }

    fun selectStartTime(minutes: Int) {
        _bookingDraft.update { it.copy(selectedStartMinutes = minutes) }
    }

    fun toggleBesties(enabled: Boolean) {
        _bookingDraft.update { it.copy(bestiesEnabled = enabled) }
    }

    fun updateFriendName(name: String) {
        _bookingDraft.update { it.copy(friendName = name.take(80)) }
    }

    fun updateNotes(notes: String) {
        _bookingDraft.update { it.copy(notes = notes.take(400)) }
    }

    fun confirmBooking() {
        val draft = _bookingDraft.value
        if (draft.isSubmitting) return
        if (draft.selectedServices.isEmpty()) {
            _toastMessage.value = "اختاري خدمة واحدة على الأقل لإتمام الحجز"
            return
        }
        if (draft.bestiesEnabled && draft.friendName.isBlank()) {
            _toastMessage.value = "أدخلي اسم صديقتك أو أختك للاستفادة من باقة الصديقات"
            return
        }
        _bookingDraft.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val summary = draft.selectedServices.joinToString(" + ") { it.nameAr }
            val primaryCategory = SalonCatalog.categoryTitle(draft.selectedServices.first().categoryId)
            val result = repository.createBooking(
                serviceIds = draft.selectedServiceIds,
                serviceSummary = summary,
                categoryName = primaryCategory,
                specialistId = draft.selectedSpecialist.id,
                specialistName = draft.selectedSpecialist.nameAr,
                appointmentDate = draft.selectedDate.isoDate,
                dateDisplay = draft.selectedDate.fullDisplayAr,
                startTimeLabel = draft.startTimeLabel,
                endTimeLabel = draft.endTimeLabel,
                totalDurationMinutes = draft.totalDurationMinutes,
                originalPrice = draft.originalPrice,
                discountAmount = draft.totalDiscount,
                totalPrice = draft.totalPrice,
                bestiesIncluded = draft.bestiesEnabled,
                friendName = draft.friendName,
                loyaltyPointsEarned = draft.loyaltyPointsPreview,
                notes = draft.notes,
            )
            result.onSuccess {
                _bookingDraft.value = BookingDraft()
                _showBookingScreen.value = false
                _activeTab.value = MainTab.BOOKINGS
                _toastMessage.value = "تم تأكيد حجزك بنجاح وحفظ موعدك المتواصل!"
            }.onFailure { err ->
                _bookingDraft.update { it.copy(isSubmitting = false) }
                _toastMessage.value = err.localizedMessage ?: "تعذّر حفظ الحجز، حاولي مجدداً"
            }
        }
    }

    fun markBookingStatus(booking: Booking, status: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatus(booking.id, status, booking.serviceSummary)
                .onSuccess {
                    _toastMessage.value = if (status == BookingStatus.COMPLETED) {
                        "تم تسجيل الجلسة كمكتملة"
                    } else {
                        "تم إلغاء الموعد"
                    }
                }
                .onFailure { _toastMessage.value = "تعذّر تحديث حالة الحجز" }
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
                .onSuccess { _toastMessage.value = "تم حذف السجل" }
                .onFailure { _toastMessage.value = "تعذّر حذف الحجز" }
        }
    }

    fun markNotificationRead(notification: SalonNotification) {
        if (notification.readFlag) return
        viewModelScope.launch {
            repository.markNotificationRead(notification.id)
        }
    }

    fun addLocalMusicTrack(title: String, uriString: String, durationSec: Long) {
        viewModelScope.launch {
            repository.addMusicTrack(
                title = title,
                artist = "مكتبتي الخاصة",
                contentUri = uriString,
                durationSec = durationSec,
            ).onSuccess {
                _toastMessage.value = "تمت إضافة المقطع إلى موسيقى الصالون"
            }.onFailure {
                _toastMessage.value = "تعذّر حفظ المقطع الموسيقي"
            }
        }
    }

    fun deleteMusicTrack(trackId: String) {
        viewModelScope.launch {
            repository.deleteMusicTrack(trackId)
                .onSuccess { _toastMessage.value = "تم حذف المقطع" }
                .onFailure { _toastMessage.value = "تعذّر حذف المقطع" }
        }
    }

    fun savePreferredVolume(volume: Float) {
        viewModelScope.launch {
            repository.updatePreferredVolume(volume.toDouble())
        }
    }
}
