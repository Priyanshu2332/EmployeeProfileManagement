package com.bookxpert.profilemanagement.data

import com.bookxpert.profilemanagement.data.local.EmployeeDao
import com.bookxpert.profilemanagement.data.local.toDomain
import com.bookxpert.profilemanagement.data.local.toEntity
import com.bookxpert.profilemanagement.domain.Employee
import com.bookxpert.profilemanagement.domain.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EmployeeRepositoryImpl(
    private val employeeDao: EmployeeDao
) : EmployeeRepository {

    override fun getAllEmployees(): Flow<List<Employee>> {
        return employeeDao.getAllEmployees().map { employees ->
            employees.map { it.toDomain() }
        }
    }

    override suspend fun getEmployeeById(id: Long): Employee? {
        return employeeDao.getEmployeeById(id)?.toDomain()
    }

    override suspend fun addEmployee(employee: Employee) {
        employeeDao.insertEmployee(employee.toEntity())
    }

    override suspend fun updateEmployee(employee: Employee) {
        employeeDao.updateEmployee(employee.toEntity())
    }

    override suspend fun deleteEmployee(employee: Employee) {
        employeeDao.deleteEmployee(employee.toEntity())
    }
}