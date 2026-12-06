package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun rememberLocalImageBitmap(path: String?): ImageBitmap?
