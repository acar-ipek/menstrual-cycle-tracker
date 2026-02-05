package com.example.mycycle.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface CycleDao {
    @Query("SELECT * FROM cycle_entries ORDER BY startDate DESC")
    fun getAllEntries(): Flow<List<CycleEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: CycleEntry)

    @Update
    suspend fun updateEntry(entry: CycleEntry)

    @Delete
    suspend fun deleteEntry(entry: CycleEntry)

    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllDailyLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    suspend fun getDailyLog(date: LocalDate): DailyLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLog)
}
