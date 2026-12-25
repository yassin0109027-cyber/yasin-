package com.example.data

import com.example.R
import com.example.data.local.BookingEntity
import com.example.data.local.CustomGalleryItemEntity
import com.example.data.local.GalleryCommentEntity
import com.example.data.local.GalleryLikeEntity
import com.example.data.local.GalleryRatingEntity
import com.example.data.local.GalleryViewEntity
import com.example.data.local.MediaOverrideEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferOverrideEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.SalonDatabase
import com.example.data.local.ServicePriceEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class SalonRepository(
    private val database: SalonDatabase,
) {
    private val profileDao = database.profileDao()
    private val bookingDao = database.bookingDao()
    private val notificationDao = database.notificationDao()
    private val musicTrackDao = database.musicTrackDao()
    private val galleryEngagementDao = database.galleryEngagementDao()
    private val servicePriceDao = database.servicePriceDao()
    private val mediaAndOfferDao = database.mediaAndOfferDao()

    fun observeProfile(): Flow<UserProfile?> =
        profileDao.observeProfile().map { entity -> entity?.toDomain() }

    fun observeBookings(): Flow<List<Booking>> =
        bookingDao.observeBookings().map { list -> list.map { it.toDomain() } }

    fun observeNotifications(): Flow<List<SalonNotification>> =
        notificationDao.observeNotifications().map { list -> list.map { it.toDomain() } }

    fun observeMusicTracks(): Flow<List<MusicTrack>> =
        musicTrackDao.observeTracks().map { list -> list.map { it.toDomain() } }

    fun observeGalleryLikes(): Flow<List<GalleryLikeRecord>> =
        galleryEngagementDao.observeAllLikes().map { list -> list.map { it.toDomain() } }

    fun observeGalleryViews(): Flow<List<GalleryViewRecord>> =
        galleryEngagementDao.observeAllViews().map { list -> list.map { it.toDomain() } }

    fun observeGalleryComments(): Flow<List<GalleryCommentRecord>> =
        galleryEngagementDao.observeAllComments().map { list -> list.map { it.toDomain() } }

    fun observeGalleryRatings(): Flow<List<GalleryRatingRecord>> =
        galleryEngagementDao.observeAllRatings().map { list -> list.map { it.toDomain() } }

    fun observeCustomGalleryItems(): Flow<List<GalleryItem>> =
        galleryEngagementDao.observeCustomItems().map { list -> list.map { it.toDomain() } }

    fun observeServicePriceOverrides(): Flow<List<ServicePriceOverride>> =
        servicePriceDao.observeAllOverrides().map { list -> list.map { it.toDomain() } }

    fun observeMediaOverrides(): Flow<Map<String, String>> =
        mediaAndOfferDao.observeAllMediaOverrides().map { list ->
            list.associate { it.slotKey to it.localImagePath }
        }

    fun observeOfferOverrides(): Flow<Map<String, OfferOverride>> =
        mediaAndOfferDao.observeAllOfferOverrides().map { list ->
            list.associate { it.offerKey to it.toDomain() }
        }

    suspend fun registerOrSignIn(
        displayName: String,
        phoneNumber: String,
        avatarPath: String,
    ): Result<Unit> = runCatching {
        val existing = profileDao.getProfileOnce()
        val safeName = displayName.trim().take(80)
        val safePhone = phoneNumber.trim().take(24)
        if (existing == null) {
            profileDao.upsertProfile(
                ProfileEntity(
                    id = 1,
                    displayName = safeName,
                    phoneNumber = safePhone,
                    avatarPath = avatarPath,
                    loyaltyPoints = 100L,
                    totalBookings = 0L,
                    preferredVolume = 0.65,
                    registered = true,
                    salonWhatsappNumber = "",
                )
            )
            notificationDao.insertNotification(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    title = "أهلاً بكِ في شام المجد",
                    body = "حصلتِ على 100 نقطة ولاء ترحيبية! استخدمي باقة الصديقات لخصم 15% عند حجز جلستين معاً.",
                    type = NotificationType.LOYALTY_REWARD.name,
                    bookingId = "",
                    scheduledLabel = "",
                    readFlag = false,
                    createdAtMillis = System.currentTimeMillis(),
                )
            )
        } else {
            val newAvatar = avatarPath.ifBlank {
                if (existing.phoneNumber == safePhone) existing.avatarPath else ""
            }
            profileDao.upsertProfile(
                existing.copy(
                    displayName = safeName,
                    phoneNumber = safePhone,
                    avatarPath = newAvatar,
                    registered = true,
                )
            )
            syncUserSnapshot(buildUserKey(safePhone, safeName), safeName, newAvatar)
        }
    }

    suspend fun updateContactInfo(displayName: String, phoneNumber: String): Result<Unit> = runCatching {
        val existing = profileDao.getProfileOnce() ?: return@runCatching
        val safeName = displayName.trim().take(80)
        val safePhone = phoneNumber.trim().take(24)
        profileDao.updateContactAndAvatar(
            name = safeName,
            phone = safePhone,
            avatarPath = existing.avatarPath,
        )
        syncUserSnapshot(buildUserKey(safePhone, safeName), safeName, existing.avatarPath)
    }

    suspend fun updateAvatarPath(avatarPath: String): Result<Unit> = runCatching {
        val existing = profileDao.getProfileOnce() ?: return@runCatching
        profileDao.updateAvatar(avatarPath)
        syncUserSnapshot(buildUserKey(existing.phoneNumber, existing.displayName), existing.displayName, avatarPath)
    }

    private suspend fun syncUserSnapshot(userKey: String, name: String, avatarPath: String) {
        galleryEngagementDao.updateLikeUserSnapshot(userKey, name, avatarPath)
        galleryEngagementDao.updateViewUserSnapshot(userKey, name, avatarPath)
        galleryEngagementDao.updateCommentUserSnapshot(userKey, name, avatarPath)
        galleryEngagementDao.updateRatingUserSnapshot(userKey, name, avatarPath)
    }

    suspend fun updateSalonWhatsappNumber(number: String): Result<Unit> = runCatching {
        val clean = number.filter { it.isDigit() || it == '+' }.take(20)
        profileDao.updateSalonWhatsapp(clean)
    }

    suspend fun updateLanguageCode(languageCode: String): Result<Unit> = runCatching {
        val safe = if (languageCode == "en") "en" else "ar"
        profileDao.updateLanguage(safe)
    }

    suspend fun toggleGalleryLike(itemId: String, profile: UserProfile): Result<Boolean> = runCatching {
        val userKey = profile.engagementUserKey
        val existing = galleryEngagementDao.getLike(itemId, userKey)
        if (existing != null) {
            galleryEngagementDao.deleteLike(itemId, userKey)
            false
        } else {
            galleryEngagementDao.upsertLike(
                GalleryLikeEntity(
                    itemId = itemId,
                    userKey = userKey,
                    userName = profile.displayName.ifBlank { "عميلة الصالون" },
                    userPhone = profile.phoneNumber,
                    userAvatarPath = profile.avatarPath,
                    likedAtMillis = System.currentTimeMillis(),
                )
            )
            true
        }
    }

    suspend fun recordGalleryView(itemId: String, profile: UserProfile): Result<Unit> = runCatching {
        val userKey = profile.engagementUserKey
        val existing = galleryEngagementDao.getView(itemId, userKey)
        galleryEngagementDao.upsertView(
            GalleryViewEntity(
                itemId = itemId,
                userKey = userKey,
                userName = profile.displayName.ifBlank { "عميلة الصالون" },
                userPhone = profile.phoneNumber,
                userAvatarPath = profile.avatarPath,
                viewCount = (existing?.viewCount ?: 0L) + 1L,
                lastViewedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun addGalleryComment(
        itemId: String,
        commentText: String,
        profile: UserProfile,
    ): Result<Unit> = runCatching {
        val cleanText = commentText.trim().take(400)
        require(cleanText.isNotEmpty()) { "Empty comment" }
        galleryEngagementDao.insertComment(
            GalleryCommentEntity(
                id = UUID.randomUUID().toString(),
                itemId = itemId,
                userKey = profile.engagementUserKey,
                userName = profile.displayName.ifBlank { "عميلة الصالون" },
                userAvatarPath = profile.avatarPath,
                commentText = cleanText,
                createdAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteGalleryComment(commentId: String): Result<Unit> = runCatching {
        galleryEngagementDao.deleteComment(commentId)
    }

    suspend fun rateGalleryItem(
        itemId: String,
        stars: Int,
        profile: UserProfile,
    ): Result<Unit> = runCatching {
        val safeStars = stars.coerceIn(1, 5)
        galleryEngagementDao.upsertRating(
            GalleryRatingEntity(
                itemId = itemId,
                userKey = profile.engagementUserKey,
                userName = profile.displayName.ifBlank { "عميلة الصالون" },
                userAvatarPath = profile.avatarPath,
                stars = safeStars,
                ratedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun publishGalleryStatus(
        titleAr: String,
        caption: String,
        category: GalleryCategoryId,
        specialistName: String,
        linkedServiceId: String,
        imagePath: String,
        isVideo: Boolean,
        profile: UserProfile,
    ): Result<String> = runCatching {
        val id = "status_${UUID.randomUUID()}"
        galleryEngagementDao.insertCustomItem(
            CustomGalleryItemEntity(
                id = id,
                titleAr = titleAr.trim().take(80),
                caption = caption.trim().take(300),
                categoryName = category.name,
                specialistName = specialistName.trim().ifBlank { "فريق شام المجد" }.take(60),
                consentLabel = "حالة مضافة بواسطة ${profile.displayName.ifBlank { "الصالون" }}",
                linkedServiceId = linkedServiceId.ifBlank { "bridal_royal" },
                imagePath = imagePath,
                createdByUserKey = profile.engagementUserKey,
                createdByName = profile.displayName.ifBlank { "الصالون" },
                createdAtMillis = System.currentTimeMillis(),
                isVideo = isVideo,
            )
        )
        id
    }

    suspend fun deleteCustomGalleryItem(itemId: String): Result<Unit> = runCatching {
        galleryEngagementDao.deleteCustomItem(itemId)
    }

    suspend fun saveServicePriceOverride(
        serviceId: String,
        priceSar: Int,
        discountPercent: Int,
        ownerName: String,
    ): Result<Unit> = runCatching {
        servicePriceDao.upsertOverride(
            ServicePriceEntity(
                serviceId = serviceId,
                priceSar = priceSar.coerceIn(1, 100000),
                discountPercent = discountPercent.coerceIn(0, 90),
                updatedAtMillis = System.currentTimeMillis(),
                updatedBy = ownerName.trim().ifBlank { "المالك" }.take(60),
            )
        )
    }

    suspend fun resetServicePrice(serviceId: String): Result<Unit> = runCatching {
        servicePriceDao.deleteOverride(serviceId)
    }

    suspend fun resetAllServicePrices(): Result<Unit> = runCatching {
        servicePriceDao.resetAllOverrides()
    }

    suspend fun saveMediaOverride(slotKey: String, localImagePath: String): Result<Unit> = runCatching {
        mediaAndOfferDao.upsertMediaOverride(
            MediaOverrideEntity(
                slotKey = slotKey,
                localImagePath = localImagePath,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun resetMediaOverride(slotKey: String): Result<String?> = runCatching {
        val prev = mediaAndOfferDao.getMediaOverride(slotKey)?.localImagePath
        mediaAndOfferDao.deleteMediaOverride(slotKey)
        prev
    }

    suspend fun resetAllMediaOverrides(): Result<Unit> = runCatching {
        mediaAndOfferDao.resetAllMediaOverrides()
    }

    suspend fun saveOfferOverride(
        offerKey: String,
        titleAr: String,
        subtitleAr: String,
        badgeText: String,
        localImagePath: String,
    ): Result<Unit> = runCatching {
        mediaAndOfferDao.upsertOfferOverride(
            OfferOverrideEntity(
                offerKey = offerKey,
                titleAr = titleAr.trim().take(80),
                subtitleAr = subtitleAr.trim().take(180),
                badgeText = badgeText.trim().take(40),
                localImagePath = localImagePath,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun resetOfferOverride(offerKey: String): Result<String?> = runCatching {
        val prev = mediaAndOfferDao.getOfferOverride(offerKey)?.localImagePath
        mediaAndOfferDao.deleteOfferOverride(offerKey)
        prev
    }

    suspend fun signOutLocally(): Result<Unit> = runCatching {
        profileDao.signOutLocally()
    }

    suspend fun createBooking(
        serviceIds: List<String>,
        serviceSummary: String,
        categoryName: String,
        specialistId: String,
        specialistName: String,
        appointmentDate: String,
        dateDisplay: String,
        startTimeLabel: String,
        endTimeLabel: String,
        totalDurationMinutes: Int,
        originalPrice: Int,
        discountAmount: Int,
        totalPrice: Int,
        bestiesIncluded: Boolean,
        friendName: String,
        loyaltyPointsEarned: Int,
        notes: String,
    ): Result<String> = runCatching {
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        bookingDao.insertBooking(
            BookingEntity(
                id = id,
                serviceIdsCsv = serviceIds.joinToString(","),
                serviceSummary = serviceSummary.trim().take(300),
                categoryName = categoryName.trim().take(80),
                specialistId = specialistId.trim().take(64),
                specialistName = specialistName.trim().take(80),
                appointmentDate = appointmentDate,
                dateDisplay = dateDisplay,
                startTimeLabel = startTimeLabel,
                endTimeLabel = endTimeLabel,
                totalDurationMinutes = totalDurationMinutes.coerceIn(15, 720).toLong(),
                originalPrice = originalPrice.coerceAtLeast(0).toLong(),
                discountAmount = discountAmount.coerceAtLeast(0).toLong(),
                totalPrice = totalPrice.coerceAtLeast(0).toLong(),
                bestiesIncluded = bestiesIncluded,
                friendName = friendName.trim().take(80),
                loyaltyPointsEarned = loyaltyPointsEarned.coerceAtLeast(0).toLong(),
                status = BookingStatus.CONFIRMED.name,
                notes = notes.trim().take(400),
                createdAtMillis = now,
            )
        )
        val bestiesText = if (bestiesIncluded) {
            val fn = friendName.trim().ifBlank { "صديقتك" }
            " (باقة الصديقات مع $fn)"
        } else {
            ""
        }
        val durationLabel = SalonCatalog.formatArabicDuration(totalDurationMinutes)
        notificationDao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                title = "تم تأكيد حجزك مع $specialistName",
                body = "جلستك المتواصلة: $durationLabel ($startTimeLabel - $endTimeLabel)$bestiesText. كسبتِ $loyaltyPointsEarned نقطة ولاء.",
                type = NotificationType.BOOKING_CONFIRMED.name,
                bookingId = id,
                scheduledLabel = "$dateDisplay • $startTimeLabel",
                readFlag = false,
                createdAtMillis = now,
            )
        )
        profileDao.incrementLoyaltyAndBookings(loyaltyPointsEarned.toLong())
        id
    }

    suspend fun updateBookingStatus(
        bookingId: String,
        newStatus: BookingStatus,
        bookingTitle: String,
    ): Result<Unit> = runCatching {
        bookingDao.updateStatus(bookingId, newStatus.name)
        val notifType = if (newStatus == BookingStatus.COMPLETED) {
            NotificationType.BOOKING_COMPLETED
        } else {
            NotificationType.BOOKING_CANCELLED
        }
        val notifTitle = if (newStatus == BookingStatus.COMPLETED) {
            "نأمل أنك استمتعتِ بجلستك"
        } else {
            "تم إلغاء الموعد"
        }
        val notifBody = if (newStatus == BookingStatus.COMPLETED) {
            "تم إكمال جلسة ($bookingTitle) بنجاح. شكراً لثقتك بصالون شام المجد."
        } else {
            "تم إلغاء حجز ($bookingTitle). يسعدنا استقبالك في أي وقت آخر."
        }
        notificationDao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                title = notifTitle,
                body = notifBody,
                type = notifType.name,
                bookingId = bookingId,
                scheduledLabel = "",
                readFlag = false,
                createdAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteBooking(bookingId: String): Result<Unit> = runCatching {
        bookingDao.deleteById(bookingId)
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> = runCatching {
        notificationDao.markRead(notificationId)
    }

    suspend fun addMusicTrack(
        title: String,
        artist: String,
        contentUri: String,
        durationSec: Long,
    ): Result<Unit> = runCatching {
        musicTrackDao.insertTrack(
            MusicTrackEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim().ifBlank { "مقطع موسيقي" }.take(160),
                artist = artist.trim().take(120),
                contentUri = contentUri.trim(),
                durationSec = durationSec.coerceAtLeast(0L),
                createdAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteMusicTrack(trackId: String): Result<Unit> = runCatching {
        musicTrackDao.deleteById(trackId)
    }

    suspend fun updatePreferredVolume(volume: Double): Result<Unit> = runCatching {
        profileDao.updateVolume(volume.coerceIn(0.0, 1.0))
    }

    private fun buildUserKey(phone: String, name: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.isNotBlank()) "phone_$digits" else "name_${name.trim().lowercase()}"
    }

    private fun ProfileEntity.toDomain() = UserProfile(
        id = id.toString(),
        displayName = displayName,
        phoneNumber = phoneNumber,
        avatarPath = avatarPath,
        loyaltyPoints = loyaltyPoints,
        totalBookings = totalBookings,
        preferredVolume = preferredVolume,
        registered = registered,
        salonWhatsappNumber = salonWhatsappNumber,
        languageCode = languageCode,
    )

    private fun BookingEntity.toDomain() = Booking(
        id = id,
        serviceIds = serviceIdsCsv.split(",").filter { it.isNotBlank() },
        serviceSummary = serviceSummary,
        categoryName = categoryName,
        specialistId = specialistId,
        specialistName = specialistName,
        appointmentDate = appointmentDate,
        dateDisplay = dateDisplay,
        startTimeLabel = startTimeLabel,
        endTimeLabel = endTimeLabel,
        totalDurationMinutes = totalDurationMinutes,
        originalPrice = originalPrice,
        discountAmount = discountAmount,
        totalPrice = totalPrice,
        bestiesIncluded = bestiesIncluded,
        friendName = friendName,
        loyaltyPointsEarned = loyaltyPointsEarned,
        status = status,
        notes = notes,
        createdAtMillis = createdAtMillis,
    )

    private fun NotificationEntity.toDomain() = SalonNotification(
        id = id,
        title = title,
        body = body,
        type = type,
        bookingId = bookingId,
        scheduledLabel = scheduledLabel,
        readFlag = readFlag,
        createdAtMillis = createdAtMillis,
    )

    private fun MusicTrackEntity.toDomain() = MusicTrack(
        id = id,
        title = title,
        artist = artist,
        contentUri = contentUri,
        durationSec = durationSec,
        createdAtMillis = createdAtMillis,
    )

    private fun GalleryLikeEntity.toDomain() = GalleryLikeRecord(
        itemId = itemId,
        userKey = userKey,
        userName = userName,
        userPhone = userPhone,
        userAvatarPath = userAvatarPath,
        likedAtMillis = likedAtMillis,
    )

    private fun GalleryViewEntity.toDomain() = GalleryViewRecord(
        itemId = itemId,
        userKey = userKey,
        userName = userName,
        userPhone = userPhone,
        userAvatarPath = userAvatarPath,
        viewCount = viewCount,
        lastViewedAtMillis = lastViewedAtMillis,
    )

    private fun GalleryCommentEntity.toDomain() = GalleryCommentRecord(
        id = id,
        itemId = itemId,
        userKey = userKey,
        userName = userName,
        userAvatarPath = userAvatarPath,
        commentText = commentText,
        createdAtMillis = createdAtMillis,
    )

    private fun GalleryRatingEntity.toDomain() = GalleryRatingRecord(
        itemId = itemId,
        userKey = userKey,
        userName = userName,
        userAvatarPath = userAvatarPath,
        stars = stars,
        ratedAtMillis = ratedAtMillis,
    )

    private fun CustomGalleryItemEntity.toDomain() = GalleryItem(
        id = id,
        titleAr = titleAr,
        category = GalleryCategoryId.fromName(categoryName),
        specialistName = specialistName,
        consentLabel = consentLabel,
        linkedServiceId = linkedServiceId,
        imageRes = R.drawable.img_hijab_gallery,
        localImagePath = imagePath,
        caption = caption,
        isCustomStatus = true,
        createdByUserKey = createdByUserKey,
        createdByName = createdByName,
        isVideo = isVideo,
    )

    private fun ServicePriceEntity.toDomain() = ServicePriceOverride(
        serviceId = serviceId,
        priceSar = priceSar,
        discountPercent = discountPercent,
        updatedAtMillis = updatedAtMillis,
        updatedBy = updatedBy,
    )

    private fun OfferOverrideEntity.toDomain() = OfferOverride(
        offerKey = offerKey,
        titleAr = titleAr,
        subtitleAr = subtitleAr,
        badgeText = badgeText,
        localImagePath = localImagePath,
        updatedAtMillis = updatedAtMillis,
    )
}
