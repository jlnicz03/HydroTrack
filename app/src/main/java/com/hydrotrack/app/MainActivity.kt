package com.hydrotrack.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hydrotrack.app.domain.model.UserSettings
import com.hydrotrack.app.ui.navigation.HydroTrackApp
import com.hydrotrack.app.ui.theme.HydroTrackTheme
import com.hydrotrack.app.util.NotificationHelper

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission state is also checked live in SettingsScreen and NotificationHelper */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(this)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val repository = (application as HydroTrackApplication).container.repository

        setContent {
            val settings by repository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = UserSettings()
            )
            HydroTrackTheme(themeMode = settings.themeMode) {
                HydroTrackApp(repository = repository)
            }
        }
    }
}
