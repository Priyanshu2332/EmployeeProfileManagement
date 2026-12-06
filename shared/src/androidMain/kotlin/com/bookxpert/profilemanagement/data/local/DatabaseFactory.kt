package com.bookxpert.profilemanagement.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(
    context: Context
): RoomDatabase.Builder<EmployeeDatabase> {

    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("employee.db")

    return Room.databaseBuilder<EmployeeDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
        factory = { EmployeeDatabaseConstructor.initialize() }
    )
}