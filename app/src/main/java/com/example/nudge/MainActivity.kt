package com.example.nudge

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.nudge.data.CheckIn
import com.example.nudge.data.NudgeDatabase
import com.example.nudge.data.UserPreferences
import com.example.nudge.notifications.NudgeReceiver
import com.example.nudge.notifications.scheduleNudge
import com.example.nudge.notifications.refillNudges
import com.example.nudge.ui.*
import com.example.nudge.ui.theme.NudgeTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refillNudges(this)

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        val prefs = UserPreferences(this)
        val db = NudgeDatabase.get(this)

        // Force stop and reinstall cancel alarms, so set it again on every open
        lifecycleScope.launch {
            val savedTime = prefs.sleepTime.first()
            if (savedTime.isNotEmpty()) scheduleNudge(this@MainActivity, savedTime)
        }

        setContent {
            NudgeTheme {
                var screen by remember { mutableStateOf("loading") }
                var name by remember { mutableStateOf("") }
                var sleepTime by remember { mutableStateOf("") }
                var habits by remember { mutableStateOf(listOf<String>()) }
                var checkIns by remember { mutableStateOf(listOf<CheckIn>()) }

                LaunchedEffect(Unit) {
                    val savedName = prefs.name.first()
                    val savedSleep = prefs.sleepTime.first()
                    val savedHabits = prefs.habits.first()

                    if (savedName.isNotEmpty()) {
                        name = savedName
                        sleepTime = savedSleep
                        habits = savedHabits.split(",").filter { it.isNotBlank() }
                        screen = "home"
                    } else {
                        screen = "onboarding"
                    }

                    db.checkInDao().getAll().collect {
                        checkIns = it
                    }
                }

                var currentTab by remember { mutableStateOf("home") }

                Scaffold(
                    bottomBar = {
                        if (screen != "onboarding" && screen != "settings") {
                            NudgeBottomNav(
                                currentTab = currentTab,
                                onTabSelected = {
                                    currentTab = it
                                    screen = it
                                }
                            )
                        }
                    },
                    containerColor = NudgeColors.Background
                ) { paddingValues ->
                    Box(modifier = Modifier.padding(paddingValues)) {
                        when (screen) {
                            "onboarding" -> OnboardingScreen { n, s, h ->
                                lifecycleScope.launch {
                                    prefs.save(n, s, h.joinToString(","))
                                    name = n
                                    sleepTime = s
                                    habits = h
                                    scheduleNudge(this@MainActivity, s)
                                    refillNudges(this@MainActivity)
                                    screen = "home"
                                    currentTab = "home"
                                }
                            }

                            "home" -> HomeScreen(
                                name = name,
                                sleepTime = sleepTime,
                                checkIns = checkIns,
                                onCheckIn = {
                                    screen = "checkin"
                                    currentTab = "checkin"
                                },
                                onHistory = {
                                    screen = "history"
                                    currentTab = "history"
                                },
                                onSettings = { screen = "settings" },
                                onTestNotification = {
                                    val intent = Intent(this@MainActivity, NudgeReceiver::class.java)
                                    sendBroadcast(intent)
                                }
                            )

                            "checkin" -> CheckInScreen(
                                habits = habits,
                                initialDone = checkIns
                                    .firstOrNull { it.date == LocalDate.now().toString() }
                                    ?.let { today ->
                                        val arr = JSONArray(today.done)
                                        (0 until arr.length()).map { arr.getString(it) }
                                    } ?: emptyList(),
                                onSave = { done ->
                                    lifecycleScope.launch {
                                        val today = LocalDate.now().toString()
                                        db.checkInDao().save(
                                            CheckIn(
                                                date = today,
                                                habits = JSONArray(habits).toString(),
                                                done = JSONArray(done).toString()
                                            )
                                        )
                                        screen = "home"
                                        currentTab = "home"
                                    }
                                },
                                onBack = {
                                    screen = "home"
                                    currentTab = "home"
                                }
                            )

                            "history" -> HistoryScreen(
                                checkIns = checkIns,
                                onBack = {
                                    screen = "home"
                                    currentTab = "home"
                                }
                            )

                            "settings" -> SettingsScreen(
                                name = name,
                                sleepTime = sleepTime,
                                habits = habits,
                                onSave = { n, s, h ->
                                    lifecycleScope.launch {
                                        prefs.save(n, s, h.joinToString(","))
                                        name = n
                                        sleepTime = s
                                        habits = h
                                        scheduleNudge(this@MainActivity, s)
                                        refillNudges(this@MainActivity)
                                        screen = "home"
                                        currentTab = "home"
                                    }
                                },
                                onBack = {
                                    screen = "home"
                                    currentTab = "home"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}