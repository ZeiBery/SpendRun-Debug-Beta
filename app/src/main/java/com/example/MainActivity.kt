package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.ThemeMode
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

            val themeMode = (initState as? AppInitUiState.Ready)?.settings?.themeMode ?: ThemeMode.SYSTEM

            SpendRunTheme(themeMode = themeMode) {
                when (initState) {
                    AppInitUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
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
