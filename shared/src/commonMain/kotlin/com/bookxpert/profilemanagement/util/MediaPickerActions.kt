package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable

data class MediaPickerActions(
    val takePhoto: () -> Unit,
    val pickGallery: () -> Unit,
    val pickDocument: () -> Unit
)

@Composable
expect fun rememberMediaPicker(
    onPhotoSelected: (String) -> Unit,
    onDocumentSelected: (path: String, name: String, size: Long, mimeType: String) -> Unit,
    onError: (String) -> Unit
): MediaPickerActions
