package com.example.mycycle.model

import androidx.compose.ui.graphics.Color
import com.example.mycycle.ui.theme.*

enum class CyclePhase(
    val displayName: String,
    val description: String,
    val tips: String,
    val color: Color,
    val mascot: String
) {
    MENSTRUAL(
        "Menstrual",
        "Your uterine lining sheds. Estrogen and progesterone are at their lowest. You may feel introspective and need for rest.",
        "Focus on iron-rich and anti-inflammatory foods. Gentle movement only, like restorative yoga or walking.",
        SoftCoralLight,
        "🌸"
    ),
    FOLLICULAR(
        "Follicular",
        "Estrogen is rising as follicles develop. You likely feel creative, sociable, and optimistic.",
        "Try new things and build strength with HIIT or strength training. Support estrogen with cruciferous vegetables.",
        SoftOrange,
        "🌱"
    ),
    OVULATION(
        "Ovulation",
        "LH surge triggers egg release. You are likely at your peak for confidence, charisma, and communication.",
        "Social and intense workouts. Support liver detox with fiber-rich and sulfur-rich foods (eggs, garlic).",
        CalmGreen,
        "✨"
    ),
    LUTEAL(
        "Luteal",
        "Progesterone rises to maintain uterine lining. You might focus on details early on, then wind down as PMS hits.",
        "Balance blood sugar with complex carbs and protein. Gradually decrease exercise intensity towards pilates or yin yoga.",
        SoftPurple,
        "🌙"
    )
}
