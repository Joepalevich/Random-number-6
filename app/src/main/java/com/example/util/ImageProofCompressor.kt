package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageProofCompressor {
    private const val MAX_DIMENSION = 640
    private const val MAX_BASE64_LENGTH = 360_000

    suspend fun compressUriToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext Result.failure(IllegalStateException("File gambar tidak dapat dibaca"))

                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)

                var sampleSize = 1
                val largest = max(boundsOpts.outWidth, boundsOpts.outHeight)
                if (largest > MAX_DIMENSION) {
                    while (largest / (sampleSize * 2) >= MAX_DIMENSION) {
                        sampleSize *= 2
                    }
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                    ?: return@withContext Result.failure(IllegalStateException("Format gambar tidak valid"))

                val scale = MAX_DIMENSION.toFloat() / max(decoded.width, decoded.height).coerceAtLeast(1)
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        decoded,
                        (decoded.width * scale).roundToInt().coerceAtLeast(1),
                        (decoded.height * scale).roundToInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    decoded
                }

                var quality = 78
                var encoded: String
                do {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    quality -= 12
                } while (encoded.length > MAX_BASE64_LENGTH && quality >= 30)

                if (scaled !== decoded) decoded.recycle()
                scaled.recycle()

                if (encoded.length > 440_000) {
                    Result.failure(IllegalStateException("Ukuran gambar terlalu besar, pilih gambar lain"))
                } else {
                    Result.success(encoded)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
