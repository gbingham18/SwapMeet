package com.grantbingham.swapmeet.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream
import java.util.UUID

class StorageRepository {

    private val storage by lazy { FirebaseStorage.getInstance() }

    suspend fun uploadImage(context: Context, uri: Uri, path: String): String {
        val bytes = compressImage(context, uri)
        val fileName = "${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child("$path/$fileName")
        ref.putBytes(bytes).await()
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
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI: $uri")
        val original = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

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
}
