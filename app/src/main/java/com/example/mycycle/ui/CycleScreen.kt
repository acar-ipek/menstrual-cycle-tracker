package com.example.mycycle.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mycycle.data.CycleEntry
import com.example.mycycle.data.DailyLog
import com.example.mycycle.model.CyclePhase
import com.example.mycycle.ui.theme.*
import com.example.mycycle.util.MoonPhaseUtils
import kotlinx.datetime.*
import java.util.Locale

/**
 * The main entry point for the UI, handling navigation between different tabs.
 */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CycleViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val entries by viewModel.allEntries.collectAsState()
    val avgCycle by viewModel.averageCycleDuration.collectAsState()
    val avgMenstruation by viewModel.averageMenstruationDuration.collectAsState()
    val activeEntry by viewModel.activeEntry.collectAsState()
    
    var showLoggingSheet by remember { mutableStateOf(false) }
    var loggingDate by remember { mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault())) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, "Today") },
                    label = { Text("Today") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, "Calendar") },
                    label = { Text("Calendar") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, "Settings") },
                    label = { Text("Settings") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = { 
                        loggingDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
                        showLoggingSheet = true 
                    },
                    icon = { Icon(Icons.Default.Edit, null) },
                    text = { Text("Quick Log") },
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> TodayScreen(entries, activeEntry, avgCycle, avgMenstruation, viewModel)
                1 -> CalendarScreen(entries, avgCycle, avgMenstruation, viewModel) { date ->
                    loggingDate = date
                    showLoggingSheet = true
                }
                2 -> SettingsScreen(viewModel)
            }
        }
        
        if (showLoggingSheet) {
            LoggingBottomSheet(
                date = loggingDate,
                onDismiss = { showLoggingSheet = false },
                viewModel = viewModel
            )
        }
    }
}

/**
 * Screen displaying the interactive calendar.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarScreen(
    entries: List<CycleEntry>,
    avgCycle: Int,
    avgMenstruation: Int,
    viewModel: CycleViewModel,
    onDateSelected: (LocalDate) -> Unit
) {
    var currentMonth by remember { mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault())) }
    val daysInMonth = getDaysInMonth(currentMonth)
    val firstDayOfWeek = (LocalDate(currentMonth.year, currentMonth.month, 1).dayOfWeek.ordinal)
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(shadowElevation = 4.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${currentMonth.month.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }} ${currentMonth.year}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = { currentMonth = currentMonth.minus(1, DateTimeUnit.MONTH) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                        }
                        IconButton(onClick = { currentMonth = currentMonth.plus(1, DateTimeUnit.MONTH) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                        }
                    }
                }
                Text(
                    "Cycle Day ${getDayInCycle(today, entries, avgCycle)} • ${viewModel.getPhaseForDate(today, entries, avgCycle, avgMenstruation)?.displayName ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            weekdays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            items(firstDayOfWeek) { Spacer(modifier = Modifier.size(48.dp)) }
            items(daysInMonth) { day ->
                val date = LocalDate(currentMonth.year, currentMonth.month, day + 1)
                val phase = viewModel.getPhaseForDate(date, entries, avgCycle, avgMenstruation)
                val log = viewModel.allDailyLogs.collectAsState().value.find { it.date == date }
                
                CalendarDateCell(
                    date = date,
                    phase = phase,
                    isToday = date == today,
                    hasLog = log != null,
                    onClick = { onDateSelected(date) }
                )
            }
        }
        PhaseLegend()
    }
}

/**
 * Legend explaining the color coding for cycle phases.
 */
@Composable
fun PhaseLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyclePhase.entries.forEach { phase ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (phase == CyclePhase.MENSTRUAL) SoftCoral else phase.color.copy(alpha = 0.5f))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(phase.displayName, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/**
 * A single cell in the calendar grid.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarDateCell(
    date: LocalDate,
    phase: CyclePhase?,
    isToday: Boolean,
    hasLog: Boolean,
    onClick: () -> Unit
) {
    val isPeriod = phase == CyclePhase.MENSTRUAL
    val moonPhase = MoonPhaseUtils.getMoonPhase(date)
    val moonInfo = MoonPhaseUtils.getMoonPhaseInfo(moonPhase)
    
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isPeriod -> SoftCoral
                    phase != null -> phase.color.copy(alpha = 0.3f)
                    else -> Color.Transparent
                }
            )
            .then(
                if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                else Modifier
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = moonInfo.emoji,
                fontSize = 10.sp
            )
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 14.sp,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isPeriod) Color.White else Color.Unspecified
            )
            if (hasLog) {
                Box(modifier = Modifier.padding(top = 2.dp).size(4.dp).clip(CircleShape).background(if (isPeriod) Color.White else MaterialTheme.colorScheme.secondary))
            }
        }
    }
}

/**
 * Bottom sheet for logging symptoms, mood, and period status.
 */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoggingBottomSheet(
    date: LocalDate,
    onDismiss: () -> Unit,
    viewModel: CycleViewModel
) {
    val log = viewModel.allDailyLogs.collectAsState().value.find { it.date == date } ?: DailyLog(date)
    val entries by viewModel.allEntries.collectAsState()
    val activeEntry = entries.find { it.endDate == null }
    val isDateInPeriod = entries.any { entry ->
        date >= entry.startDate && (entry.endDate == null || date <= entry.endDate)
    }
    
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            Text(
                "Logging for ${date.dayOfMonth} ${date.month.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            val isPeriodStart = entries.any { it.startDate == date }
            if (!isDateInPeriod || isPeriodStart) {
                Button(
                    onClick = { if (!isPeriodStart) viewModel.startPeriod(date) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isPeriodStart) SoftCoralLight else SoftCoral),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isPeriodStart) "Period Started on this day" else "Period Started Today")
                }
            } else if (activeEntry != null && date >= activeEntry.startDate) {
                Button(
                    onClick = { viewModel.endPeriod(date) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftCoralLight),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Period Ended on this day")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            LoggingSection(title = "Flow Intensity", color = SoftCoral) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Light", "Medium", "Heavy").forEach { intensity ->
                        FilterChip(
                            selected = log.flow == intensity,
                            onClick = { viewModel.saveDailyLog(log.copy(flow = intensity)) },
                            label = { Text(intensity) },
                            shape = RoundedCornerShape(24.dp)
                        )
                    }
                }
            }

            LoggingSection(title = "Symptoms", color = SoftPurple) {
                val symptoms = listOf("Cramps", "Headache", "Bloating", "Acne", "Backache")
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    symptoms.forEach { symptom ->
                        val isSelected = log.symptoms?.contains(symptom) == true
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val newSymptoms = if (isSelected) {
                                    log.symptoms?.split(",")?.filter { it != symptom }?.joinToString(",")
                                } else {
                                    if (log.symptoms.isNullOrBlank()) symptom else "${log.symptoms},$symptom"
                                }
                                viewModel.saveDailyLog(log.copy(symptoms = newSymptoms))
                            },
                            label = { Text(symptom) }
                        )
                    }
                }
            }

            LoggingSection(title = "Mood", color = SoftOrange) {
                var moodValue by remember { mutableFloatStateOf(0.5f) }
                val emojis = listOf("😢", "😐", "🙂", "😊", "🤩")
                val selectedEmoji = emojis[(moodValue * (emojis.size - 1)).toInt()]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(selectedEmoji, fontSize = 40.sp)
                    Slider(value = moodValue, onValueChange = { 
                        moodValue = it
                        viewModel.saveDailyLog(log.copy(mood = selectedEmoji))
                    })
                }
            }

            LoggingSection(title = "Notes", color = CalmBlue) {
                OutlinedTextField(
                    value = log.notes ?: "",
                    onValueChange = { viewModel.saveDailyLog(log.copy(notes = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("How was your day?") },
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text("Done")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Helper component for sections in the logging bottom sheet.
 */
@Composable
fun LoggingSection(title: String, color: Color, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp, 24.dp).clip(RoundedCornerShape(4.dp)).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

/**
 * Screen displaying information about the current day, including phase and horoscope.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TodayScreen(
    entries: List<CycleEntry>,
    activeEntry: CycleEntry?,
    avgCycle: Int,
    avgMenstruation: Int,
    viewModel: CycleViewModel
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val currentPhase = viewModel.getPhaseForDate(today, entries, avgCycle, avgMenstruation)
    val moonPhase = MoonPhaseUtils.getMoonPhase(today)
    val moonInfo = MoonPhaseUtils.getMoonPhaseInfo(moonPhase)
    val horoscope by viewModel.horoscope.collectAsState()
    val zodiac by viewModel.zodiacSign.collectAsState()
    
    val predictedStart = viewModel.getPredictedStartDate(entries, avgCycle)
    val daysUntil = predictedStart?.let { it.toEpochDays() - today.toEpochDays() } ?: -1

    var showMoonDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${today.dayOfMonth} ${today.month.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }}, ${today.year}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Light
        )
        Row(
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { showMoonDialog = true }.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${moonInfo.emoji} ${moonInfo.name}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp).padding(start = 4.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.size(200.dp).clip(CircleShape).background(currentPhase?.color?.copy(alpha = 0.2f) ?: Color.LightGray.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = currentPhase?.displayName ?: "No Data",
                    style = MaterialTheme.typography.headlineMedium,
                    color = currentPhase?.color ?: Color.Gray,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Day ${getDayInCycle(today, entries, avgCycle)}", style = MaterialTheme.typography.titleLarge)
                
                if (daysUntil >= 0 && activeEntry == null) {
                    Text(
                        text = if (daysUntil == 0) "Period expected today" else if (daysUntil == 1) "1 day until period" else "$daysUntil days until period",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (daysUntil <= 2) SoftCoral else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (activeEntry == null) {
            Button(
                onClick = { viewModel.startPeriod(today) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Period Started Today", fontSize = 18.sp)
            }
        } else {
            Button(
                onClick = { viewModel.endPeriod(today) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SoftCoralLight, contentColor = Color.Black)
            ) {
                Text("Period Ended Today", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentPhase?.color?.copy(alpha = 0.1f) ?: MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Insights", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(currentPhase?.description ?: "Track your cycle to see phase insights.", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Text("💡 ${currentPhase?.tips ?: "Tips will appear here."}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Daily Horoscope ($zodiac)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(horoscope, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    if (showMoonDialog) {
        MoonPhaseDialog(moonInfo = moonInfo, onDismiss = { showMoonDialog = false })
    }
}

/**
 * Dialog showing spiritual significance of the moon phase.
 */
@Composable
fun MoonPhaseDialog(moonInfo: MoonPhaseUtils.MoonPhaseInfo, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(moonInfo.emoji, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(moonInfo.name, style = MaterialTheme.typography.headlineSmall)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Theme", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(moonInfo.theme, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                
                Text("Practices", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(moonInfo.practices, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                
                Text("Syncing Tip", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(moonInfo.syncingTip, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

/**
 * Screen for user settings and preferences.
 */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: CycleViewModel) {
    val entries by viewModel.allEntries.collectAsState()
    val avgCycle by viewModel.averageCycleDuration.collectAsState()
    val avgPeriod by viewModel.averageMenstruationDuration.collectAsState()
    val zodiac by viewModel.zodiacSign.collectAsState()

    var showZodiacDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Personalization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column {
                ListItem(
                    headlineContent = { Text("Zodiac Sign") },
                    supportingContent = { Text(zodiac) },
                    trailingContent = { Icon(Icons.Default.Edit, null) },
                    modifier = Modifier.clickable { showZodiacDialog = true }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Cycle Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Average Cycle Length", modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.updateManualAverages(avgCycle - 1, avgPeriod) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null) }
                        Text("$avgCycle", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { viewModel.updateManualAverages(avgCycle + 1, avgPeriod) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Average Period Length", modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.updateManualAverages(avgCycle, avgPeriod - 1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null) }
                        Text("$avgPeriod", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { viewModel.updateManualAverages(avgCycle, avgPeriod + 1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Period History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        entries.sortedByDescending { it.startDate }.forEach { entry ->
            Card(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                ListItem(
                    headlineContent = { Text("${entry.startDate.dayOfMonth} ${entry.startDate.month.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }} - ${entry.endDate?.let { "${it.dayOfMonth} ${it.month.name.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }}" } ?: "Ongoing"}") },
                    trailingContent = { 
                        entry.endDate?.let { end ->
                            Text("${end.toEpochDays() - entry.startDate.toEpochDays() + 1}d", color = SoftCoral, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
        if (entries.isEmpty()) {
            Text("No history recorded yet.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, modifier = Modifier.padding(8.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showZodiacDialog) {
        val signs = listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces")
        AlertDialog(
            onDismissRequest = { showZodiacDialog = false },
            title = { Text("Select Zodiac Sign") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    signs.forEach { sign ->
                        Text(
                            text = sign,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updateZodiacSign(sign)
                                    showZodiacDialog = false
                                }
                                .padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showZodiacDialog = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Utility function to get the number of days in a given month/year.
 */
@RequiresApi(Build.VERSION_CODES.O)
fun getDaysInMonth(date: LocalDate): Int {
    val month = date.month
    val year = date.year
    return when (month) {
        Month.FEBRUARY -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
        else -> 31
    }
}

/**
 * Utility function to calculate the current day in the cycle.
 */
fun getDayInCycle(today: LocalDate, entries: List<CycleEntry>, avgCycle: Int): Int {
    val lastEntry = entries.maxByOrNull { it.startDate } ?: return 1
    val daysSinceStart = today.toEpochDays() - lastEntry.startDate.toEpochDays()
    return (daysSinceStart % avgCycle + avgCycle) % avgCycle + 1
}
