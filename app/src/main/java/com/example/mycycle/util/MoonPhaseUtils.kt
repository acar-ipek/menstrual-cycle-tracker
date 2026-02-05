package com.example.mycycle.util

import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import java.time.temporal.ChronoUnit

/**
 * Utility class to calculate the moon phase for a given date and provide spiritual insights.
 */
object MoonPhaseUtils {
    @RequiresApi(Build.VERSION_CODES.O)
    private val NEW_MOON_REFERENCE = java.time.LocalDate.of(2000, 1, 6)
    private const val LUNAR_MONTH_DAYS = 29.530588853

    /**
     * Calculates the moon phase as a value between 0 and 1.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getMoonPhase(date: LocalDate): Double {
        val javaDate = date.toJavaLocalDate()
        val daysSinceReference = ChronoUnit.DAYS.between(NEW_MOON_REFERENCE, javaDate)
        val phase = (daysSinceReference % LUNAR_MONTH_DAYS) / LUNAR_MONTH_DAYS
        return if (phase < 0) phase + 1 else phase
    }

    /**
     * Returns info for the moon phase.
     */
    fun getMoonPhaseInfo(phase: Double): MoonPhaseInfo {
        return when {
            phase !in 0.0625..<0.9375 -> MoonPhaseInfo(
                "New Moon", "🌑", "Beginnings, Seeds, Intention",
                "Write down what you wish to cultivate. Begin a vision board. Meditate in silence. Honor the darkness as a sacred space for gestation.",
                "Align with the Menstrual Phase for deep introspection, or the Follicular Phase for seeding new ideas."
            )
            phase < 0.1875 -> MoonPhaseInfo(
                "Waxing Crescent", "🌒", "Clarity, Attraction, First Steps",
                "Refine your plan into one actionable step. Gather resources and research. Use 'I am' affirmations. Plant literal seeds.",
                "Corresponds with the late Follicular Phase—energy and clarity are rising."
            )
            phase < 0.3125 -> MoonPhaseInfo(
                "First Quarter", "🌓", "Challenge, Decision, Action",
                "Address any blocks head-on. Make decisive choices. Take bold action and push forward with momentum. Stand up for your intentions.",
                "Mirrors the high-energy, action-oriented Ovulatory Phase."
            )
            phase < 0.4375 -> MoonPhaseInfo(
                "Waxing Gibbous", "🌔", "Refinement, Adjustment, Persistence",
                "Review and refine your approach. Practice gratitude for what is already supporting you. Stay the course and trust the process.",
                "Aligns with the early Luteal Phase—a time for focused detail work."
            )
            phase < 0.5625 -> MoonPhaseInfo(
                "Full Moon", "🌕", "Culmination, Illumination, Release",
                "Charge crystals or water in moonlight. Acknowledge your progress and celebrate. Perform a release ritual by letting go of limiting beliefs.",
                "Often linked to the Ovulatory Phase or the onset of Menstruation (a time of release)."
            )
            phase < 0.6875 -> MoonPhaseInfo(
                "Waning Gibbous", "🌖", "Gratitude, Sharing, Integration",
                "Pass on what you've learned. Journal for insight: 'What is the lesson in this cycle?'. Practice generosity and share your wisdom.",
                "Corresponds with the early-to-mid Luteal Phase—energy begins to turn inward."
            )
            phase < 0.8125 -> MoonPhaseInfo(
                "Last Quarter", "🌗", "Release, Forgiveness, Surrender",
                "Declutter your physical space. Practice forgiveness for yourself and others. Write letters to release outdated patterns.",
                "Aligns with the late Luteal/Pre-Menstrual Phase—a natural time of release and shedding."
            )
            else -> MoonPhaseInfo(
                "Waning Crescent", "🌘", "Surrender, Rest, Spiritual Insight",
                "Prioritize deep rest and solitude. Keep a dream journal and pay attention to intuition. Connect with your spiritual core without agenda.",
                "Deeply syncs with the Menstrual Phase—a time of inward focus, rest, and renewal."
            )
        }
    }

    data class MoonPhaseInfo(
        val name: String,
        val emoji: String,
        val theme: String,
        val practices: String,
        val syncingTip: String
    )
}
