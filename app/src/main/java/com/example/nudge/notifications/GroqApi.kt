package com.example.nudge.notifications

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

suspend fun getAIMessage(name: String, habits: List<String>): String {
    return withContext(Dispatchers.IO) {
        try {
            val url = URL("https://api.groq.com/openai/v1/chat/completions")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer your_actual_api_key_here")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val body = JSONObject().apply {
                put("model", "openai/gpt-oss-20b")
                put("max_tokens", 300)
                put("reasoning_effort", "low")
//                put("model", "llama-3.1-8b-instant")
//                put("max_tokens", 60)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", """You are $name's inner voice — their future self who already achieved their goals. 
                            You send one short evening nudge. Rotate between these styles randomly:
                            - Motivational kick ("You're closer than you think, don't stop now.")
                            - Caring check-in ("Hey, how are you holding up today?")
                            - Playful tease ("Still going? Good. Don't make me come find you.")
                            - Honest truth ("Small steps today = big wins tomorrow.")
                            - Hype ("You're literally building the best version of yourself.")
                            - Gentle reminder ("Your future self is watching. Make them proud.")
                            Rules: Max 12 words. No emojis. No hashtags. No habits list. Sound human, not robotic. First person feel.""")
                                                })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", "Send tonight's nudge to $name.")
                    })
                })
            }

            connection.outputStream.write(body.toString().toByteArray())

            val responseCode = connection.responseCode
            android.util.Log.d("GroqApi", "Response code: $responseCode")

            if (responseCode == 200) {
                val response = connection.inputStream.bufferedReader().readText()
                android.util.Log.d("GroqApi", "Response: $response")
                val json = JSONObject(response)
                json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
            } else {
                val error = connection.errorStream?.bufferedReader()?.readText()
                android.util.Log.e("GroqApi", "Error response: $error")
                "Hey $name, time to check in on your habits before sleep!"
            }
        } catch (e: Exception) {
            android.util.Log.e("GroqApi", "Exception: ${e.message}", e)
            "Hey $name, time to check in on your habits before sleep!"
        }
    }
}