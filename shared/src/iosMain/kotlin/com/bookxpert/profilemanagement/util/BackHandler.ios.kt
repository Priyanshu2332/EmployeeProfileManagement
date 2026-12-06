package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable

@Composable
actual fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS handles edge swipe navigation natively
}
