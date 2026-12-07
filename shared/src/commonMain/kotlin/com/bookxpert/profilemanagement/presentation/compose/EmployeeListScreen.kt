package com.bookxpert.profilemanagement.presentation.compose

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.domain.Department
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.domain.EmploymentType
import com.bookxpert.profilemanagement.domain.SortOrder
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel
import com.bookxpert.profilemanagement.util.formatDate
import com.bookxpert.profilemanagement.util.formatSalary
import com.bookxpert.profilemanagement.util.rememberLocalImageBitmap
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeListScreen(
    viewModel: EmployeeViewModel,
    onAddClick: () -> Unit,
    onSelectEmployee: (Employee) -> Unit,
    onEditEmployee: (Employee) -> Unit,
    onSettingsClick: () -> Unit,
    onDashboardClick: () -> Unit
) {
    val employees by viewModel.filteredEmployees.collectAsState()
    val hasMore by viewModel.hasMoreEmployees.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDepts by viewModel.selectedDepartments.collectAsState()
    val selectedTypes by viewModel.selectedEmploymentTypes.collectAsState()
    val selectedStatuses by viewModel.selectedStatuses.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var employeeToDelete by remember { mutableStateOf<Employee?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var isAtTopBeforeChange by remember { mutableStateOf(true) }

    // Continuously monitor scroll position to know if user was at top before sorting/search/filtering
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { index ->
                isAtTopBeforeChange = (index < 2)
            }
    }

    // When new employees list is emitted, if user was at top before sorting/filtering, keep at top
    LaunchedEffect(employees) {
        if (isAtTopBeforeChange) {
            listState.scrollToItem(0, 0)
        }
    }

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
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("👥") },
                    label = { Text("Employees") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onDashboardClick,
                    icon = { Text("📊") },
                    label = { Text("Dashboard") }
                )
            }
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
                    items(
                        items = employees,
                        key = { it.id },
                        contentType = { "employee_card" }
                    ) { employee ->
                        EmployeeItemCard(
                            employee = employee,
                            searchQuery = searchQuery,
                            onClick = { onSelectEmployee(employee) },
                            onEdit = { onEditEmployee(employee) },
                            onDelete = { employeeToDelete = employee }
                        )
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

    // Remember expensive formatting and annotation calculations
    val formattedSalary = remember(employee.salary) { formatSalary(employee.salary) }
    val formattedDate = remember(employee.joiningDate) { formatDate(employee.joiningDate) }
    val highlightedName = remember(employee.name, searchQuery) { highlightSearchMatch(employee.name, searchQuery) }
    val highlightedEmail = remember(employee.email, searchQuery) { highlightSearchMatch(employee.email, searchQuery) }
    val highlightedDept = remember(employee.department, searchQuery) { highlightSearchMatch(employee.department, searchQuery) }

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
                // 1. Circular Profile Avatar (photo or initials fallback)
                Box(
                    modifier = Modifier
                        .size(60.dp)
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

                // Information Block displaying all 7 required details
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 2. Full employee name (with search highlight)
                        Text(
                            text = highlightedName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        // 5. Salary formatted with ₹ and Indian grouping
                        Text(
                            text = formattedSalary,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Email with search highlight
                    Text(
                        text = highlightedEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 3. Department badge (with search highlight)
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = highlightedDept,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        // 4. Employment type chip
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = employee.employmentType,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 6. Joining date formatted as DD MMM YYYY
                        Text(
                            text = "Joined: $formattedDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        // 7. Active / Inactive status label badge
                        Surface(
                            color = if (employee.isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = if (employee.isActive) "Active" else "Inactive",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (employee.isActive) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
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
 * Highlights matching portions of text case-insensitively across Name, Email, and Department.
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
        withStyle(SpanStyle(background = Color(0xFFFFEB3B), fontWeight = FontWeight.Bold, color = Color.Black)) {
            append(text.substring(startIndex, endIndex))
        }
        append(text.substring(endIndex))
    }
}
