package com.bookxpert.profilemanagement.presentation.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDashboardScreen(
    viewModel: EmployeeViewModel,
    onSelectEmployee: (Employee) -> Unit
) {
    val stats by viewModel.dashboardStats.collectAsState()
    val top5List by viewModel.top5HighestPaid.collectAsState()
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics & Dashboard") }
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
            // PDF Export Banner Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PDF Export Report", style = MaterialTheme.typography.titleMedium)
                        Text("Export employee roster & department summary to PDF.", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            viewModel.exportPdfReport { path ->
                                exportStatusMessage = "Report exported to: $path"
                            }
                        }
                    ) {
                        Text("Export PDF")
                    }
                }
            }

            if (exportStatusMessage != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(
                        text = exportStatusMessage ?: "",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Stat Cards Grid
            Text("Overview Statistics", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Total", stats.totalEmployees.toString(), MaterialTheme.colorScheme.surfaceVariant, Modifier.weight(1f))
                StatCard("Active", stats.activeEmployees.toString(), Color(0xFFE8F5E9), Modifier.weight(1f))
                StatCard("Inactive", stats.inactiveEmployees.toString(), Color(0xFFFFEBEE), Modifier.weight(1f))
            }

            // Department Breakdown
            Text("Department Breakdown", style = MaterialTheme.typography.titleLarge)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (stats.departmentCounts.isEmpty()) {
                        Text("No data available", color = Color.Gray)
                    } else {
                        stats.departmentCounts.forEach { (dept, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(dept, style = MaterialTheme.typography.bodyMedium)
                                Text("$count employees", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }

            // Top 5 Highest Paid Employees Card
            Text("Top 5 Highest-Paid Employees (Min-Heap)", style = MaterialTheme.typography.titleLarge)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (top5List.isEmpty()) {
                        Text("No employee data available", color = Color.Gray)
                    } else {
                        top5List.forEachIndexed { index, emp ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Badge { Text("#${index + 1}") }
                                    Column {
                                        Text(emp.name, style = MaterialTheme.typography.bodyMedium)
                                        Text(emp.department, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }
                                Text("$${emp.salary}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (index < top5List.size - 1) HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, count: String, bgColor: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count, style = MaterialTheme.typography.headlineMedium)
            Text(title, style = MaterialTheme.typography.labelLarge)
        }
    }
}
