package com.grantbingham.swapmeet.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.exifinterface.media.ExifInterface
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import java.io.ByteArrayOutputStream
import java.util.UUID

class StorageRepository {

    private val storage by lazy { FirebaseStorage.getInstance() }

    suspend fun uploadImage(context: Context, uri: Uri, path: String): String {
        val mimeType = context.contentResolver.getType(uri)
        if (mimeType?.startsWith("video/") == true) {
            return uploadVideo(context, uri, path, mimeType)
        }
        val bytes = compressImage(context, uri)
        val fileName = "${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child("$path/$fileName")
        ref.putBytes(bytes).await()
        return ref.downloadUrl.await().toString()
    }

    // Videos can't go through the bitmap compressor, so they upload as-is.
    // Users are told a length limit; the size cap (here and in storage.rules)
    // is a backstop. The picker runs both checks before accepting so users get
    // feedback before a doomed upload starts.
    private suspend fun uploadVideo(
        context: Context,
        uri: Uri,
        path: String,
        mimeType: String,
    ): String {
        if (isVideoTooLong(context, uri)) {
            throw IllegalArgumentException("Video exceeds $MAX_VIDEO_SECONDS second limit")
        }
        val size = mediaSizeBytes(context, uri)
        if (size > MAX_VIDEO_BYTES) {
            throw IllegalArgumentException("Video exceeds ${MAX_VIDEO_BYTES / (1024 * 1024)} MB limit")
        }
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "mp4"
        val fileName = "${UUID.randomUUID()}.$extension"
        val ref = storage.reference.child("$path/$fileName")
        val metadata = StorageMetadata.Builder()
            .setContentType(mimeType)
            .build()
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI: $uri")
        stream.use { ref.putStream(it, metadata).await() }
        return ref.downloadUrl.await().toString()
    }

    suspend fun uploadImages(
        context: Context,
        uris: List<String>,
        path: String,
    ): List<String> {
        return uris.map { uriString ->
            if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                uploadImage(context, Uri.parse(uriString), path)
            } else {
                uriString
            }
        }
    }

    suspend fun deleteImage(url: String) {
        try {
            storage.getReferenceFromUrl(url).delete().await()
        } catch (_: Exception) {
        }
    }

    private fun compressImage(context: Context, uri: Uri): ByteArray {
        // Camera JPEGs are often stored sideways with an EXIF orientation tag.
        // BitmapFactory ignores that tag and re-encoding drops it, so read the
        // orientation up front and bake the rotation into the pixels.
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI: $uri")
        val decoded = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        val original = applyOrientation(decoded, orientation)

        val maxDimension = 1024
        val scale = if (original.width > original.height) {
            maxDimension.toFloat() / original.width
        } else {
            maxDimension.toFloat() / original.height
        }

        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt(),
                (original.height * scale).toInt(),
                true,
            )
        } else {
            original
        }

        val outputStream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        if (scaled !== original) scaled.recycle()
        original.recycle()
        return outputStream.toByteArray()
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bitmap
        }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }

    companion object {
        const val MAX_VIDEO_BYTES = 100L * 1024L * 1024L

        // Returns -1 if the provider doesn't report a size; the storage rules
        // are the backstop in that case.
        fun mediaSizeBytes(context: Context, uri: Uri): Long {
            return context.contentResolver.openAssetFileDescriptor(uri, "r")
                ?.use { it.length } ?: -1L
        }

        // The limit users are told about. A clip trimmed to "30 seconds" often
        // reports a few hundred ms over, so anything under 31 s passes.
        const val MAX_VIDEO_SECONDS = 30
        private const val MAX_VIDEO_DURATION_MS = (MAX_VIDEO_SECONDS + 1) * 1000L - 1

        // Returns -1 if the duration can't be read; the size cap still applies.
        fun videoDurationMs(context: Context, uri: Uri): Long {
            val retriever = MediaMetadataRetriever()
            return try {
                retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: -1L
            } catch (_: Exception) {
                -1L
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }

        fun isVideoTooLong(context: Context, uri: Uri): Boolean =
            videoDurationMs(context, uri) > MAX_VIDEO_DURATION_MS
    }
}
