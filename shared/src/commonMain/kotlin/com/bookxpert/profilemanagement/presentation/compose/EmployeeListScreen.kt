package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.domain.Department
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.domain.EmploymentType
import com.bookxpert.profilemanagement.domain.SortOrder
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel
import com.bookxpert.profilemanagement.util.formatDate
import com.bookxpert.profilemanagement.util.rememberLocalImageBitmap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeListScreen(
    viewModel: EmployeeViewModel,
    onAddClick: () -> Unit,
    onSelectEmployee: (Employee) -> Unit,
    onEditEmployee: (Employee) -> Unit,
    onSettingsClick: () -> Unit
) {
    val employees by viewModel.filteredEmployees.collectAsState()
    val hasMore by viewModel.hasMoreEmployees.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDepts by viewModel.selectedDepartments.collectAsState()
    val selectedTypes by viewModel.selectedEmploymentTypes.collectAsState()
    val selectedStatuses by viewModel.selectedStatuses.collectAsState()
//    val sortOrder by viewModel.sortOrder.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var employeeToDelete by remember { mutableStateOf<Employee?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Infinite scroll pagination trigger
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                if (lastIndex != null && lastIndex >= employees.size - 3 && hasMore) {
                    viewModel.loadMore()
                }
            }
    }

    val activeFilterCount = selectedDepts.size + selectedTypes.size + selectedStatuses.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employees (${employees.size}${if (hasMore) "+" else ""})") },
                actions = {
                    // Settings Gear Icon Button
                    IconButton(onClick = onSettingsClick) {
                        Text("⚙", style = MaterialTheme.typography.titleLarge)
                    }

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
                            Text("🎚️", style = MaterialTheme.typography.titleMedium)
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
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.clearFilters() }) {
                            Text("Clear Filters")
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(employees, key = { it.id }) { employee ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            EmployeeItemCard(
                                employee = employee,
                                searchQuery = searchQuery,
                                onClick = { onSelectEmployee(employee) },
                                onEdit = { onEditEmployee(employee) },
                                onDelete = { employeeToDelete = employee }
                            )
                        }
                    }

                    if (hasMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(32.dp))
                            }
                        }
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

                    // Employee Status Filter (Active / Inactive multi-select)
                    Text("Employee Status", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedStatuses.contains(true),
                            onClick = { viewModel.toggleStatusFilter(true) },
                            label = { Text("Active") }
                        )
                        FilterChip(
                            selected = selectedStatuses.contains(false),
                            onClick = { viewModel.toggleStatusFilter(false) },
                            label = { Text("Inactive") }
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
    searchQuery: String,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val profileImageBitmap = rememberLocalImageBitmap(employee.profileImagePath)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { showMenu = true }
                )
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular Avatar with image or initials fallback
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (profileImageBitmap != null) {
                        Image(
                            bitmap = profileImageBitmap,
                            contentDescription = employee.name,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = employee.name.take(1).uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Information Block matching assignment exactly
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Highlight search match in name
                        Text(
                            text = highlightSearchMatch(employee.name, searchQuery),
                            style = MaterialTheme.typography.titleMedium
                        )
                        // Salary formatted with currency symbol
                        Text(
                            text = "$${employee.salary.toInt()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    // Joining date formatted as DD MMM YYYY
                    Text(
                        text = "Joined: ${formatDate(employee.joiningDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SuggestionChip(onClick = {}, label = { Text(employee.department, style = MaterialTheme.typography.labelSmall) })
                        SuggestionChip(onClick = {}, label = { Text(employee.employmentType, style = MaterialTheme.typography.labelSmall) })
                        // Active / Inactive status indicator
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (employee.isActive) Color(0xFF4CAF50) else Color(0xFFF44336))
                        )
                    }
                }
            }

            // Long-press Context Menu Dropdown
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("View Details") },
                    onClick = {
                        showMenu = false
                        onClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        showMenu = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                    onClick = {
                        showMenu = false
                        onDelete()
                    }
                )
            }
        }
    }
}

/**
 * Highlights matching portions of the employee name case-insensitively.
 */
private fun highlightSearchMatch(text: String, query: String): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()
    val startIndex = lowerText.indexOf(lowerQuery)
    if (startIndex == -1) return AnnotatedString(text)
    val endIndex = startIndex + query.length

    return buildAnnotatedString {
        append(text.substring(0, startIndex))
        withStyle(SpanStyle(background = Color(0xFFFFEB3B), fontWeight = FontWeight.Bold)) {
            append(text.substring(startIndex, endIndex))
        }
        append(text.substring(endIndex))
    }
}
