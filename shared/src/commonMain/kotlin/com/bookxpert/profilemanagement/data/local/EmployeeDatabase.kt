package com.bookxpert.profilemanagement.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters

@Database(
    entities = [EmployeeEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(EmployeeConverters::class)
@ConstructedBy(EmployeeDatabaseConstructor::class)
abstract class EmployeeDatabase : RoomDatabase() {

    abstract fun employeeDao(): EmployeeDao
}

@Suppress("KotlinNoActualForExpect")
expect object EmployeeDatabaseConstructor :
    RoomDatabaseConstructor<EmployeeDatabase> {
    override fun initialize(): EmployeeDatabase
}