package com.jaostr.hydromate

import android.app.Application
import com.jaostr.hydromate.data.local.preferences.UserPreferencesDataStore
import com.jaostr.hydromate.worker.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HydroMateApp : Application() {

    @Inject
    lateinit var userPreferencesDataStore: UserPreferencesDataStore

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        observeReminderPreferences()
    }

    private fun observeReminderPreferences() {
        appScope.launch {
            userPreferencesDataStore.preferences
                .map { it.remindersEnabled to it.reminderIntervalMinutes }
                .distinctUntilChanged()
                .collect { (enabled, intervalMinutes) ->
                    if (enabled) {
                        ReminderScheduler.schedule(this@HydroMateApp, intervalMinutes)
                    } else {
                        ReminderScheduler.cancel(this@HydroMateApp)
                    }
                }
        }
    }
}
