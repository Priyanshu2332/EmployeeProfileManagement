package com.bookxpert.profilemanagement.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity)

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Delete
    suspend fun deleteEmployee(employee: EmployeeEntity)

    @Query("SELECT * FROM employees ORDER BY name ASC")
    fun getAllEmployees(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeById(id: Long): EmployeeEntity?

    @Query("""
        SELECT * FROM employees
        WHERE name LIKE '%' || :query || '%'
        OR email LIKE '%' || :query || '%'
        OR department LIKE '%' || :query || '%'
    """)
    fun searchEmployees(query: String): Flow<List<EmployeeEntity>>
}