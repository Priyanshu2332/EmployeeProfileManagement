package com.bookxpert.profilemanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bookxpert.profilemanagement.data.local.getDatabaseBuilder
import com.bookxpert.profilemanagement.data.local.getRoomDatabase
import com.bookxpert.profilemanagement.di.initKoin

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        com.bookxpert.profilemanagement.util.AppContextHolder.context = applicationContext

        val database = getRoomDatabase(
            getDatabaseBuilder(applicationContext)
        )

        initKoin(database)

        setContent {
            App()
        }
    }
}
