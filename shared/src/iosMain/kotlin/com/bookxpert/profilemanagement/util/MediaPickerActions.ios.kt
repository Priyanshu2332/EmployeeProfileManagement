package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable

@Composable
actual fun rememberMediaPicker(
    onPhotoSelected: (String) -> Unit,
    onDocumentSelected: (path: String, name: String, size: Long, mimeType: String) -> Unit,
    onError: (String) -> Unit
): MediaPickerActions {
    val iosActions = rememberAndroidMediaPicker(
        onPhotoSelected = onPhotoSelected,
        onDocumentSelected = onDocumentSelected,
        onError = onError
    )
    return MediaPickerActions(
        takePhoto = iosActions.takePhoto,
        pickGallery = iosActions.pickGallery,
        pickDocument = iosActions.pickDocument
    )
}
