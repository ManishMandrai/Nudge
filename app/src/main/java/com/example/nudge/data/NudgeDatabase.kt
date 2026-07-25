package com.example.nudge.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Entity - one row in the database
@Entity(tableName = "checkins")
data class CheckIn(
    @PrimaryKey val date: String, // "2026-07-22"
    val habits: String,           // JSON string of habits
    val done: String              // JSON string of done habits
)

// DAO - database operations
@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkins ORDER BY date DESC LIMIT 21")
    fun getLast21(): Flow<List<CheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(checkIn: CheckIn)

    @Query("SELECT * FROM checkins WHERE date = :date")
    suspend fun getByDate(date: String): CheckIn?
}

// Database
@Database(entities = [CheckIn::class], version = 1)
abstract class NudgeDatabase : RoomDatabase() {
    abstract fun checkInDao(): CheckInDao

    companion object {
        @Volatile private var INSTANCE: NudgeDatabase? = null

        fun get(context: Context): NudgeDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, NudgeDatabase::class.java, "nudge_db")
                    .build().also { INSTANCE = it }
            }
        }
    }
}