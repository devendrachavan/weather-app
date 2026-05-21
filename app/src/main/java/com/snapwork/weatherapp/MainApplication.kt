package com.snapwork.weatherapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Main application class annotated with HiltAndroidApp to trigger Hilt's code generation.
 */
@HiltAndroidApp
class MainApplication : Application()
