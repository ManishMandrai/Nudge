package com.example.nudge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nudge.data.CheckIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    name: String,
    sleepTime: String,
    checkIns: List<CheckIn>,
    onCheckIn: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onTestNotification: () -> Unit
) {
    val today = LocalDate.now().toString()
    val todayCheckIn = checkIns.firstOrNull { it.date == today }
    val checkedInToday = todayCheckIn != null

    val streak = calculateStreak(checkIns)
    val best = calculateBestStreak(checkIns)

    val dateFormatted = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))

    val nudgeTime = calculateNudgeTime(sleepTime)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NudgeColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(bottom = 80.dp)
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        dateFormatted,
                        fontSize = 13.sp,
                        color = NudgeColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Hey $name 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = NudgeColors.TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(NudgeColors.AccentLight),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = NudgeColors.Accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Streak card
            NudgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Current streak",
                            fontSize = 11.sp,
                            color = NudgeColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "$streak days 🔥",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = NudgeColors.TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Best",
                            fontSize = 11.sp,
                            color = NudgeColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "$best days",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = NudgeColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Today status card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (checkedInToday) Color(0xFFE8F5E9) else NudgeColors.AccentLight)
                    .border(
                        1.dp,
                        if (checkedInToday) Color(0xFF9B8ED4) else NudgeColors.CardBorderActive,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    "Today",
                    fontSize = 11.sp,
                    color = NudgeColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    if (checkedInToday) "Checked in ✅" else "Not checked in yet",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = NudgeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    if (checkedInToday) "Great job today!" else "Nudge fires at $nudgeTime 🌙",
                    fontSize = 12.sp,
                    color = NudgeColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Check in button
            if (!checkedInToday) {
                Button(
                    onClick = onCheckIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NudgeColors.Accent
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Check in now",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onCheckIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        width = 1.dp
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NudgeColors.Accent
                    )
                ) {
                    Text(
                        "Update check in",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            androidx.compose.material3.TextButton(
                onClick = onTestNotification,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test notification", color = NudgeColors.Accent)
            }
        }
    }
}

fun calculateStreak(checkIns: List<CheckIn>): Int {
    val dates = checkIns.map { LocalDate.parse(it.date) }.toSet()
    // Before today's check-in, the streak still counts up to yesterday
    var date = LocalDate.now()
    if (date !in dates) date = date.minusDays(1)
    var streak = 0
    while (date in dates) {
        streak++
        date = date.minusDays(1)
    }
    return streak
}

fun calculateBestStreak(checkIns: List<CheckIn>): Int {
    var best = 0
    var run = 0
    var previous: LocalDate? = null
    for (date in checkIns.map { LocalDate.parse(it.date) }.sorted()) {
        run = if (previous?.plusDays(1) == date) run + 1 else 1
        best = maxOf(best, run)
        previous = date
    }
    return best
}

fun calculateNudgeTime(sleepTime: String): String {
    return try {
        val parts = sleepTime.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        var notifMinute = minute - 30
        var notifHour = hour
        if (notifMinute < 0) {
            notifMinute += 60
            notifHour -= 1
        }
        String.format("%02d:%02d", notifHour, notifMinute)
    } catch (e: Exception) {
        sleepTime
    }
}