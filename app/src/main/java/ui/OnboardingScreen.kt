package com.example.nudge.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen(onDone: (name: String, sleepTime: String, habits: List<String>) -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var sleepTime by remember { mutableStateOf("22:00") }
    var habits by remember { mutableStateOf(mutableListOf("", "", "")) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NudgeColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            Text(
                "🌙",
                fontSize = 48.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Welcome to Nudge",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = NudgeColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Your personal evening companion",
                fontSize = 14.sp,
                color = NudgeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Name field
            NudgeCard {
                Text(
                    "Your name",
                    fontSize = 11.sp,
                    color = NudgeColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Name", color = NudgeColors.TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NudgeColors.Accent,
                        unfocusedBorderColor = NudgeColors.CardBorder,
                        focusedTextColor = NudgeColors.TextPrimary,
                        unfocusedTextColor = NudgeColors.TextPrimary,
                        cursorColor = NudgeColors.Accent
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sleep time picker
            NudgeCard {
                Text(
                    "Sleep time",
                    fontSize = 11.sp,
                    color = NudgeColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, NudgeColors.CardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            val parts = sleepTime.split(":")
                            val hour = parts[0].toIntOrNull() ?: 22
                            val minute = parts[1].toIntOrNull() ?: 0
                            TimePickerDialog(context, { _, h, m ->
                                sleepTime = String.format("%02d:%02d", h, m)
                            }, hour, minute, true).show()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        sleepTime,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NudgeColors.TextPrimary
                    )
                    Text("🕙", fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Habits
            NudgeCard {
                Text(
                    "Your habits",
                    fontSize = 11.sp,
                    color = NudgeColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                habits.forEachIndexed { index, habit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = habit,
                            onValueChange = {
                                val updated = habits.toMutableList()
                                updated[index] = it
                                habits = updated
                            },
                            placeholder = {
                                Text(
                                    "Habit ${index + 1}",
                                    color = NudgeColors.TextSecondary
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NudgeColors.Accent,
                                unfocusedBorderColor = NudgeColors.CardBorder,
                                focusedTextColor = NudgeColors.TextPrimary,
                                unfocusedTextColor = NudgeColors.TextPrimary,
                                cursorColor = NudgeColors.Accent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        if (habits.size > 1) {
                            IconButton(onClick = {
                                habits = habits.toMutableList().also { it.removeAt(index) }
                            }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = NudgeColors.TextSecondary
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = { habits = habits.toMutableList().also { it.add("") } }
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add",
                        tint = NudgeColors.Accent
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add habit", color = NudgeColors.Accent)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val validHabits = habits.filter { it.isNotBlank() }
                    if (name.isNotEmpty() && validHabits.isNotEmpty()) {
                        onDone(name, sleepTime, validHabits)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NudgeColors.Accent
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Let's go",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun NudgeCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NudgeColors.Card)
            .border(1.dp, NudgeColors.CardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
        content = content
    )
}