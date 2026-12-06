package com.bookxpert.profilemanagement.util

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream

data class AndroidMediaPickerActions(
    val takePhoto: () -> Unit,
    val pickGallery: () -> Unit,
    val pickDocument: () -> Unit
)

@Composable
fun rememberAndroidMediaPicker(
    onPhotoSelected: (String) -> Unit,
    onDocumentSelected: (path: String, name: String, size: Long, mimeType: String) -> Unit,
    onError: (String) -> Unit
): AndroidMediaPickerActions {
    val context = LocalContext.current

    var pendingCameraAction by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            try {
                val file = File(context.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                onPhotoSelected(file.absolutePath)
            } catch (e: Exception) {
                onError("Failed to save captured photo: ${e.localizedMessage}")
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val file = File(context.filesDir, "gallery_${System.currentTimeMillis()}.jpg")
                inputStream?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                onPhotoSelected(file.absolutePath)
            } catch (e: Exception) {
                onError("Failed to load gallery image: ${e.localizedMessage}")
            }
        }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                var fileName = "document.pdf"
                var fileSize = 0L
                var mimeType = context.contentResolver.getType(uri) ?: "application/pdf"

                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex != -1) fileName = cursor.getString(nameIndex) ?: "document.pdf"
                        if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
                    }
                }

                // Validate file size (max 5 MB)
                if (fileSize > 5 * 1024 * 1024) {
                    onError("File exceeds maximum allowed size of 5 MB.")
                    return@rememberLauncherForActivityResult
                }

                // Validate extension and MIME type strictly for PDF, DOC, DOCX ONLY (Reject images and other formats)
                val lowerName = fileName.lowercase()
                val isPdf = lowerName.endsWith(".pdf") || mimeType.contains("pdf", ignoreCase = true)
                val isDoc = lowerName.endsWith(".doc") || lowerName.endsWith(".docx") || mimeType.contains("word", ignoreCase = true) || mimeType.contains("document", ignoreCase = true)
                val isImage = lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") || lowerName.endsWith(".gif") || mimeType.contains("image", ignoreCase = true)

                if (isImage || (!isPdf && !isDoc)) {
                    onError("Only PDF, DOC, and DOCX resume formats are accepted. Images and unsupported files are rejected.")
                    return@rememberLauncherForActivityResult
                }

                val inputStream = context.contentResolver.openInputStream(uri)
                val destFile = File(context.filesDir, "resume_${System.currentTimeMillis()}_$fileName")
                inputStream?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }

                onDocumentSelected(destFile.absolutePath, fileName, fileSize, mimeType)
            } catch (e: Exception) {
                onError("Failed to attach document: ${e.localizedMessage}")
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            if (pendingCameraAction) {
                cameraPreviewLauncher.launch(null)
                pendingCameraAction = false
            }
        } else {
            pendingCameraAction = false
            val activity = context as? Activity
            if (activity != null && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)) {
                showSettingsDialog = true
            } else {
                onError("Camera permission is required to take photos.")
            }
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Camera Permission Required") },
            text = { Text("Camera permission was permanently denied. Please enable it in App Settings to take photos.") },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    return remember {
        AndroidMediaPickerActions(
            takePhoto = {
                val permission = Manifest.permission.CAMERA
                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                    cameraPreviewLauncher.launch(null)
                } else {
                    pendingCameraAction = true
                    permissionLauncher.launch(permission)
                }
            },
            pickGallery = {
                galleryLauncher.launch("image/*")
            },
            pickDocument = {
                documentLauncher.launch(arrayOf(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                ))
            }
        )
    }
}
