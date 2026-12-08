package com.example.domain

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class SavedLocalMedia(
    val absolutePath: String,
    val isVideo: Boolean
)

/**
 * Zero-permission local media store that copies user-selected images, GIFs, or short videos
 * from Android's Photo Picker (PickVisualMedia) or system camera capture intents into
 * app-private internal storage so progress photos and personal exercise demos stay private
 * and accessible offline without requesting broad storage permissions.
 */
object LocalMediaStore {

    const val DIR_PROGRESS_PHOTOS = "progress_photos"
    const val DIR_CUSTOM_EXERCISE_MEDIA = "custom_exercise_media"
    private const val DIR_CAMERA_CAPTURES = "camera_captures"

    fun isVideoPath(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        val lower = path.lowercase()
        return lower.endsWith(".mp4") || lower.endsWith(".webm") ||
            lower.endsWith(".3gp") || lower.endsWith(".mov") || lower.endsWith(".mkv")
    }

    fun createCameraCaptureFile(context: Context, isVideo: Boolean, prefix: String = "ex_cam"): Pair<File, Uri>? {
        return runCatching {
            val dir = File(context.filesDir, DIR_CUSTOM_EXERCISE_MEDIA).apply {
                if (!exists()) mkdirs()
            }
            val ext = if (isVideo) "mp4" else "jpg"
            val file = File(dir, "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            file to uri
        }.getOrNull()
    }

    suspend fun copyPickerUriToPrivateStorage(
        context: Context,
        sourceUri: Uri,
        subDir: String,
        prefix: String
    ): String? = copyPickerUriDetailed(context, sourceUri, subDir, prefix)?.absolutePath

    suspend fun copyPickerUriDetailed(
        context: Context,
        sourceUri: Uri,
        subDir: String,
        prefix: String
    ): SavedLocalMedia? = withContext(Dispatchers.IO) {
        runCatching {
            val mime = context.contentResolver.getType(sourceUri)?.lowercase().orEmpty()
            val isVideo = mime.startsWith("video/")
            val ext = when {
                mime.contains("mp4") -> "mp4"
                mime.contains("webm") -> "webm"
                mime.contains("3gp") -> "3gp"
                mime.contains("quicktime") || mime.contains("mov") -> "mp4"
                isVideo -> "mp4"
                mime.contains("gif") -> "gif"
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                else -> "jpg"
            }
            val dir = File(context.filesDir, subDir).apply {
                if (!exists()) mkdirs()
            }
            val target = File(dir, "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            if (target.exists() && target.length() > 0L) {
                SavedLocalMedia(absolutePath = target.absolutePath, isVideo = isVideo)
            } else {
                null
            }
        }.getOrNull()
    }

    fun deleteFileQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }
}
