package com.bookxpert.profilemanagement.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.LruCache
import androidx.exifinterface.media.ExifInterface
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// In-memory LRU Cache for decoded ImageBitmaps
private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
private val cacheSize = (maxMemory / 8).coerceAtLeast(1024)
private val imageCache = LruCache<String, ImageBitmap>(cacheSize)

@Composable
actual fun rememberLocalImageBitmap(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null

    // Fast synchronous cache hit check (0ms UI thread cost)
    val cachedBitmap = imageCache.get(path)
    if (cachedBitmap != null) {
        return cachedBitmap
    }

    // Asynchronous background thread loading for uncached images
    var imageBitmap by remember(path) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(path) {
        withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                if (file.exists()) {
                    // Downsample options to avoid loading giant Bitmaps into memory
                    val options = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                    BitmapFactory.decodeFile(file.absolutePath, options)

                    var sampleSize = 1
                    val reqWidth = 160
                    val reqHeight = 160
                    if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                        val halfHeight = options.outHeight / 2
                        val halfWidth = options.outWidth / 2
                        while (halfHeight / sampleSize >= reqHeight && halfWidth / sampleSize >= reqWidth) {
                            sampleSize *= 2
                        }
                    }

                    val decodeOptions = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                    }

                    var bitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
                    if (bitmap != null) {
                        try {
                            val exif = ExifInterface(file.absolutePath)
                            val orientation = exif.getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                            )
                            val matrix = Matrix()
                            when (orientation) {
                                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                            }
                            if (!matrix.isIdentity) {
                                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                            }
                        } catch (_: Exception) {}

                        val converted = bitmap.asImageBitmap()
                        imageCache.put(path, converted)
                        withContext(Dispatchers.Main) {
                            imageBitmap = converted
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    return imageBitmap
}
