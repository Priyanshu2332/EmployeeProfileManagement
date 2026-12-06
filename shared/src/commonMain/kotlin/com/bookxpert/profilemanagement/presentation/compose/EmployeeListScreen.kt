package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.domain.Department
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.domain.EmploymentType
import com.bookxpert.profilemanagement.domain.SortOrder
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeListScreen(
    viewModel: EmployeeViewModel,
    onAddClick: () -> Unit,
    onSelectEmployee: (Employee) -> Unit,
    onEditEmployee: (Employee) -> Unit
) {
    val employees by viewModel.filteredEmployees.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDepts by viewModel.selectedDepartments.collectAsState()
    val selectedTypes by viewModel.selectedEmploymentTypes.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val undoAvailable by viewModel.undoAvailable.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var employeeToDelete by remember { mutableStateOf<Employee?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val activeFilterCount = selectedDepts.size + selectedTypes.size + (if (activeFilter != null) 1 else 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employees") },
                actions = {
                    // Sort Menu Button
                    IconButton(onClick = { showSortMenu = true }) {
                        Text("⇅", style = MaterialTheme.typography.titleLarge)
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = { Text(order.displayName) },
                                onClick = {
                                    viewModel.setSortOrder(order)
                                    showSortMenu = false
                                }
                            )
                        }
                    }

                    // Filter Sheet Button
                    IconButton(onClick = { showFilterSheet = true }) {
                        BadgedBox(
                            badge = {
                                if (activeFilterCount > 0) {
                                    Badge { Text(activeFilterCount.toString()) }
                                }
                            }
                        ) {
                            Text("⚙", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text("+")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search by name, email, or department...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (employees.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No employees found", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Try adjusting your search or filter settings.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(employees, key = { it.id }) { employee ->
                        EmployeeItemCard(
                            employee = employee,
                            onClick = { onSelectEmployee(employee) },
                            onEdit = { onEditEmployee(employee) },
                            onDelete = { employeeToDelete = employee }
                        )
                    }
                }
            }
        }

        // Filter Bottom Sheet
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter Employees", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Clear All")
                        }
                    }

                    // Department Filter
                    Text("Department", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Department.entries.forEach { dept ->
                            FilterChip(
                                selected = selectedDepts.contains(dept),
                                onClick = { viewModel.toggleDepartmentFilter(dept) },
                                label = { Text(dept.displayName) }
                            )
                        }
                    }

                    // Employment Type Filter
                    Text("Employment Type", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmploymentType.entries.forEach { empType ->
                            FilterChip(
                                selected = selectedTypes.contains(empType),
                                onClick = { viewModel.toggleEmploymentTypeFilter(empType) },
                                label = { Text(empType.displayName) }
                            )
                        }
                    }

                    // Active Status Filter
                    Text("Status", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = (activeFilter == null),
                            onClick = { viewModel.setActiveFilter(null) },
                            label = { Text("All") }
                        )
                        FilterChip(
                            selected = (activeFilter == true),
                            onClick = { viewModel.setActiveFilter(true) },
                            label = { Text("Active Only") }
                        )
                        FilterChip(
                            selected = (activeFilter == false),
                            onClick = { viewModel.setActiveFilter(false) },
                            label = { Text("Inactive Only") }
                        )
                    }

                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Apply Filters")
                    }
                }
            }
        }

        // Delete Confirmation Dialog
        if (employeeToDelete != null) {
            AlertDialog(
                onDismissRequest = { employeeToDelete = null },
                title = { Text("Delete Employee") },
                text = { Text("Delete ${employeeToDelete?.name}? You can undo this action within 5 seconds.") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            val emp = employeeToDelete
                            employeeToDelete = null
                            if (emp != null) {
                                viewModel.deleteEmployee(emp)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Deleted ${emp.name}",
                                        actionLabel = "UNDO",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undoDelete()
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { employeeToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun EmployeeItemCard(
    employee: Employee,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Initials Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = employee.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Information Block
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(employee.name, style = MaterialTheme.typography.titleMedium)
                    Text("$${employee.salary.toInt()}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(employee.email, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SuggestionChip(onClick = {}, label = { Text(employee.department, style = MaterialTheme.typography.labelSmall) })
                    SuggestionChip(onClick = {}, label = { Text(employee.employmentType, style = MaterialTheme.typography.labelSmall) })
                }
            }

            // Context Menu Button
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Text("⋮", style = MaterialTheme.typography.titleLarge)
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(text = { Text("View Details") }, onClick = { showMenu = false; onClick() })
                    DropdownMenuItem(text = { Text("Edit Profile") }, onClick = { showMenu = false; onEdit() })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { showMenu = false; onDelete() })
                }
            }
        }
    }
}
