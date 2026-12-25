package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val phoneNumber: String,
    val avatarPath: String = "",
    val loyaltyPoints: Long = 100L,
    val totalBookings: Long = 0L,
    val preferredVolume: Double = 0.65,
    val registered: Boolean = true,
    val salonWhatsappNumber: String = "",
    val languageCode: String = "ar",
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val serviceIdsCsv: String,
    val serviceSummary: String,
    val categoryName: String,
    val specialistId: String,
    val specialistName: String,
    val appointmentDate: String,
    val dateDisplay: String,
    val startTimeLabel: String,
    val endTimeLabel: String,
    val totalDurationMinutes: Long,
    val originalPrice: Long,
    val discountAmount: Long,
    val totalPrice: Long,
    val bestiesIncluded: Boolean,
    val friendName: String,
    val loyaltyPointsEarned: Long,
    val status: String,
    val notes: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val type: String,
    val bookingId: String,
    val scheduledLabel: String,
    val readFlag: Boolean,
    val createdAtMillis: Long,
)

@Entity(tableName = "music_tracks")
data class MusicTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val contentUri: String,
    val durationSec: Long,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "gallery_likes",
    primaryKeys = ["itemId", "userKey"],
)
data class GalleryLikeEntity(
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userPhone: String,
    val userAvatarPath: String,
    val likedAtMillis: Long,
)

@Entity(
    tableName = "gallery_views",
    primaryKeys = ["itemId", "userKey"],
)
data class GalleryViewEntity(
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userPhone: String,
    val userAvatarPath: String,
    val viewCount: Long,
    val lastViewedAtMillis: Long,
)

@Entity(tableName = "gallery_comments")
data class GalleryCommentEntity(
    @PrimaryKey val id: String,
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userAvatarPath: String,
    val commentText: String,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "gallery_ratings",
    primaryKeys = ["itemId", "userKey"],
)
data class GalleryRatingEntity(
    val itemId: String,
    val userKey: String,
    val userName: String,
    val userAvatarPath: String,
    val stars: Int,
    val ratedAtMillis: Long,
)

@Entity(tableName = "custom_gallery_items")
data class CustomGalleryItemEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val caption: String,
    val categoryName: String,
    val specialistName: String,
    val consentLabel: String,
    val linkedServiceId: String,
    val imagePath: String,
    val createdByUserKey: String,
    val createdByName: String,
    val createdAtMillis: Long,
    val isVideo: Boolean = false,
)

@Entity(tableName = "service_price_overrides")
data class ServicePriceEntity(
    @PrimaryKey val serviceId: String,
    val priceSar: Int,
    val discountPercent: Int,
    val updatedAtMillis: Long,
    val updatedBy: String,
)

@Entity(tableName = "media_overrides")
data class MediaOverrideEntity(
    @PrimaryKey val slotKey: String,
    val localImagePath: String,
    val updatedAtMillis: Long,
)

@Entity(tableName = "offer_overrides")
data class OfferOverrideEntity(
    @PrimaryKey val offerKey: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeText: String,
    val localImagePath: String,
    val updatedAtMillis: Long,
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("UPDATE user_profile SET loyaltyPoints = loyaltyPoints + :pointsDelta, totalBookings = totalBookings + 1 WHERE id = 1")
    suspend fun incrementLoyaltyAndBookings(pointsDelta: Long)

    @Query("UPDATE user_profile SET displayName = :name, phoneNumber = :phone, avatarPath = :avatarPath WHERE id = 1")
    suspend fun updateContactAndAvatar(name: String, phone: String, avatarPath: String)

    @Query("UPDATE user_profile SET avatarPath = :avatarPath WHERE id = 1")
    suspend fun updateAvatar(avatarPath: String)

    @Query("UPDATE user_profile SET preferredVolume = :volume WHERE id = 1")
    suspend fun updateVolume(volume: Double)

    @Query("UPDATE user_profile SET salonWhatsappNumber = :whatsappNumber WHERE id = 1")
    suspend fun updateSalonWhatsapp(whatsappNumber: String)

    @Query("UPDATE user_profile SET languageCode = :languageCode WHERE id = 1")
    suspend fun updateLanguage(languageCode: String)

    @Query("UPDATE user_profile SET registered = 0 WHERE id = 1")
    suspend fun signOutLocally()
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAtMillis DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAtMillis DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET readFlag = 1 WHERE id = :id")
    suspend fun markRead(id: String)
}

@Dao
interface MusicTrackDao {
    @Query("SELECT * FROM music_tracks ORDER BY createdAtMillis DESC")
    fun observeTracks(): Flow<List<MusicTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: MusicTrackEntity)

    @Query("DELETE FROM music_tracks WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface GalleryEngagementDao {
    @Query("SELECT * FROM gallery_likes ORDER BY likedAtMillis DESC")
    fun observeAllLikes(): Flow<List<GalleryLikeEntity>>

    @Query("SELECT * FROM gallery_views ORDER BY lastViewedAtMillis DESC")
    fun observeAllViews(): Flow<List<GalleryViewEntity>>

    @Query("SELECT * FROM gallery_comments ORDER BY createdAtMillis DESC")
    fun observeAllComments(): Flow<List<GalleryCommentEntity>>

    @Query("SELECT * FROM gallery_ratings ORDER BY ratedAtMillis DESC")
    fun observeAllRatings(): Flow<List<GalleryRatingEntity>>

    @Query("SELECT * FROM custom_gallery_items ORDER BY createdAtMillis DESC")
    fun observeCustomItems(): Flow<List<CustomGalleryItemEntity>>

    @Query("SELECT * FROM gallery_likes WHERE itemId = :itemId AND userKey = :userKey LIMIT 1")
    suspend fun getLike(itemId: String, userKey: String): GalleryLikeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLike(like: GalleryLikeEntity)

    @Query("DELETE FROM gallery_likes WHERE itemId = :itemId AND userKey = :userKey")
    suspend fun deleteLike(itemId: String, userKey: String)

    @Query("SELECT * FROM gallery_views WHERE itemId = :itemId AND userKey = :userKey LIMIT 1")
    suspend fun getView(itemId: String, userKey: String): GalleryViewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertView(view: GalleryViewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: GalleryCommentEntity)

    @Query("DELETE FROM gallery_comments WHERE id = :commentId")
    suspend fun deleteComment(commentId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRating(rating: GalleryRatingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomItem(item: CustomGalleryItemEntity)

    @Query("DELETE FROM custom_gallery_items WHERE id = :itemId")
    suspend fun deleteCustomItem(itemId: String)

    @Query("UPDATE gallery_likes SET userName = :name, userAvatarPath = :avatarPath WHERE userKey = :userKey")
    suspend fun updateLikeUserSnapshot(userKey: String, name: String, avatarPath: String)

    @Query("UPDATE gallery_views SET userName = :name, userAvatarPath = :avatarPath WHERE userKey = :userKey")
    suspend fun updateViewUserSnapshot(userKey: String, name: String, avatarPath: String)

    @Query("UPDATE gallery_comments SET userName = :name, userAvatarPath = :avatarPath WHERE userKey = :userKey")
    suspend fun updateCommentUserSnapshot(userKey: String, name: String, avatarPath: String)

    @Query("UPDATE gallery_ratings SET userName = :name, userAvatarPath = :avatarPath WHERE userKey = :userKey")
    suspend fun updateRatingUserSnapshot(userKey: String, name: String, avatarPath: String)
}

@Dao
interface ServicePriceDao {
    @Query("SELECT * FROM service_price_overrides")
    fun observeAllOverrides(): Flow<List<ServicePriceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOverride(override: ServicePriceEntity)

    @Query("DELETE FROM service_price_overrides WHERE serviceId = :serviceId")
    suspend fun deleteOverride(serviceId: String)

    @Query("DELETE FROM service_price_overrides")
    suspend fun resetAllOverrides()
}

@Dao
interface MediaAndOfferDao {
    @Query("SELECT * FROM media_overrides")
    fun observeAllMediaOverrides(): Flow<List<MediaOverrideEntity>>

    @Query("SELECT * FROM media_overrides WHERE slotKey = :slotKey LIMIT 1")
    suspend fun getMediaOverride(slotKey: String): MediaOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMediaOverride(override: MediaOverrideEntity)

    @Query("DELETE FROM media_overrides WHERE slotKey = :slotKey")
    suspend fun deleteMediaOverride(slotKey: String)

    @Query("DELETE FROM media_overrides")
    suspend fun resetAllMediaOverrides()

    @Query("SELECT * FROM offer_overrides")
    fun observeAllOfferOverrides(): Flow<List<OfferOverrideEntity>>

    @Query("SELECT * FROM offer_overrides WHERE offerKey = :offerKey LIMIT 1")
    suspend fun getOfferOverride(offerKey: String): OfferOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfferOverride(override: OfferOverrideEntity)

    @Query("DELETE FROM offer_overrides WHERE offerKey = :offerKey")
    suspend fun deleteOfferOverride(offerKey: String)

    @Query("DELETE FROM offer_overrides")
    suspend fun resetAllOfferOverrides()
}

@Database(
    entities = [
        ProfileEntity::class,
        BookingEntity::class,
        NotificationEntity::class,
        MusicTrackEntity::class,
        GalleryLikeEntity::class,
        GalleryViewEntity::class,
        GalleryCommentEntity::class,
        GalleryRatingEntity::class,
        CustomGalleryItemEntity::class,
        ServicePriceEntity::class,
        MediaOverrideEntity::class,
        OfferOverrideEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
abstract class SalonDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun bookingDao(): BookingDao
    abstract fun notificationDao(): NotificationDao
    abstract fun musicTrackDao(): MusicTrackDao
    abstract fun galleryEngagementDao(): GalleryEngagementDao
    abstract fun servicePriceDao(): ServicePriceDao
    abstract fun mediaAndOfferDao(): MediaAndOfferDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_profile ADD COLUMN salonWhatsappNumber TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE user_profile ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'ar'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS gallery_likes (
                        itemId TEXT NOT NULL,
                        userKey TEXT NOT NULL,
                        userName TEXT NOT NULL,
                        userPhone TEXT NOT NULL,
                        userAvatarPath TEXT NOT NULL,
                        likedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(itemId, userKey)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS gallery_views (
                        itemId TEXT NOT NULL,
                        userKey TEXT NOT NULL,
                        userName TEXT NOT NULL,
                        userPhone TEXT NOT NULL,
                        userAvatarPath TEXT NOT NULL,
                        viewCount INTEGER NOT NULL,
                        lastViewedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(itemId, userKey)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS gallery_comments (
                        id TEXT NOT NULL PRIMARY KEY,
                        itemId TEXT NOT NULL,
                        userKey TEXT NOT NULL,
                        userName TEXT NOT NULL,
                        userAvatarPath TEXT NOT NULL,
                        commentText TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS gallery_ratings (
                        itemId TEXT NOT NULL,
                        userKey TEXT NOT NULL,
                        userName TEXT NOT NULL,
                        userAvatarPath TEXT NOT NULL,
                        stars INTEGER NOT NULL,
                        ratedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(itemId, userKey)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_gallery_items (
                        id TEXT NOT NULL PRIMARY KEY,
                        titleAr TEXT NOT NULL,
                        caption TEXT NOT NULL,
                        categoryName TEXT NOT NULL,
                        specialistName TEXT NOT NULL,
                        consentLabel TEXT NOT NULL,
                        linkedServiceId TEXT NOT NULL,
                        imagePath TEXT NOT NULL,
                        createdByUserKey TEXT NOT NULL,
                        createdByName TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS service_price_overrides (
                        serviceId TEXT NOT NULL PRIMARY KEY,
                        priceSar INTEGER NOT NULL,
                        discountPercent INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        updatedBy TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE custom_gallery_items ADD COLUMN isVideo INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS media_overrides (
                        slotKey TEXT NOT NULL PRIMARY KEY,
                        localImagePath TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS offer_overrides (
                        offerKey TEXT NOT NULL PRIMARY KEY,
                        titleAr TEXT NOT NULL,
                        subtitleAr TEXT NOT NULL,
                        badgeText TEXT NOT NULL,
                        localImagePath TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: SalonDatabase? = null

        fun getInstance(context: Context): SalonDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SalonDatabase::class.java,
                    "majd_al_sham.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
