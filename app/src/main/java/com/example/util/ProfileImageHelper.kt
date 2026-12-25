package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.GalleryItem
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Handles saving avatars, uploaded/captured gallery photos & videos into app-private storage,
 * and exporting/downloading gallery statuses directly into device MediaStore (no broad storage permissions).
 */
object ProfileImageHelper {
    private const val AVATAR_FILE_NAME = "profile_avatar.jpg"
    private const val GALLERY_DIR_NAME = "gallery_statuses"

    fun copyAvatarToInternalStorage(context: Context, sourceUri: Uri): String? {
        return try {
            val destFile = File(context.filesDir, "${System.currentTimeMillis()}_$AVATAR_FILE_NAME")
            context.filesDir.listFiles { file ->
                file.name.endsWith(AVATAR_FILE_NAME)
            }?.forEach { old -> old.delete() }

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            destFile.absolutePath
        } catch (e: Exception) {
            Log.w("ProfileImage", "Failed to save avatar image: ${e.message}")
            null
        }
    }

    fun copyGalleryImageToInternalStorage(context: Context, sourceUri: Uri): String? {
        return copyGalleryMediaToInternalStorage(context, sourceUri)?.first
    }

    fun copyGalleryMediaToInternalStorage(
        context: Context,
        sourceUri: Uri,
    ): Pair<String, Boolean>? {
        return try {
            val mime = context.contentResolver.getType(sourceUri).orEmpty().lowercase()
            val isVideo = mime.startsWith("video/")
            val ext = if (isVideo) "mp4" else "jpg"
            val dir = File(context.filesDir, GALLERY_DIR_NAME).apply { mkdirs() }
            val destFile = File(dir, "status_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath to isVideo
        } catch (e: Exception) {
            Log.w("ProfileImage", "Failed to save gallery media: ${e.message}")
            null
        }
    }

    fun createCaptureFileAndUri(context: Context, isVideo: Boolean): Pair<File, Uri>? {
        return try {
            val dir = File(context.filesDir, GALLERY_DIR_NAME).apply { mkdirs() }
            val ext = if (isVideo) "mp4" else "jpg"
            val file = File(dir, "capture_${System.currentTimeMillis()}.$ext")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            file to uri
        } catch (e: Exception) {
            Log.w("ProfileImage", "Failed to create capture URI: ${e.message}")
            null
        }
    }

    fun saveGalleryItemToDevice(context: Context, item: GalleryItem): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return false
        }
        return try {
            val resolver = context.contentResolver
            val safeName = "sham_al_majd_${System.currentTimeMillis()}"
            if (item.isVideo && item.localImagePath.isNotBlank()) {
                val src = File(item.localImagePath)
                if (!src.exists()) return false
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, "$safeName.mp4")
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(
                        MediaStore.Video.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_MOVIES}/ShamAlMajd",
                    )
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val outUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(outUri)?.use { out ->
                    FileInputStream(src).use { input -> input.copyTo(out) }
                } ?: return false
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(outUri, values, null, null)
                true
            } else {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "$safeName.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/ShamAlMajd",
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val outUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(outUri)?.use { out ->
                    val localFile = item.localImagePath.takeIf { it.isNotBlank() }?.let { File(it) }
                    if (localFile != null && localFile.exists()) {
                        FileInputStream(localFile).use { input -> input.copyTo(out) }
                    } else {
                        val bmp = BitmapFactory.decodeResource(context.resources, item.imageRes)
                            ?: return false
                        bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                } ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(outUri, values, null, null)
                true
            }
        } catch (e: Exception) {
            Log.w("ProfileImage", "Failed to download media: ${e.message}")
            false
        }
    }

    fun deleteGalleryImage(path: String) {
        if (path.isBlank()) return
        try {
            File(path).takeIf { it.exists() }?.delete()
        } catch (_: Exception) {}
    }

    fun copyMediaOverrideToInternalStorage(
        context: Context,
        sourceUri: Uri,
        slotKey: String,
    ): String? {
        return try {
            val safeSlot = slotKey.replace(Regex("[^a-zA-Z0-9_]"), "_")
            val dir = File(context.filesDir, "owner_media").apply { mkdirs() }
            // Remove older override image for this exact slot to save device storage
            dir.listFiles { f -> f.name.startsWith("${safeSlot}__") }?.forEach { it.delete() }
            val destFile = File(dir, "${safeSlot}__${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        } catch (e: Exception) {
            Log.w("ProfileImage", "Failed to save owner media override: ${e.message}")
            null
        }
    }

    fun clearAllOwnerMedia(context: Context) {
        try {
            val dir = File(context.filesDir, "owner_media")
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        } catch (_: Exception) {}
    }

    fun clearSavedAvatar(context: Context) {
        try {
            context.filesDir.listFiles { file ->
                file.name.endsWith(AVATAR_FILE_NAME)
            }?.forEach { it.delete() }
        } catch (_: Exception) {}
    }
}
