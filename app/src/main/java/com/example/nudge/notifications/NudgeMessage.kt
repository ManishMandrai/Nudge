package com.example.nudge.notifications

import android.content.Context
import android.util.Log
import com.example.nudge.BuildConfig
import com.example.nudge.data.NudgeDatabase
import com.example.nudge.data.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

private const val TAG = "NudgeMessage"
private const val HISTORY_SIZE = 15

private val BACKUP_LINES = listOf(
    "One small win before bed. Which one is it?",
    "You showed up yesterday in your head. Show up tonight.",
    "Still awake? Good. Finish one thing.",
    "Tomorrow you will thank you for tonight.",
    "No pressure. Just check in honestly.",
    "Your pillow can wait two minutes.",
    "Small steps count. Even the sleepy ones.",
    "Did you do it, or just think about it?",
    "I made it because you kept going. Keep going.",
    "A quick check-in beats a perfect plan.",
    "Close the day on your terms.",
    "Skipping again? I saw that.",
    "Be proud of one thing before you sleep.",
    "Rough day? Do the smallest version.",
    "Consistency looks boring until it works.",
    "Two minutes now, lighter morning tomorrow.",
    "You already know which habit you're avoiding.",
    "Tonight is a good night to not quit.",
    "Mark it done. Then rest properly.",
    "Progress is quiet. Keep stacking it.",
    "Your streak misses you. Say hello.",
    "One tick. That's all I'm asking.",
    "Future you is watching. Kindly, mostly.",
    "End the day better than it started.",
    "Half done still beats not started."
)

suspend fun buildNudgeMessage(context: Context): String = withContext(Dispatchers.IO) {
    val store = context.getSharedPreferences("nudge_history", Context.MODE_PRIVATE)
    val recent = JSONArray(store.getString("recent", "[]"))
    val used = (0 until recent.length()).map { recent.getString(it) }

    val ai = try {
        fetchAiLine(context, used)
    } catch (e: Exception) {
        Log.e(TAG, "AI request failed", e)
        null
    }

    val message = ai?.takeIf { it.isNotBlank() && it !in used }
        ?: BACKUP_LINES.filter { it !in used }.random()
    Log.d(TAG, if (message == ai) "source=ai" else "source=backup")

    val updated = JSONArray((used + message).takeLast(HISTORY_SIZE))
    store.edit().putString("recent", updated.toString()).apply()
    message
}

private suspend fun fetchAiLine(context: Context, used: List<String>): String? {
    val prefs = UserPreferences(context)
    val habits = prefs.habits.first().split(",").filter { it.isNotBlank() }
    val today = NudgeDatabase.get(context).checkInDao().getByDate(LocalDate.now().toString())
    val done = today?.let { JSONArray(it.done) } ?: JSONArray()

    val body = JSONObject()
        .put("name", prefs.name.first())
        .put("habits", JSONArray(habits))
        .put("done", done)
        .put("recent", JSONArray(used))

    val connection = URL(BuildConfig.NUDGE_URL).openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 3000
        connection.readTimeout = 5000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("x-app-token", BuildConfig.NUDGE_TOKEN)
        connection.outputStream.use { it.write(body.toString().toByteArray()) }

        if (connection.responseCode != 200) {
            val error = connection.errorStream?.bufferedReader()?.readText()
            Log.e(TAG, "HTTP ${connection.responseCode}: $error")
            return null
        }
        val text = connection.inputStream.bufferedReader().readText()
        return JSONObject(text).getString("message").trim()
    } finally {
        connection.disconnect()
    }
}
