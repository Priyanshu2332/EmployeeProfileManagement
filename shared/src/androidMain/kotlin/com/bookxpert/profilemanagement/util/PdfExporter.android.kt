package com.bookxpert.profilemanagement.util

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.bookxpert.profilemanagement.domain.Employee
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

actual class PdfExporter actual constructor() {

    actual suspend fun generatePdfBytes(
        employees: List<Employee>,
        departmentCounts: Map<String, Int>
    ): ByteArray = withContext(Dispatchers.IO) {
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
            canvas.drawText("${emp.name} | ${emp.department} | ${emp.email} | ${formatSalary(emp.salary)}", 40f, y, paint)
            y += 18f
        }

        document.finishPage(page)

        val byteArrayOutputStream = ByteArrayOutputStream()
        document.writeTo(byteArrayOutputStream)
        document.close()

        byteArrayOutputStream.toByteArray()
    }
}

@Composable
actual fun rememberPdfExporterLauncher(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): (ByteArray, String) -> Unit {
    val context = LocalContext.current
    var pendingBytes by remember { mutableStateOf<ByteArray?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val bytes = pendingBytes
        if (uri != null && bytes != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(bytes)
                }
                onSuccess()
                try {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(intent)
                } catch (_: Exception) {}
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Failed to save PDF")
            }
        }
        pendingBytes = null
    }

    return { bytes, filename ->
        pendingBytes = bytes
        launcher.launch(filename)
    }
}
