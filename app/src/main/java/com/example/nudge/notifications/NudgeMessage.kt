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
private const val SAVED_TARGET = 7
private val lock = Any()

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

private fun store(context: Context) =
    context.getSharedPreferences("nudge_history", Context.MODE_PRIVATE)

private fun readList(context: Context, key: String): List<String> {
    val array = JSONArray(store(context).getString(key, "[]"))
    return (0 until array.length()).map { array.getString(it) }
}

private fun writeList(context: Context, key: String, list: List<String>) {
    store(context).edit().putString(key, JSONArray(list).toString()).apply()
}

private suspend fun tryAiLine(context: Context, used: List<String>, includeToday: Boolean): String? =
    try {
        fetchAiLine(context, used, includeToday)?.takeIf { it.isNotBlank() && it !in used }
    } catch (e: Exception) {
        Log.e(TAG, "AI request failed", e)
        null
    }

// Saved lines are dropped when the name or habits change
private suspend fun clearIfProfileChanged(context: Context) {
    val prefs = UserPreferences(context)
    val profile = prefs.name.first() + "|" + prefs.habits.first()
    synchronized(lock) {
        if (store(context).getString("profile", "") != profile) {
            store(context).edit().putString("profile", profile).remove("saved").apply()
        }
    }
}

// Fresh AI line, then a saved AI line, then a written backup
suspend fun buildNudgeMessage(context: Context): String = withContext(Dispatchers.IO) {
    clearIfProfileChanged(context)
    val fresh = tryAiLine(context, readList(context, "recent"), includeToday = true)

    synchronized(lock) {
        val used = readList(context, "recent")
        val saved = readList(context, "saved").filter { it !in used }.toMutableList()
        val source: String
        val message: String
        if (fresh != null) {
            source = "ai"
            message = fresh
        } else if (saved.isNotEmpty()) {
            source = "saved-ai"
            message = saved.removeAt(0)
        } else {
            source = "backup"
            message = BACKUP_LINES.filter { it !in used }.random()
        }
        Log.d(TAG, "source=$source savedLeft=${saved.size}")
        writeList(context, "saved", saved)
        writeList(context, "recent", (used + message).takeLast(HISTORY_SIZE))
        message
    }
}

// Returns false if it could not fill the queue, so the caller can retry
suspend fun fillSavedLines(context: Context): Boolean = withContext(Dispatchers.IO) {
    if (UserPreferences(context).name.first().isBlank()) return@withContext true
    clearIfProfileChanged(context)

    var attempts = 0
    while (readList(context, "saved").size < SAVED_TARGET && attempts < SAVED_TARGET) {
        attempts++
        val used = readList(context, "recent") + readList(context, "saved")
        val line = tryAiLine(context, used.takeLast(HISTORY_SIZE), includeToday = false)
            ?: return@withContext false
        synchronized(lock) {
            val saved = readList(context, "saved")
            if (line !in saved) writeList(context, "saved", saved + line)
        }
    }
    Log.d(TAG, "savedLines=${readList(context, "saved").size}")
    true
}

private suspend fun fetchAiLine(context: Context, used: List<String>, includeToday: Boolean): String? {
    val prefs = UserPreferences(context)
    val habits = prefs.habits.first().split(",").filter { it.isNotBlank() }
    val today = if (includeToday) {
        NudgeDatabase.get(context).checkInDao().getByDate(LocalDate.now().toString())
    } else null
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
