package com.example.nudge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CheckInScreen(
    habits: List<String>,
    initialDone: List<String>,
    onSave: (done: List<String>) -> Unit,
    onBack: () -> Unit
) {
    val checked = remember {
        mutableStateMapOf<String, Boolean>().apply { initialDone.forEach { put(it, true) } }
    }
    val dateFormatted = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))
    val doneCount = habits.count { checked[it] == true }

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
                dateFormatted,
                fontSize = 13.sp,
                color = NudgeColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "How did today go?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NudgeColors.TextPrimary
            )
            Text(
                "$doneCount of ${habits.size} habits done",
                fontSize = 14.sp,
                color = NudgeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(habits) { habit ->
                    val isDone = checked[habit] == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NudgeColors.Card)
                            .border(
                                1.dp,
                                if (isDone) NudgeColors.Accent else NudgeColors.CardBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { checked[habit] = !isDone }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            habit,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = NudgeColors.TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDone) NudgeColors.Accent else Color.Transparent
                                )
                                .border(
                                    1.5.dp,
                                    if (isDone) NudgeColors.Accent else NudgeColors.CardBorder,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val done = habits.filter { checked[it] == true }
                    onSave(done)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NudgeColors.Accent
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Save",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}