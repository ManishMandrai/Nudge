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
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val sleepTime = UserPreferences(context).sleepTime.first()
                if (sleepTime.isNotEmpty()) scheduleNudge(context, sleepTime)
                refillNudges(context)
            } finally {
                pending.finish()
            }
        }
    }
}
