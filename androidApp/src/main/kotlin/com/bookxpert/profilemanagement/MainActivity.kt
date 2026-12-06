package com.bookxpert.profilemanagement

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.bookxpert.profilemanagement.data.local.getDatabaseBuilder
import com.bookxpert.profilemanagement.data.local.getRoomDatabase
import com.bookxpert.profilemanagement.di.initKoin
import com.bookxpert.profilemanagement.presentation.ThemeMode
import com.bookxpert.profilemanagement.presentation.ThemePreferences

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
            val themeMode by ThemePreferences.themeMode.collectAsState()
            val isSystemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            App()
        }
    }
}
