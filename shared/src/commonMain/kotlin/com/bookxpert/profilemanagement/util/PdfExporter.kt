package com.bookxpert.profilemanagement.util

import androidx.compose.runtime.Composable
import com.bookxpert.profilemanagement.domain.Employee

expect class PdfExporter() {
    suspend fun generatePdfBytes(
        employees: List<Employee>,
        departmentCounts: Map<String, Int>
    ): ByteArray
}

@Composable
expect fun rememberPdfExporterLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): (ByteArray, String) -> Unit
