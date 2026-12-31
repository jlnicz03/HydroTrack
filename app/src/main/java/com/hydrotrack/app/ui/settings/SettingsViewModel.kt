package com.hydrotrack.app.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.domain.model.ThemeMode
import com.hydrotrack.app.domain.model.UserSettings
import com.hydrotrack.app.util.CsvExporter
import com.hydrotrack.app.worker.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val repository: HydroTrackRepository
) : ViewModel() {

    val settingsState: StateFlow<UserSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.setRemindersEnabled(enabled)
            val current = repository.getSettings()
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(
                    context = context.applicationContext,
                    hour = current.reminderHour,
                    minute = current.reminderMinute
                )
            } else {
                ReminderScheduler.cancelDailyReminder(context.applicationContext)
            }
        }
    }

    fun setReminderTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderTime(hour, minute)
            val current = repository.getSettings()
            if (current.remindersEnabled) {
                ReminderScheduler.scheduleDailyReminder(
                    context = context.applicationContext,
                    hour = hour,
                    minute = minute
                )
            }
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(themeMode)
        }
    }

    fun exportCsv(context: Context, onReady: (Uri) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    val snapshot = repository.getExportSnapshot()
                    CsvExporter.exportToShareableUri(context, snapshot)
                }
                onReady(uri)
            } catch (e: Exception) {
                onError(e.message ?: "Failed to export CSV backup.")
            }
        }
    }

    companion object {
        fun factory(repository: HydroTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository) as T
                }
            }
    }
}
