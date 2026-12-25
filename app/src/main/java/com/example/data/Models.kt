package com.example.data

import androidx.annotation.DrawableRes

enum class ServiceCategoryId {
    HAIR,
    SKINCARE,
    MAKEUP,
    NAILS,
    BRIDAL,
}

enum class GalleryCategoryId(val titleAr: String) {
    ALL("الكل"),
    HIJAB("لفات الطرح والحجاب"),
    MAKEUP("المكياج"),
    HAIR("التسريحات والشعر"),
    BRIDAL("إطلالات العرايس"),
    NAILS("الأظافر");

    companion object {
        fun fromName(name: String): GalleryCategoryId =
            entries.firstOrNull { it.name == name } ?: MAKEUP
    }
}

enum class BookingStatus(val labelAr: String) {
    CONFIRMED("مؤكد"),
    COMPLETED("مكتمل"),
    CANCELLED("ملغى");

    companion object {
        fun fromRaw(raw: String): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: CONFIRMED
    }
}

enum class NotificationType {
    BOOKING_CONFIRMED,
    SESSION_REMINDER,
    LOYALTY_REWARD,
    BESTIES_OFFER,
    BOOKING_CANCELLED,
    BOOKING_COMPLETED;

    companion object {
        fun fromRaw(raw: String): NotificationType =
            entries.firstOrNull { it.name == raw } ?: BOOKING_CONFIRMED
    }
}

// --- Static Catalog Domain Models ---

data class ServiceCategory(
    val id: ServiceCategoryId,
    val titleAr: String,
    val subtitleAr: String,
    @DrawableRes val imageRes: Int,
)

data class SalonService(
    val id: String,
    val categoryId: ServiceCategoryId,
    val nameAr: String,
    val descriptionAr: String,
    val priceSar: Int,
    val durationMinutes: Int,
    val rating: Double,
    val reviewCount: Int,
    @DrawableRes val imageRes: Int,
    val popular: Boolean = false,
    val bridalDiscountPercent: Int = 0,
    val ownerCustomized: Boolean = false,
)

data class Specialist(
    val id: String,
    val nameAr: String,
    val titleAr: String,
    val primaryCategory: ServiceCategoryId,
    val rating: Double,
    val reviewCount: Int,
    val initials: String,
    @DrawableRes val portraitRes: Int? = null,
)

data class GalleryItem(
    val id: String,
    val titleAr: String,
    val category: GalleryCategoryId,
    val specialistName: String,
    val consentLabel: String,
    val linkedServiceId: String,
    @DrawableRes val imageRes: Int,
    val aspectHeightRatio: Float = 1.1f,
    val localImagePath: String = "",
    val caption: String = "",
    val isCustomStatus: Boolean = false,
    val createdByUserKey: String = "",
    val createdByName: String = "",
    val isVideo: Boolean = false,
)

data class DateOption(
    val isoDate: String,
    val dayNameAr: String,
    val dayNumber: String,
    val monthNameAr: String,
    val fullDisplayAr: String,
)

data class TimeSlotOption(
    val minutesFromMidnight: Int,
    val labelAr: String,
    val available: Boolean = true,
)

// --- Local Persisted UI Domain Models ---

data class UserProfile(
    val id: String = "local_user",
    val displayName: String = "",
    val phoneNumber: String = "",
    val avatarPath: String = "",
    val loyaltyPoints: Long = 0L,
    val totalBookings: Long = 0L,
    val preferredVolume: Double = 0.65,
    val registered: Boolean = false,
    val salonWhatsappNumber: String = "",
    val languageCode: String = "ar",
) {
    val engagementUserKey: String
        get() {
            val digits = phoneNumber.filter { it.isDigit() }
            return if (digits.isNotBlank()) "phone_$digits" else "name_${displayName.trim().lowercase()}"
        }
}

data class GalleryLikeRecord(
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userPhone: String,
    val userAvatarPath: String,
    val likedAtMillis: Long,
)

data class GalleryViewRecord(
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userPhone: String,
    val userAvatarPath: String,
    val viewCount: Long,
    val lastViewedAtMillis: Long,
)

data class GalleryCommentRecord(
    val id: String,
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userAvatarPath: String,
    val commentText: String,
    val createdAtMillis: Long,
)

data class GalleryRatingRecord(
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userAvatarPath: String,
    val stars: Int,
    val ratedAtMillis: Long,
)

data class ServicePriceOverride(
    val serviceId: String,
    val priceSar: Int,
    val discountPercent: Int,
    val updatedAtMillis: Long,
    val updatedBy: String,
)

data class OfferOverride(
    val offerKey: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeText: String,
    val localImagePath: String,
    val updatedAtMillis: Long,
)

data class Booking(
    val id: String = "",
    val serviceIds: List<String> = emptyList(),
    val serviceSummary: String = "",
    val categoryName: String = "",
    val specialistId: String = "",
    val specialistName: String = "",
    val appointmentDate: String = "",
    val dateDisplay: String = "",
    val startTimeLabel: String = "",
    val endTimeLabel: String = "",
    val totalDurationMinutes: Long = 0L,
    val originalPrice: Long = 0L,
    val discountAmount: Long = 0L,
    val totalPrice: Long = 0L,
    val bestiesIncluded: Boolean = false,
    val friendName: String = "",
    val loyaltyPointsEarned: Long = 0L,
    val status: String = BookingStatus.CONFIRMED.name,
    val notes: String = "",
    val createdAtMillis: Long = 0L,
) {
    val parsedStatus: BookingStatus
        get() = BookingStatus.fromRaw(status)
}

data class SalonNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = NotificationType.BOOKING_CONFIRMED.name,
    val bookingId: String = "",
    val scheduledLabel: String = "",
    val readFlag: Boolean = false,
    val createdAtMillis: Long = 0L,
) {
    val parsedType: NotificationType
        get() = NotificationType.fromRaw(type)
}

data class MusicTrack(
    val id: String = "",
    val title: String = "",
    val artist: String = "",
    val contentUri: String = "",
    val durationSec: Long = 0L,
    val createdAtMillis: Long = 0L,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
