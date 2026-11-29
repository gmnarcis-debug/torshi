package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.AppThemeMode
import com.example.ui.navigation.TorshiRoot
import com.example.ui.theme.TorshiWorldTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.TorshiViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TorshiApplication

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = TorshiViewModelFactory(
                    repository = app.repository,
                    themePreferences = app.themePreferences
                )
            )
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val isDarkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                TorshiWorldTheme(darkTheme = isDarkTheme) {
                    TorshiRoot(mainViewModel = mainViewModel)
                }
            }
        }
    }
}
