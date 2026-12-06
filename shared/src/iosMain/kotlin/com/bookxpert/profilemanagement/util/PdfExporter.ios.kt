package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable
import com.bookxpert.profilemanagement.domain.Employee

actual class PdfExporter actual constructor() {
    actual suspend fun generatePdfBytes(
        employees: List<Employee>,
        departmentCounts: Map<String, Int>
    ): ByteArray {
        return ByteArray(0)
    }
}

@Composable
actual fun rememberPdfExporterLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): (ByteArray, String) -> Unit {
    return { _, _ ->
        onError("PDF export is supported on Android targets.")
    }
}
