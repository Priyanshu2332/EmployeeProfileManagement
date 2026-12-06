package com.bookxpert.profilemanagement.di

import com.bookxpert.profilemanagement.data.local.EmployeeDatabase
import com.bookxpert.profilemanagement.data.local.EmployeeDao
import com.bookxpert.profilemanagement.data.EmployeeRepositoryImpl
import com.bookxpert.profilemanagement.domain.EmployeeRepository
import com.bookxpert.profilemanagement.presentation.EmployeeViewModel
import org.koin.dsl.module

fun appModule(database: EmployeeDatabase) = module {

    single<EmployeeDatabase> { database }

    single<EmployeeDao> {
        get<EmployeeDatabase>().employeeDao()
    }

    single<EmployeeRepository> {
        EmployeeRepositoryImpl(get())
    }

    factory {
        EmployeeViewModel(get())
    }
}