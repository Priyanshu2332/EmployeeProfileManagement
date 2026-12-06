package com.bookxpert.profilemanagement

import androidx.compose.animation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel
import com.bookxpert.profilemanagement.presentation.ThemeMode
import com.bookxpert.profilemanagement.presentation.ThemePreferences
import com.bookxpert.profilemanagement.presentation.compose.*
import org.koin.compose.viewmodel.koinViewModel

private sealed interface Screen {
    object List : Screen
    object Dashboard : Screen
    object Settings : Screen
    data class Form(val employee: Employee? = null) : Screen
    data class Detail(val employee: Employee) : Screen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val themeMode by ThemePreferences.themeMode.collectAsState()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    ) {
        val viewModel = koinViewModel<EmployeeViewModel>()
        var currentScreen by remember { mutableStateOf<Screen>(Screen.List) }

        Scaffold(
            bottomBar = {
                // Bottom navigation contains ONLY Employees and Dashboard tabs as requested
                if (currentScreen is Screen.List || currentScreen is Screen.Dashboard) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentScreen is Screen.List,
                            onClick = { currentScreen = Screen.List },
                            icon = { Text("👥") },
                            label = { Text("Employees") }
                        )
                        NavigationBarItem(
                            selected = currentScreen is Screen.Dashboard,
                            onClick = { currentScreen = Screen.Dashboard },
                            icon = { Text("📊") },
                            label = { Text("Dashboard") }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn() + scaleIn(initialScale = 0.95f) togetherWith fadeOut() + scaleOut(targetScale = 1.05f)
                    }
                ) { screen ->
                    when (screen) {
                        is Screen.List -> {
                            EmployeeListScreen(
                                viewModel = viewModel,
                                onAddClick = { currentScreen = Screen.Form(null) },
                                onSelectEmployee = { emp -> currentScreen = Screen.Detail(emp) },
                                onEditEmployee = { emp -> currentScreen = Screen.Form(emp) },
                                onSettingsClick = { currentScreen = Screen.Settings }
                            )
                        }
                        is Screen.Dashboard -> {
                            EmployeeDashboardScreen(
                                viewModel = viewModel,
                                onSelectEmployee = { emp -> currentScreen = Screen.Detail(emp) }
                            )
                        }
                        is Screen.Settings -> {
                            SettingsScreen(
                                onNavigateBack = { currentScreen = Screen.List }
                            )
                        }
                        is Screen.Form -> {
                            EmployeeFormScreen(
                                employee = screen.employee,
                                onNavigateBack = { currentScreen = Screen.List },
                                onSave = { emp, callback ->
                                    if (screen.employee == null) {
                                        viewModel.addEmployee(emp, callback)
                                    } else {
                                        viewModel.updateEmployee(emp, callback)
                                    }
                                }
                            )
                        }
                        is Screen.Detail -> {
                            EmployeeDetailScreen(
                                employee = screen.employee,
                                onNavigateBack = { currentScreen = Screen.List },
                                onEdit = { currentScreen = Screen.Form(screen.employee) },
                                onDelete = {
                                    viewModel.deleteEmployee(screen.employee)
                                    currentScreen = Screen.List
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
