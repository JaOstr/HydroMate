package com.jaostr.hydromate.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jaostr.hydromate.MainActivity
import com.jaostr.hydromate.R
import com.jaostr.hydromate.data.local.db.WaterIntakeDao
import com.jaostr.hydromate.data.local.preferences.UserPreferencesDataStore
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "hydromate_reminders"
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "hydro_reminder"

        private val messages = listOf(
            "Time for a water break!",
            "Stay hydrated! Have a glass of water.",
            "Your body needs water. Take a sip!",
            "Hydration check! When did you last drink water?",
            "A glass of water keeps the doctor away!",
            "Don't forget to hydrate!",
            "Water time! Your body will thank you.",
            "Quick reminder: drink some water!",
            "Feeling thirsty? Grab some water now!",
            "Keep that water intake up!",
            "Your cells are thirsty! Time for water.",
            "Hydration is key to staying focused!"
        )
    }

    override suspend fun doWork(): Result {
        val context = applicationContext

        // Check preferences
        val dataStore = UserPreferencesDataStore(context)
        val prefs = dataStore.preferences.first()

        if (!prefs.remindersEnabled) return Result.success()

        // Check quiet hours
        val now = LocalTime.now()
        val quietStart = prefs.quietHoursStart
        val quietEnd = prefs.quietHoursEnd
        if (isInQuietHours(now, quietStart, quietEnd)) {
            return Result.success()
        }

        // Check if goal is already met today
        val db = androidx.room.Room.databaseBuilder(
            context,
            com.jaostr.hydromate.data.local.db.HydroMateDatabase::class.java,
            "hydromate_database"
        ).build()
        val dao = db.waterIntakeDao()
        val todayTotal = dao.getTotalForDate(LocalDate.now().toString()).first()

        if (todayTotal >= prefs.dailyGoalMl) {
            db.close()
            return Result.success()
        }

        // Check if user logged water recently (within 20 minutes)
        val intakes = dao.getIntakesForDate(LocalDate.now().toString()).first()
        db.close()

        if (intakes.isNotEmpty()) {
            val lastIntakeTime = intakes.first().toDomain().timestamp
            val minutesSinceLastIntake = java.time.Duration.between(
                lastIntakeTime, java.time.LocalDateTime.now()
            ).toMinutes()
            if (minutesSinceLastIntake < 20) {
                return Result.success()
            }
        }

        // Create notification channel
        createNotificationChannel(context)

        // Build notification
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = messages.random()
        val remaining = prefs.dailyGoalMl - todayTotal

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass) // Water icon placeholder
            .setContentTitle("HydroMate")
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$message\n${remaining}ml remaining to reach your daily goal.")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Notification permission not granted
        }

        return Result.success()
    }

    private fun isInQuietHours(now: LocalTime, start: LocalTime, end: LocalTime): Boolean {
        return if (start.isBefore(end)) {
            // Same day: e.g., 09:00 - 17:00
            now.isAfter(start) && now.isBefore(end)
        } else {
            // Crosses midnight: e.g., 22:00 - 08:00
            now.isAfter(start) || now.isBefore(end)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Water Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to drink water throughout the day"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
