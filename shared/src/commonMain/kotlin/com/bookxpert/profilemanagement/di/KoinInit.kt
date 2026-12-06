package com.bookxpert.profilemanagement.di

import com.bookxpert.profilemanagement.data.local.EmployeeDatabase
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatformTools

fun initKoin(database: EmployeeDatabase) {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(appModule(database))
        }
    }
}
