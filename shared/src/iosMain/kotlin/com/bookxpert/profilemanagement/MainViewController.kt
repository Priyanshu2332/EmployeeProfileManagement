package com.bookxpert.profilemanagement

import androidx.compose.ui.window.ComposeUIViewController
import com.bookxpert.profilemanagement.data.local.getDatabaseBuilder
import com.bookxpert.profilemanagement.data.local.getRoomDatabase
import com.bookxpert.profilemanagement.di.initKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {

    val database = getRoomDatabase(
        getDatabaseBuilder()
    )

    initKoin(database)

    return ComposeUIViewController {
        App()
    }
}
