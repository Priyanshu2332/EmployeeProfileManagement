package com.bookxpert.profilemanagement.util

import com.bookxpert.profilemanagement.domain.Employee

expect class PdfExporter() {
    suspend fun generateAndExportPdf(
        employees: List<Employee>,
        departmentCounts: Map<String, Int>
    ): String
}
