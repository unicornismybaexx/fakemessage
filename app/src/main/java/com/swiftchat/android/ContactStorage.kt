package com.swiftchat.android

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Name and avatar path live in SharedPreferences; the picked picture is copied
 * into filesDir so the conversation keeps its contact entirely on the device.
 */
class ContactPreferences(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    var name: String
        get() = preferences.getString(KEY_NAME, null)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_NAME
        set(value) {
            preferences.edit().putString(KEY_NAME, value).apply()
        }

    var avatarPath: String?
        get() = preferences.getString(KEY_AVATAR_PATH, null)
        set(value) {
            preferences.edit().putString(KEY_AVATAR_PATH, value).apply()
        }

    companion object {
        const val DEFAULT_NAME = "Ben"

        private const val PREFERENCES_FILE = "swiftchat_contact"
        private const val KEY_NAME = "contact_name"
        private const val KEY_AVATAR_PATH = "contact_avatar_path"
    }
}

object ContactStorage {
    private const val CONTACT_DIRECTORY = "contact"
    private const val AVATAR_PREFIX = "avatar_"
    private const val AVATAR_MAX_SIZE_PX = 640

    /** Copies the picked image into filesDir and returns the stored path. */
    fun copyAvatar(context: Context, uri: Uri): String? {
        return try {
            val directory = File(context.filesDir, CONTACT_DIRECTORY).apply { mkdirs() }
            val target = File(directory, "$AVATAR_PREFIX${System.currentTimeMillis()}")

            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: return null

            if (target.length() == 0L) {
                target.delete()
                return null
            }

            directory.listFiles()
                ?.filter { it != target && it.name.startsWith(AVATAR_PREFIX) }
                ?.forEach { it.delete() }

            target.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    /** Decodes the stored picture, downsampled for an avatar and upright. */
    fun loadAvatar(path: String?, maxSizePx: Int = AVATAR_MAX_SIZE_PX): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (
                bounds.outWidth / sampleSize > maxSizePx ||
                bounds.outHeight / sampleSize > maxSizePx
            ) {
                sampleSize *= 2
            }

            val bitmap = BitmapFactory.decodeFile(
                path,
                BitmapFactory.Options().apply { inSampleSize = sampleSize },
            ) ?: return null

            applyExifRotation(path, bitmap).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
        val orientation = try {
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }

        return try {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (_: Exception) {
            bitmap
        }
    }
}
