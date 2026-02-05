package com.example.mycycle.data

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class CycleRepository(private val cycleDao: CycleDao) {
    val allEntries: Flow<List<CycleEntry>> = cycleDao.getAllEntries()
    val allDailyLogs: Flow<List<DailyLog>> = cycleDao.getAllDailyLogs()

    suspend fun insert(entry: CycleEntry) {
        cycleDao.insertEntry(entry)
    }

    suspend fun update(entry: CycleEntry) {
        cycleDao.updateEntry(entry)
    }

    suspend fun getDailyLog(date: LocalDate): DailyLog? {
        return cycleDao.getDailyLog(date)
    }

    suspend fun insertDailyLog(log: DailyLog) {
        cycleDao.insertDailyLog(log)
    }
}
