package com.bookxpert.profilemanagement.util

import com.bookxpert.profilemanagement.domain.Employee

actual class PdfExporter {

    actual suspend fun generateAndExportPdf(
        employees: List<Employee>,
        departmentCounts: Map<String, Int>
    ): String {
        return "PDF Export generated for ${employees.size} employees."
    }
}
