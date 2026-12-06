package com.bookxpert.profilemanagement

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel
import com.bookxpert.profilemanagement.presentation.compose.EmployeeListScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    MaterialTheme {
        val viewModel = koinViewModel<EmployeeViewModel>()
        EmployeeListScreen(viewModel = viewModel)
    }
}
