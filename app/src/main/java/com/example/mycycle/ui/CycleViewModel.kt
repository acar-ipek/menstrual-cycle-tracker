package com.example.mycycle.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycycle.data.*
import com.example.mycycle.model.CyclePhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.*
import org.jsoup.Jsoup

/**
 * ViewModel for managing the state and logic of the menstrual cycle tracker.
 */
class CycleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CycleRepository
    private val sharedPrefs = application.getSharedPreferences("cycle_prefs", Context.MODE_PRIVATE)
    
    val allEntries: StateFlow<List<CycleEntry>>
    val allDailyLogs: StateFlow<List<DailyLog>>

    private val _manualCycleAvg = MutableStateFlow(sharedPrefs.getInt("avg_cycle", 28))
    private val _manualPeriodAvg = MutableStateFlow(sharedPrefs.getInt("avg_period", 5))
    
    val zodiacSign = MutableStateFlow(sharedPrefs.getString("zodiac_sign", "Aries") ?: "Aries")

    private val _horoscope = MutableStateFlow("Loading horoscope...")
    val horoscope: StateFlow<String> = _horoscope

    init {
        val dao = AppDatabase.getDatabase(application).cycleDao()
        repository = CycleRepository(dao)
        allEntries = repository.allEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        allDailyLogs = repository.allDailyLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        fetchHoroscope()
    }

    fun fetchHoroscope() {
        viewModelScope.launch {
            _horoscope.value = "Loading horoscope..."
            try {
                val signIndex = getZodiacIndex(zodiacSign.value)
                val url = "https://www.horoscope.com/us/horoscopes/general/horoscope-general-daily-today.aspx?sign=$signIndex"
                val doc = withContext(Dispatchers.IO) { Jsoup.connect(url).get() }
                val text = doc.select(".main-horoscope p").first()?.text()
                _horoscope.value = text ?: "Could not load horoscope today."
            } catch (e: Exception) {
                _horoscope.value = "Error fetching horoscope: ${e.message}"
            }
        }
    }

    private fun getZodiacIndex(sign: String): Int {
        val signs = listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces")
        return signs.indexOf(sign) + 1
    }

    fun updateZodiacSign(sign: String) {
        zodiacSign.value = sign
        sharedPrefs.edit().putString("zodiac_sign", sign).apply()
        fetchHoroscope()
    }

    val activeEntry: StateFlow<CycleEntry?> = allEntries.map { entries ->
        entries.find { it.endDate == null }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val averageCycleDuration: StateFlow<Int> = _manualCycleAvg.asStateFlow()

    val averageMenstruationDuration: StateFlow<Int> = _manualPeriodAvg.asStateFlow()

    fun updateManualAverages(cycle: Int, period: Int) {
        _manualCycleAvg.value = cycle.coerceAtLeast(21)
        _manualPeriodAvg.value = period.coerceAtLeast(1)
        sharedPrefs.edit().putInt("avg_cycle", _manualCycleAvg.value).putInt("avg_period", _manualPeriodAvg.value).apply()
    }

    fun startPeriod(startDate: LocalDate) {
        viewModelScope.launch {
            if (activeEntry.value == null) {
                repository.insert(CycleEntry(startDate = startDate))
            }
        }
    }

    fun endPeriod(endDate: LocalDate) {
        viewModelScope.launch {
            activeEntry.value?.let { active ->
                if (endDate >= active.startDate) {
                    repository.update(active.copy(endDate = endDate))
                }
            }
        }
    }

    fun saveDailyLog(log: DailyLog) {
        viewModelScope.launch {
            repository.insertDailyLog(log)
        }
    }

    fun getDailyLogForDate(date: LocalDate): DailyLog? {
        return allDailyLogs.value.find { it.date == date }
    }

    fun getPhaseForDate(date: LocalDate, entries: List<CycleEntry>, avgCycle: Int, avgMenstruation: Int): CyclePhase? {
        val manualEntry = entries.find { 
            val end = it.endDate ?: it.startDate.plus(avgMenstruation - 1, DateTimeUnit.DAY)
            date >= it.startDate && date <= end 
        }
        if (manualEntry != null) return CyclePhase.MENSTRUAL

        val lastEntry = entries.maxByOrNull { it.startDate } ?: return null
        
        val daysSinceStart = date.toEpochDays() - lastEntry.startDate.toEpochDays()
        val cycleDay = (daysSinceStart % avgCycle + avgCycle) % avgCycle
        
        return when {
            cycleDay < avgMenstruation -> CyclePhase.MENSTRUAL
            cycleDay < (avgCycle / 2) - 2 -> CyclePhase.FOLLICULAR
            cycleDay < (avgCycle / 2) + 2 -> CyclePhase.OVULATION
            else -> CyclePhase.LUTEAL
        }
    }

    fun getPredictedStartDate(entries: List<CycleEntry>, avgCycle: Int): LocalDate? {
        val lastEntry = entries.maxByOrNull { it.startDate } ?: return null
        return lastEntry.startDate.plus(avgCycle, DateTimeUnit.DAY)
    }
}
