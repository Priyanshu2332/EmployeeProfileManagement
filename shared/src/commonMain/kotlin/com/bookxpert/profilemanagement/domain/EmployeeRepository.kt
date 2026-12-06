package com.bookxpert.profilemanagement.domain

import kotlinx.coroutines.flow.Flow

interface EmployeeRepository {

    fun getAllEmployees(): Flow<List<Employee>>

    suspend fun getEmployeeById(id: Long): Employee?

    suspend fun addEmployee(employee: Employee)

    suspend fun updateEmployee(employee: Employee)

    suspend fun deleteEmployee(employee: Employee)
}