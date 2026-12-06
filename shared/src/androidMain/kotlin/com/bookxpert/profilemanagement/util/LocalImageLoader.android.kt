package com.bookxpert.profilemanagement.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

@Composable
actual fun rememberLocalImageBitmap(path: String?): ImageBitmap? {
    return remember(path) {
        if (path.isNullOrBlank()) null
        else {
            try {
                val file = File(path)
                if (file.exists()) {
                    var bitmap = BitmapFactory.decodeFile(file.absolutePath)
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
                    }
                    bitmap?.asImageBitmap()
                } else null
            } catch (_: Exception) {
                null
            }
        }
    }
}
