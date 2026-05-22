package com.snapwork.weatherapp.presentation.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapwork.weatherapp.domain.DailyForecast
import com.snapwork.weatherapp.domain.HourlyForecast
import com.snapwork.weatherapp.domain.WeatherCondition
import com.snapwork.weatherapp.domain.WeatherInfo
import com.snapwork.weatherapp.presentation.components.BackgroundGradient
import com.snapwork.weatherapp.presentation.components.CardGlassDark
import com.snapwork.weatherapp.presentation.components.ElectricCyan
import com.snapwork.weatherapp.presentation.components.GlassmorphicCard
import com.snapwork.weatherapp.presentation.components.GlowingBlue
import com.snapwork.weatherapp.presentation.components.RainBlue
import com.snapwork.weatherapp.presentation.components.SunAmber
import com.snapwork.weatherapp.presentation.components.TextPrimary
import com.snapwork.weatherapp.presentation.components.TextSecondary

/**
 * HomeScreen rendering a beautiful weather intelligence center dashboard with bottom navigation,
 * split into live Current Weather details and Search History.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.loadWeatherForLocation()
        }
    }

    LaunchedEffect(Unit) {
        val fineLocationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseLocationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineLocationGranted || coarseLocationGranted) {
            viewModel.loadWeatherForLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    BackgroundGradient {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = CardGlassDark,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(68.dp)
                ) {
                    NavigationBarItem(
                        selected = uiState.currentTab == HomeTab.CURRENT,
                        onClick = { viewModel.selectTab(HomeTab.CURRENT) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Current Weather",
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = { Text("Current", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCyan,
                            selectedTextColor = ElectricCyan,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = Color.White.copy(alpha = 0.08f)
                        )
                    )
                    NavigationBarItem(
                        selected = uiState.currentTab == HomeTab.HISTORY,
                        onClick = { viewModel.selectTab(HomeTab.HISTORY) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Weather History",
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = { Text("History", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCyan,
                            selectedTextColor = ElectricCyan,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = Color.White.copy(alpha = 0.08f)
                        )
                    )
                }
            },
            containerColor = Color.Transparent, // show background gradient underneath
            modifier = modifier
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                
                // Header with user state and logout button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Weather Reports",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.userEmail,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    IconButton(
                        onClick = { viewModel.logout(onLogout) },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Content Switcher
                Box(modifier = Modifier.fillMaxSize()) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            modifier = Modifier
                                .size(48.dp)
                                .align(Alignment.Center)
                        )
                    } else {
                        when (uiState.currentTab) {
                            HomeTab.CURRENT -> {
                                CurrentWeatherContent(
                                    uiState = uiState,
                                    viewModel = viewModel
                                )
                            }
                            HomeTab.HISTORY -> {
                                WeatherHistoryContent(
                                    uiState = uiState,
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen Content displaying the current live weather stats, searchable city query bar,
 * metrics summary, and hourly/weekly forecasts.
 */
@Composable
fun CurrentWeatherContent(
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.onSearchQueryChanged(it) },
            placeholder = { Text(text = "Search city weather...", color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Icon",
                    tint = ElectricCyan
                )
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    viewModel.searchCityWeather()
                }
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                cursorColor = ElectricCyan,
                focusedContainerColor = Color.White.copy(alpha = 0.04f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Animated Error Display
        AnimatedVisibility(
            visible = uiState.error != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
            }
        }

        uiState.weatherInfo?.let { weather ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Primary Weather Metrics Card
                item {
                    MainWeatherCard(weather = weather)
                }

                // Core Weather Metrics (Wind, Humidity, UV Index)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Wind",
                            value = "${weather.windSpeed} km/h",
                            color = RainBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Humidity",
                            value = "${weather.humidity}%",
                            color = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "UV Index",
                            value = "${weather.uvIndex}",
                            color = SunAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Hourly Forecast
                item {
                    Text(
                        text = "Hourly Forecast",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(weather.hourlyForecast) { hour ->
                            HourlyForecastItem(hour = hour)
                        }
                    }
                }

                // Weekly Forecast Title
                item {
                    Text(
                        text = "Weekly Forecast",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                // Weekly Days Items
                items(weather.dailyForecast) { day ->
                    DailyForecastItem(day = day)
                }
            }
        } ?: run {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Weather Data Available",
                    color = TextSecondary
                )
            }
        }
    }
}

/**
 * Screen Content displaying a glassmorphic list of search history entries
 * with tap-to-load and deletion actions.
 */
@Composable
fun WeatherHistoryContent(
    uiState: HomeUiState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = "Search History",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (uiState.searchHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No search history yet.\nSearched cities will appear here.",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.searchHistory) { historyItem ->
                    HistoryCard(
                        weather = historyItem,
                        onTap = {
                            viewModel.fetchWeather(historyItem.cityName)
                            viewModel.selectTab(HomeTab.CURRENT)
                        },
                        onDelete = {
                            viewModel.deleteHistoryItem(historyItem)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Glassmorphic Card for rendering weather history logs with country, temp, condition drawing and delete icon.
 */
@Composable
fun HistoryCard(
    weather: WeatherInfo,
    onTap: () -> Unit,
    onDelete: () -> Unit
) {
    androidx.compose.material3.Card(
        onClick = onTap,
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = CardGlassDark
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                WeatherMiniIcon(
                    condition = weather.condition,
                    modifier = Modifier.size(40.dp)
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = weather.cityName,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = weather.country,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${weather.currentTemp}Â°",
                    color = ElectricCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete history item",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

/**
 * High-fidelity details card displaying city, country, temperature, sun/moon state, high/low, and sunrise/sunset times.
 */
@Composable
fun MainWeatherCard(weather: WeatherInfo) {
    GlassmorphicCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weather.cityName,
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = weather.country,
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = weather.condition.description,
                color = TextSecondary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Render custom dynamic weather icon
                WeatherMiniIcon(condition = weather.condition, modifier = Modifier.size(72.dp))
                
                Spacer(modifier = Modifier.width(20.dp))
                
                Text(
                    text = "${weather.currentTemp}Â°",
                    color = TextPrimary,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sunrise, Sunset and Min/Max High/Low Temperatures
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Sunrise", color = TextSecondary, fontSize = 11.sp)
                    Text(text = weather.sunriseTime, color = ElectricCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "H: ${weather.highTemp}Â°  L: ${weather.lowTemp}Â°", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Sunset", color = TextSecondary, fontSize = 11.sp)
                    Text(text = weather.sunsetTime, color = SunAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardGlassDark)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            color = color,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HourlyForecastItem(hour: HourlyForecast) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardGlassDark)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = hour.time,
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        WeatherMiniIcon(condition = hour.condition, modifier = Modifier.size(32.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${hour.temperature}Â°",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DailyForecastItem(day: DailyForecast) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardGlassDark)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = day.dayOfWeek,
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(60.dp)
        )
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherMiniIcon(condition = day.condition, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = day.condition.description,
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Text(
            text = "${day.temperature}Â°",
            color = ElectricCyan,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Premium custom Canvas drawings for representing weather conditions.
 * Special condition: Evaluates hours of the day. If time is between 6 PM and 6 AM,
 * renders a custom silver crescent moon instead of the standard yellow sun.
 */
@Composable
fun WeatherMiniIcon(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    hour: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
) {
    Canvas(modifier = modifier) {
        when (condition) {
            WeatherCondition.SUNNY -> {
                val isNight = hour >= 18 || hour < 6
                if (isNight) {
                    val radius = size.width * 0.35f
                    val centerOffset = Offset(size.width * 0.5f, size.height * 0.5f)
                    
                    // Draw glowing silver moon base
                    drawCircle(
                        color = Color(0xFFE2E8F0),
                        radius = radius,
                        center = centerOffset
                    )
                    
                    // Bite out the crescent using offset background color (DeepNavy)
                    drawCircle(
                        color = Color(0xFF0A0F1D),
                        radius = radius,
                        center = centerOffset - Offset(radius * 0.4f, radius * 0.2f)
                    )
                } else {
                    drawCircle(
                        color = SunAmber,
                        radius = size.width * 0.4f
                    )
                }
            }
            WeatherCondition.RAINY -> {
                // cloud base
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.45f, size.height * 0.45f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = size.width * 0.2f,
                    center = Offset(size.width * 0.7f, size.height * 0.5f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = size.width * 0.2f,
                    center = Offset(size.width * 0.25f, size.height * 0.5f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    topLeft = Offset(size.width * 0.25f, size.height * 0.5f - size.width * 0.05f),
                    size = Size(size.width * 0.45f, size.width * 0.2f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                // rain drops
                drawLine(
                    color = RainBlue,
                    start = Offset(size.width * 0.35f, size.height * 0.7f),
                    end = Offset(size.width * 0.3f, size.height * 0.9f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = RainBlue,
                    start = Offset(size.width * 0.5f, size.height * 0.7f),
                    end = Offset(size.width * 0.45f, size.height * 0.9f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = RainBlue,
                    start = Offset(size.width * 0.65f, size.height * 0.7f),
                    end = Offset(size.width * 0.6f, size.height * 0.9f),
                    strokeWidth = 3f
                )
            }
            WeatherCondition.CLOUDY -> {
                drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.45f, size.height * 0.45f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = size.width * 0.2f,
                    center = Offset(size.width * 0.7f, size.height * 0.5f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = size.width * 0.2f,
                    center = Offset(size.width * 0.25f, size.height * 0.5f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.7f),
                    topLeft = Offset(size.width * 0.25f, size.height * 0.5f - size.width * 0.05f),
                    size = Size(size.width * 0.45f, size.width * 0.2f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
            WeatherCondition.SNOWY -> {
                // cloud
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.45f, size.height * 0.45f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = size.width * 0.2f,
                    center = Offset(size.width * 0.7f, size.height * 0.5f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.8f),
                    radius = size.width * 0.2f,
                    center = Offset(size.width * 0.25f, size.height * 0.5f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    topLeft = Offset(size.width * 0.25f, size.height * 0.5f - size.width * 0.05f),
                    size = Size(size.width * 0.45f, size.width * 0.2f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                // snow drops
                drawCircle(
                    color = Color.White,
                    radius = 3f,
                    center = Offset(size.width * 0.35f, size.height * 0.8f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3f,
                    center = Offset(size.width * 0.5f, size.height * 0.8f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3f,
                    center = Offset(size.width * 0.65f, size.height * 0.8f)
                )
            }
        }
    }
}
