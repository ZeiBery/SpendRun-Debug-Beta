package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presentation.launch.LaunchScreen
import com.example.presentation.navigation.SpendRunMainShell
import com.example.presentation.onboarding.OnboardingScreen
import com.example.presentation.viewmodel.AppInitUiState
import com.example.presentation.viewmodel.MainViewModel
import com.example.presentation.viewmodel.SpendRunViewModelFactory
import com.example.ui.theme.SpendRunTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SpendRunApplication).container

        setContent {
            val mainVm: MainViewModel = viewModel(factory = SpendRunViewModelFactory(container))
            val initState by mainVm.initState.collectAsStateWithLifecycle()
            val cachedTheme = remember { container.themePreferenceCache.getThemeMode() }

            val themeMode = (initState as? AppInitUiState.Ready)?.settings?.themeMode ?: cachedTheme

            SpendRunTheme(themeMode = themeMode) {
                when (initState) {
                    AppInitUiState.Loading -> {
                        LaunchScreen()
                    }
                    AppInitUiState.NeedsOnboarding -> {
                        OnboardingScreen(onInitialize = mainVm::initializeApp)
                    }
                    is AppInitUiState.Ready -> {
                        SpendRunMainShell(container = container)
                    }
                }
            }
        }
    }
}
