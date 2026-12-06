package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.util.formatSalary
import com.bookxpert.profilemanagement.util.rememberLocalImageBitmap

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeDetailScreen(
    employee: Employee,
    onNavigateBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val profileImageBitmap = rememberLocalImageBitmap(employee.profileImagePath)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employee Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onEdit) {
                        Text("Edit")
                    }
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Avatar & Name
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileImageBitmap != null) {
                            Image(
                                bitmap = profileImageBitmap,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = employee.name.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(employee.name, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(employee.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip(onClick = {}, label = { Text(employee.department) })
                        SuggestionChip(onClick = {}, label = { Text(employee.employmentType) })
                        AssistChip(
                            onClick = {},
                            label = { Text(if (employee.isActive) "Active" else "Inactive") },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (employee.isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                labelColor = if (employee.isActive) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                        )
                    }
                }
            }

            // Contact & Personal Details
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Contact & Personal Info", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    DetailRow("Phone", employee.phone)
                    DetailRow("Address", employee.address)
                    DetailRow("Gender", employee.gender)
                    DetailRow("Salary", formatSalary(employee.salary))
                }
            }

            // Skills
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Skills & Expertise", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        employee.skills.forEach { skill ->
                            FilterChip(selected = true, onClick = {}, label = { Text(skill) })
                        }
                    }
                }
            }

            // Resume Attachment Metadata
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Resume / Attachments", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    if (employee.resumePath != null || employee.resumeName != null) {
                        Text("📄 ${employee.resumeName ?: "Resume.pdf"}", style = MaterialTheme.typography.bodyLarge)
                        Text("Size: ${(employee.resumeSize ?: 0L) / 1024} KB", style = MaterialTheme.typography.bodyMedium)
                        Text("Mime Type: ${employee.resumeMimeType ?: "application/pdf"}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("Path: ${employee.resumePath}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    } else {
                        Text("No resume attached.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }
            }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete Employee") },
                text = { Text("Are you sure you want to delete ${employee.name}? This operation can be undone.") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            showDeleteConfirm = false
                            onDelete()
                            onNavigateBack()
                        }
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
