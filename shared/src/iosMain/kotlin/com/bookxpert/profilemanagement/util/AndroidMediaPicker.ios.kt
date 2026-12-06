package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable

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
    return AndroidMediaPickerActions(
        takePhoto = { onError("Camera not supported on iOS in this build.") },
        pickGallery = { onError("Gallery not supported on iOS in this build.") },
        pickDocument = { onError("Document picker not supported on iOS in this build.") }
    )
}
