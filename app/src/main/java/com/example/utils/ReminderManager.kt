package com.example.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.R
import java.util.concurrent.TimeUnit

object ReminderManager {

    private const val CHANNEL_ID = "mediconnect_reminders"
    private const val CHANNEL_NAME = "MediConnect Reminders"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for scheduled doctor appointments"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showNotification(context: Context, title: String, content: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify((System.currentTimeMillis() % 100000).toInt(), notification)
    }

    /**
     * Schedules a highly-accurate reminder using WorkManager, target-triggered 1 hour before the appointment.
     * Uses a fallback duration for demonstration if the appointment is sooner.
     */
    fun scheduleAppointmentReminder(
        context: Context,
        appointmentId: String,
        doctorName: String,
        slot: String,
        appointmentTimeMs: Long
    ) {
        val currentTimeMs = System.currentTimeMillis()
        val oneHourInMs = TimeUnit.HOURS.toMillis(1)
        val delayMs = (appointmentTimeMs - oneHourInMs) - currentTimeMs

        // Fallback for real-time live demonstrations in emulator: if appointment is booked within an hour, schedule 10 seconds later
        val finalDelayMs = if (delayMs > 0) delayMs else 10000L

        val workRequest = OneTimeWorkRequestBuilder<AppointmentReminderWorker>()
            .setInputData(
                workDataOf(
                    "doctorName" to doctorName,
                    "slot" to slot,
                    "appointmentId" to appointmentId
                )
            )
            .setInitialDelay(finalDelayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}

class AppointmentReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val doctorName = inputData.getString("doctorName") ?: "your doctor"
        val slot = inputData.getString("slot") ?: "scheduled time"

        ReminderManager.createNotificationChannel(applicationContext)
        ReminderManager.showNotification(
            applicationContext,
            "Upcoming Medical Appointment",
            "Friendly reminder: You have an appointment with $doctorName in 1 hour at $slot."
        )

        return Result.success()
    }
}
