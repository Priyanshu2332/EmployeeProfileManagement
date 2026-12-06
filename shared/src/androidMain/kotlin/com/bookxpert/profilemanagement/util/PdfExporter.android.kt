package com.bookxpert.profilemanagement.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.bookxpert.profilemanagement.domain.Employee
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

actual class PdfExporter(private val context: Context) {

    actual constructor() : this(AppContextHolder.context)

    actual suspend fun generateAndExportPdf(
        employees: List<Employee>,
        departmentCounts: Map<String, Int>
    ): String = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 portrait
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        paint.color = Color.BLACK
        paint.textSize = 16f
        paint.isFakeBoldText = true

        var y = 40f
        canvas.drawText("Employee Profile Management Report", 40f, y, paint)

        y += 30f
        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText("Total Employees: ${employees.size}", 40f, y, paint)

        y += 25f
        canvas.drawText("Department Summary:", 40f, y, paint)
        y += 20f
        for ((dept, count) in departmentCounts) {
            canvas.drawText("  • $dept: $count", 50f, y, paint)
            y += 18f
        }

        y += 25f
        paint.isFakeBoldText = true
        canvas.drawText("Employee Roster:", 40f, y, paint)
        paint.isFakeBoldText = false
        y += 20f

        for (emp in employees.take(30)) {
            if (y > 800f) break
            canvas.drawText("${emp.name} | ${emp.department} | ${emp.email} | $${emp.salary}", 40f, y, paint)
            y += 18f
        }

        document.finishPage(page)

        val pdfDir = File(context.cacheDir, "pdf_reports")
        if (!pdfDir.exists()) pdfDir.mkdirs()
        val pdfFile = File(pdfDir, "Employee_Report_${System.currentTimeMillis()}.pdf")

        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        pdfFile.absolutePath
    }
}

object AppContextHolder {
    lateinit var context: Context
}
