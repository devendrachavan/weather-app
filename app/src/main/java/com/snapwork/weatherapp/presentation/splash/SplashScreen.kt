package com.snapwork.weatherapp.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapwork.weatherapp.presentation.components.BackgroundGradient
import com.snapwork.weatherapp.presentation.components.ElectricCyan
import com.snapwork.weatherapp.presentation.components.GlowingBlue
import com.snapwork.weatherapp.presentation.components.SunAmber
import com.snapwork.weatherapp.presentation.components.TextPrimary
import com.snapwork.weatherapp.presentation.components.TextSecondary
import kotlinx.coroutines.delay

/**
 * Splash Screen rendering a beautiful glowing weather icon, performing animated transitions,
 * and routing the user to the proper screen.
 */
@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.4f) }
    val alpha = remember { Animatable(0f) }
    
    val navState by viewModel.navigationState.collectAsState()

    LaunchedEffect(key1 = true) {
        // Trigger parallel fade and scale animations
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 1000)
        )
        alpha.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 800)
        )
        
        // Wait 1.5 seconds for visual impact
        delay(1500)
        
        // Check session and navigate
        viewModel.checkSession()
    }

    // React to navigation events
    LaunchedEffect(key1 = navState) {
        when (navState) {
            is SplashNavigationState.NavigateToHome -> onNavigateToHome()
            is SplashNavigationState.NavigateToLogin -> onNavigateToLogin()
            else -> {}
        }
    }

    BackgroundGradient {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(180.dp)
                    .scale(scale.value)
                    .alpha(alpha.value)
            ) {
                // High-fidelity weather emblem drawn with canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 1. Draw glowing Sun
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(SunAmber, SunAmber.copy(alpha = 0.4f), Color.Transparent),
                            center = Offset(size.width * 0.65f, size.height * 0.35f),
                            radius = size.width * 0.35f
                        ),
                        radius = size.width * 0.35f,
                        center = Offset(size.width * 0.65f, size.height * 0.35f)
                    )
                    drawCircle(
                        color = SunAmber,
                        radius = size.width * 0.2f,
                        center = Offset(size.width * 0.65f, size.height * 0.35f)
                    )

                    // 2. Draw glassmorphic modern Cloud
                    val cloudBrush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.9f), Color.White.copy(alpha = 0.6f))
                    )
                    
                    // Left circle
                    drawCircle(
                        brush = cloudBrush,
                        radius = size.width * 0.16f,
                        center = Offset(size.width * 0.35f, size.height * 0.65f)
                    )
                    // Center main circle
                    drawCircle(
                        brush = cloudBrush,
                        radius = size.width * 0.22f,
                        center = Offset(size.width * 0.5f, size.height * 0.58f)
                    )
                    // Right circle
                    drawCircle(
                        brush = cloudBrush,
                        radius = size.width * 0.16f,
                        center = Offset(size.width * 0.68f, size.height * 0.65f)
                    )
                    // Flat base
                    drawRoundRect(
                        brush = cloudBrush,
                        topLeft = Offset(size.width * 0.35f, size.height * 0.65f - size.width * 0.05f),
                        size = Size(size.width * 0.33f, size.width * 0.16f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Weather",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(alpha.value)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Next-gen Weather Intelligence",
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 1.sp,
                modifier = Modifier.alpha(alpha.value)
            )
        }
    }
}
