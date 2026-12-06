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
import com.bookxpert.profilemanagement.util.BackHandler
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
        val backStack = remember { mutableStateOf(listOf<Screen>(Screen.List)) }
        val currentScreen = backStack.value.lastOrNull() ?: Screen.List

        // Handle Android system back button properly using KMP BackHandler
        BackHandler(enabled = backStack.value.size > 1) {
            backStack.value = backStack.value.dropLast(1)
        }

        Box(modifier = Modifier.fillMaxSize()) {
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
                            onAddClick = { backStack.value = backStack.value + Screen.Form(null) },
                            onSelectEmployee = { emp -> backStack.value = backStack.value + Screen.Detail(emp) },
                            onEditEmployee = { emp -> backStack.value = backStack.value + Screen.Form(emp) },
                            onSettingsClick = { backStack.value = backStack.value + Screen.Settings },
                            onDashboardClick = {
                                backStack.value = listOf(Screen.Dashboard)
                            }
                        )
                    }
                    is Screen.Dashboard -> {
                        EmployeeDashboardScreen(
                            viewModel = viewModel,
                            onSelectEmployee = { emp -> backStack.value = backStack.value + Screen.Detail(emp) },
                            onEmployeesClick = {
                                backStack.value = listOf(Screen.List)
                            }
                        )
                    }
                    is Screen.Settings -> {
                        SettingsScreen(
                            onNavigateBack = { backStack.value = backStack.value.dropLast(1) }
                        )
                    }
                    is Screen.Form -> {
                        EmployeeFormScreen(
                            employee = screen.employee,
                            onNavigateBack = { backStack.value = backStack.value.dropLast(1) },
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
                            onNavigateBack = { backStack.value = backStack.value.dropLast(1) },
                            onEdit = {
                                backStack.value = backStack.value.dropLast(1) + Screen.Form(screen.employee)
                            },
                            onDelete = {
                                viewModel.deleteEmployee(screen.employee)
                                backStack.value = backStack.value.dropLast(1)
                            }
                        )
                    }
                }
            }
        }
    }
}
