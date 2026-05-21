package com.snapwork.weatherapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.snapwork.weatherapp.presentation.components.SkyCastTheme
import com.snapwork.weatherapp.presentation.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity bootstrap class hosting Jetpack Compose and Hilt entry points.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkyCastTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Root NavHost inside beautiful Material 3 Scaffold context
                    AppNavigation(
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
