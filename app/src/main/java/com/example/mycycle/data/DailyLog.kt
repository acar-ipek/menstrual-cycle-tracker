package com.example.mycycle.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate

/**
 * Represents daily health tracking data for a specific date.
 *
 * @property date The primary key, representing the day the log was recorded.
 * @property flow The intensity of the menstrual flow (e.g., "Light", "Medium", "Heavy").
 * @property mood An emoji or string representing the user's mood.
 * @property symptoms A comma-separated string of symptoms experienced (e.g., "Cramps,Bloating").
 * @property notes Custom text notes entered by the user.
 * @property intimacy Boolean flag indicating if intimacy was recorded for the day.
 */
@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val date: LocalDate,
    val flow: String? = null,
    val mood: String? = null,
    val symptoms: String? = null,
    val notes: String? = null,
    val intimacy: Boolean = false
)
