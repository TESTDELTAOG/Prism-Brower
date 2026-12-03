package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

class WallpaperStorageManager(private val context: Context) {

    private val wallpapersDir: File
        get() = File(context.filesDir, "wallpapers").apply { if (!exists()) mkdirs() }

    suspend fun importFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            val srcWidth = bounds.outWidth
            val srcHeight = bounds.outHeight
            if (srcWidth <= 0 || srcHeight <= 0) return@withContext null

            val maxDim = max(srcWidth, srcHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 2400) {
                sampleSize *= 2
            }

            val orientation = resolver.openInputStream(uri)?.use { exifStream ->
                runCatching {
                    ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val rotated = applyExifRotation(decoded, orientation)
            val scaled = scaleDownIfNeeded(rotated, 2160)
            val outFile = File(wallpapersDir, "wp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }
            if (scaled !== rotated) scaled.recycle()
            if (rotated !== decoded) rotated.recycle()
            decoded.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun importFromBytes(bytes: ByteArray, fileNameHint: String = "cloud_wp"): String? = withContext(Dispatchers.IO) {
        runCatching {
            if (bytes.isEmpty()) return@withContext null
            val outFile = File(
                wallpapersDir,
                "${fileNameHint.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)}_${System.currentTimeMillis()}.jpg"
            )
            FileOutputStream(outFile).use { fos -> fos.write(bytes) }
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun encodeCompressedWallpaperForCloud(filePath: String, maxBytes: Int = 380_000): Pair<String, Int>? =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(filePath)
                if (!file.exists()) return@withContext null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(filePath, bounds)
                val maxDim = max(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                var sampleSize = 1
                while (maxDim / sampleSize > 1280) {
                    sampleSize *= 2
                }
                val bmp = BitmapFactory.decodeFile(
                    filePath,
                    BitmapFactory.Options().apply { inSampleSize = sampleSize }
                ) ?: return@withContext null

                val scaled = scaleDownIfNeeded(bmp, 1280)
                var quality = 82
                var encodedBytes: ByteArray
                do {
                    val baos = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                    encodedBytes = baos.toByteArray()
                    quality -= 12
                } while (encodedBytes.size > maxBytes && quality >= 30)

                if (scaled !== bmp) scaled.recycle()
                bmp.recycle()
                val b64 = Base64.encodeToString(encodedBytes, Base64.NO_WRAP)
                b64 to encodedBytes.size
            }.getOrNull()
        }

    fun deleteFileIfManaged(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            val base = wallpapersDir.absolutePath
            if (file.absolutePath.startsWith(base) && file.exists()) {
                file.delete()
            }
        }
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxEdge: Int): Bitmap {
        val largest = max(src.width, src.height)
        if (largest <= maxEdge) return src
        val ratio = maxEdge.toFloat() / largest.toFloat()
        val w = (src.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (src.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }

    private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
