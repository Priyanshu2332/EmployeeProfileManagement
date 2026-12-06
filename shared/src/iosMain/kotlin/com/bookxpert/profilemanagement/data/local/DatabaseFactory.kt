package com.bookxpert.profilemanagement.data.local

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSDocumentDirectory

fun getDatabaseBuilder(): RoomDatabase.Builder<EmployeeDatabase> {
    val dbFilePath = documentDirectory() + "/employee.db"

    return Room.databaseBuilder<EmployeeDatabase>(
        name = dbFilePath,
        factory = { EmployeeDatabaseConstructor.initialize() }
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null
    )

    return requireNotNull(documentDirectory?.path)
}