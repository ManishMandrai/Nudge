package com.example.nudge.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.nudge.MainActivity
import com.example.nudge.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar


class NudgeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Schedule tomorrow first, so a failure below never breaks the chain
                context.getSharedPreferences("nudge_alarm", Context.MODE_PRIVATE)
                    .edit().putLong("fired_at", System.currentTimeMillis()).apply()
                scheduleNudge(context, UserPreferences(context).sleepTime.first())
                showNotification(context, buildNudgeMessage(context))
                refillNudges(context)
            } catch (e: Exception) {
                Log.e("NudgeReceiver", "Nudge failed", e)
            } finally {
                pending.finish()
            }
        }
    }

    private fun showNotification(context: Context, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("nudge_channel", "Nudge", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, "nudge_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Nudge 🌙")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }
}

fun scheduleNudge(context: Context, sleepTime: String) {
    val parts = sleepTime.split(":")
    if (parts.size != 2) return

    val hour = parts[0].toInt()
    val minute = parts[1].toInt()

    // Calculate notification time (30 mins before sleep)
    var notifMinute = minute - 30
    var notifHour = hour
    if (notifMinute < 0) {
        notifMinute += 60
        notifHour -= 1
    }
    if (notifHour < 0) notifHour += 24

    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, notifHour)
        set(Calendar.MINUTE, notifMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
    }

    // If today's alarm is late and has not fired yet, keep it instead of jumping to tomorrow
    val store = context.getSharedPreferences("nudge_alarm", Context.MODE_PRIVATE)
    val now = System.currentTimeMillis()
    val pendingAt = store.getLong("next_at", 0L)
    val overdue = pendingAt in (now - 2 * 60 * 60 * 1000L)..now &&
            store.getLong("fired_at", 0L) < pendingAt
    val triggerAt = if (overdue) pendingAt else calendar.timeInMillis
    store.edit().putLong("next_at", triggerAt).apply()

    val intent = Intent(context, NudgeReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context, 0, intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        } else {
            // Fallback to inexact alarm
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }
    } else {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent
        )
    }
}