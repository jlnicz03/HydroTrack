package com.hydrotrack.app

import android.app.Application
import android.content.Context
import com.hydrotrack.app.data.local.HydroTrackDatabase
import com.hydrotrack.app.data.local.SettingsDataStore
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.util.NotificationHelper
import com.hydrotrack.app.worker.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database: HydroTrackDatabase = HydroTrackDatabase.getInstance(context)
    private val settingsDataStore: SettingsDataStore = SettingsDataStore(context)

    val repository: HydroTrackRepository = HydroTrackRepository(
        batchDao = database.batchDao(),
        taskDao = database.taskDao(),
        nutrientLogDao = database.nutrientLogDao(),
        nutrientFormulaDao = database.nutrientFormulaDao(),
        settingsDataStore = settingsDataStore
    )
}

class HydroTrackApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createNotificationChannel(this)

        appScope.launch {
            container.repository.seedInitialSampleDataIfNeeded()
            container.repository.ensureDefaultNutrientFormulas()
            val settings = container.repository.getSettings()
            if (settings.remindersEnabled) {
                ReminderScheduler.scheduleDailyReminder(
                    context = applicationContext,
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute
                )
            }
        }
    }
}
