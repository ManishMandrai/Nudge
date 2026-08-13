package com.example.nudge.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.nudge.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val prefs = UserPreferences(context)
                val sleepTime = prefs.sleepTime.first()
                if (sleepTime.isNotEmpty()) {
                    scheduleNudge(context, sleepTime)
                }
            }
        }
    }
}