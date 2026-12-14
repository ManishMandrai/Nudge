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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    name: String,
    sleepTime: String,
    habits: List<String>,
    onSave: (String, String, List<String>) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var newName by remember { mutableStateOf(name) }
    var newSleep by remember { mutableStateOf(sleepTime) }
    var newHabits by remember { mutableStateOf(habits.ifEmpty { listOf("") }) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NudgeColors.Accent,
        unfocusedBorderColor = NudgeColors.CardBorder,
        focusedTextColor = NudgeColors.TextPrimary,
        unfocusedTextColor = NudgeColors.TextPrimary,
        cursorColor = NudgeColors.Accent
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NudgeColors.Background)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(52.dp))
        Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = NudgeColors.TextPrimary)
        Spacer(modifier = Modifier.height(24.dp))

        NudgeCard {
            Text("Your name", fontSize = 11.sp, color = NudgeColors.TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = newName, onValueChange = { newName = it },
                modifier = Modifier.fillMaxWidth(), colors = fieldColors,
                shape = RoundedCornerShape(10.dp), singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        NudgeCard {
            Text("Sleep time", fontSize = 11.sp, color = NudgeColors.TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, NudgeColors.CardBorder, RoundedCornerShape(10.dp))
                    .clickable {
                        val p = newSleep.split(":")
                        TimePickerDialog(context, { _, h, m ->
                            newSleep = String.format("%02d:%02d", h, m)
                        }, p.getOrNull(0)?.toIntOrNull() ?: 22, p.getOrNull(1)?.toIntOrNull() ?: 0, true).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(newSleep, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NudgeColors.TextPrimary)
                Text("🕙", fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        NudgeCard {
            Text("Your habits", fontSize = 11.sp, color = NudgeColors.TextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            newHabits.forEachIndexed { index, habit ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = habit,
                        onValueChange = { v ->
                            newHabits = newHabits.toMutableList().also { it[index] = v }
                        },
                        modifier = Modifier.weight(1f), colors = fieldColors,
                        shape = RoundedCornerShape(10.dp), singleLine = true
                    )
                    if (newHabits.size > 1) {
                        IconButton(onClick = {
                            newHabits = newHabits.toMutableList().also { it.removeAt(index) }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = NudgeColors.TextSecondary)
                        }
                    }
                }
            }
            TextButton(onClick = { newHabits = newHabits + "" }) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = NudgeColors.Accent)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add habit", color = NudgeColors.Accent)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val clean = newHabits.map { it.replace(",", " ").trim() }.filter { it.isNotBlank() }
                if (newName.isNotBlank() && clean.isNotEmpty()) onSave(newName.trim(), newSleep, clean)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NudgeColors.Accent),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Save", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Cancel", color = NudgeColors.Accent)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}