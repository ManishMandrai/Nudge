package com.example.nudge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nudge.data.CheckIn
import org.json.JSONArray
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    checkIns: List<CheckIn>,
    onBack: () -> Unit
) {
    // Get all habits from most recent check-in
    val allHabits = remember(checkIns) {
        checkIns.firstOrNull()?.let { checkIn ->
            try {
                val arr = JSONArray(checkIn.habits)
                (0 until arr.length()).map { arr.getString(it) }
            } catch (e: Exception) { emptyList() }
        } ?: emptyList()
    }

    // Build last 30 days
    val last30Days = remember {
        (0 until 30).map { LocalDate.now().minusDays(it.toLong()) }
    }

    val checkInMap = remember(checkIns) {
        checkIns.associateBy { it.date }
    }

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

            Text(
                "This month",
                fontSize = 13.sp,
                color = NudgeColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Your history",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NudgeColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (checkIns.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌙", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No check-ins yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NudgeColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Start checking in tonight",
                            fontSize = 14.sp,
                            color = NudgeColors.TextSecondary
                        )
                    }
                }
            } else {
                // Table
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NudgeColors.Card)
                        .border(1.dp, NudgeColors.CardBorder, RoundedCornerShape(14.dp))
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NudgeColors.AccentLight)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            "Date",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NudgeColors.Accent,
                            modifier = Modifier.width(70.dp)
                        )
                        allHabits.forEach { habit ->
                            Text(
                                habit.take(8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NudgeColors.Accent,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }

                    // Divider
                    HorizontalDivider(color = NudgeColors.CardBorder, thickness = 0.5.dp)

                    // Data rows
                    LazyColumn {
                        items(last30Days) { date ->
                            val dateStr = date.toString()
                            val checkIn = checkInMap[dateStr]
                            val isToday = date == LocalDate.now()
                            val isFuture = date.isAfter(LocalDate.now())

                            if (!isFuture) {
                                val donHabits = checkIn?.let {
                                    try {
                                        val arr = JSONArray(it.done)
                                        (0 until arr.length()).map { i -> arr.getString(i) }
                                    } catch (e: Exception) { emptyList() }
                                } ?: emptyList()

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isToday) NudgeColors.AccentLight
                                            else Color.Transparent
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        date.format(DateTimeFormatter.ofPattern("d MMM")),
                                        fontSize = 12.sp,
                                        color = if (isToday) NudgeColors.Accent else NudgeColors.TextPrimary,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.width(70.dp)
                                    )
                                    allHabits.forEach { habit ->
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                when {
                                                    checkIn == null -> "—"
                                                    donHabits.contains(habit) -> "✅"
                                                    else -> "❌"
                                                },
                                                fontSize = 14.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    color = NudgeColors.CardBorder,
                                    thickness = 0.5.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}