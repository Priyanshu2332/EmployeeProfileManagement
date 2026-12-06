package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeListScreen(
    viewModel: EmployeeViewModel
) {
    val employees by viewModel.employees.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var employeeToEdit by remember { mutableStateOf<Employee?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employee Profiles") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    employeeToEdit = null
                    showDialog = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->
        if (employees.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No employees found. Tap '+' to add one!")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(employees, key = { it.id }) { employee ->
                    EmployeeCard(
                        employee = employee,
                        onEdit = {
                            employeeToEdit = employee
                            showDialog = true
                        },
                        onDelete = {
                            viewModel.deleteEmployee(employee)
                        }
                    )
                }
            }
        }

        if (showDialog) {
            EmployeeFormDialog(
                employee = employeeToEdit,
                onDismiss = { showDialog = false },
                onSave = { employee ->
                    if (employeeToEdit == null) {
                        viewModel.addEmployee(employee)
                    } else {
                        viewModel.updateEmployee(employee)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
private fun EmployeeCard(
    employee: Employee,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(employee.name, style = MaterialTheme.typography.titleMedium)
                Row {
                    TextButton(onClick = onEdit) {
                        Text("Edit")
                    }
                    TextButton(onClick = onDelete) {
                        Text("Delete")
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Email: ${employee.email}", style = MaterialTheme.typography.bodyMedium)
            Text("Phone: ${employee.phone}", style = MaterialTheme.typography.bodyMedium)
            Text("Department: ${employee.department}", style = MaterialTheme.typography.bodyMedium)
            Text("Skills: ${employee.skills.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EmployeeFormDialog(
    employee: Employee?,
    onDismiss: () -> Unit,
    onSave: (Employee) -> Unit
) {
    var name by remember { mutableStateOf(employee?.name ?: "") }
    var email by remember { mutableStateOf(employee?.email ?: "") }
    var phone by remember { mutableStateOf(employee?.phone ?: "") }
    var department by remember { mutableStateOf(employee?.department ?: "") }
    var skills by remember { mutableStateOf(employee?.skills?.joinToString(", ") ?: "") }
    val salary by remember { mutableStateOf(employee?.salary?.toString() ?: "50000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (employee == null) "Add Employee" else "Edit Employee") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = skills,
                    onValueChange = { skills = it },
                    label = { Text("Skills (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && email.isNotBlank()) {
                        val newEmployee = Employee(
                            id = employee?.id ?: 0,
                            name = name,
                            email = email,
                            phone = phone,
                            normalizedPhone = phone.filter { it.isDigit() },
                            address = employee?.address ?: "Default Address",
                            gender = employee?.gender ?: "Unspecified",
                            department = department,
                            skills = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            employmentType = employee?.employmentType ?: "Full-Time",
                            isActive = true,
                            joiningDate = employee?.joiningDate ?: 0L,
                            salary = salary.toDoubleOrNull() ?: 50000.0,
                            createdAt = employee?.createdAt ?: 0L,
                            updatedAt = 0L
                        )
                        onSave(newEmployee)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
