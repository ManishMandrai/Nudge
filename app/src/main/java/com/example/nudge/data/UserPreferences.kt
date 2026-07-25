package com.example.nudge.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        val NAME = stringPreferencesKey("name")
        val SLEEP_TIME = stringPreferencesKey("sleep_time")
        val HABITS = stringPreferencesKey("habits")
    }

    val name: Flow<String> = context.dataStore.data.map { it[NAME] ?: "" }
    val sleepTime: Flow<String> = context.dataStore.data.map { it[SLEEP_TIME] ?: "" }
    val habits: Flow<String> = context.dataStore.data.map { it[HABITS] ?: "" }

    suspend fun save(name: String, sleepTime: String, habits: String) {
        context.dataStore.edit {
            it[NAME] = name
            it[SLEEP_TIME] = sleepTime
            it[HABITS] = habits
        }
    }

    suspend fun isOnboarded(): Boolean {
        var result = false
        context.dataStore.data.map { it[NAME] ?: "" }.collect {
            result = it.isNotEmpty()
            return@collect
        }
        return result
    }
}