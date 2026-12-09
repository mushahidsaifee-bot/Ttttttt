package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CalendarEvent
import com.example.data.model.UiState
import com.example.ui.components.EmeraldGradientCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MasjidSectionCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.RichGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UrduFontFamily
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.viewmodel.MasjidViewModel
import com.example.util.IslamicCalendarHelper
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnglishCalendarScreen(
    viewModel: MasjidViewModel,
    onBack: () -> Unit
) {
    val eventsState by viewModel.calendarEventsState.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()

    val today = remember { LocalDate.now() }
    var currentMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }

    val selectedIso = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val monthPrefix = currentMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
    val selectedDayEvents = remember(events, selectedIso) {
        events.filter { it.gregorianDate == selectedIso }
    }
    val monthEvents = remember(events, monthPrefix) {
        events.filter { it.gregorianDate.startsWith(monthPrefix) }
    }

    val hijriForSelected = remember(selectedDate, appSettings.hijriAdjustmentDays) {
        IslamicCalendarHelper.toIslamicDate(selectedDate, appSettings.hijriAdjustmentDays.toInt())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("English Calendar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepForestGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = SoftGold
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(WarmIvoryBackground)
                .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EmeraldGradientCard {
                    Text(
                        text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Hijri Equivalent: ${hijriForSelected.formattedEnglish}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGold
                    )
                }
            }

            item {
                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month", tint = EmeraldPrimary)
                            }
                            Text(
                                text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month", tint = EmeraldPrimary)
                            }
                        }

                        // Day headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (day == "Fri") EmeraldPrimary else TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val firstOfMonth = currentMonth.atDay(1)
                        val startOffset = firstOfMonth.dayOfWeek.value % 7 // Sun=0..Sat=6
                        val daysInMonth = currentMonth.lengthOfMonth()
                        val totalCells = startOffset + daysInMonth
                        val rows = (totalCells + 6) / 7
                        val eventDatesSet = remember(monthEvents) { monthEvents.map { it.gregorianDate }.toSet() }

                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (c in 0 until 7) {
                                    val cellIndex = r * 7 + c
                                    val dayNumber = cellIndex - startOffset + 1
                                    if (dayNumber in 1..daysInMonth) {
                                        val date = currentMonth.atDay(dayNumber)
                                        val iso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                        val isToday = date == today
                                        val isSelected = date == selectedDate
                                        val hasEvent = iso in eventDatesSet

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> EmeraldPrimary
                                                        isToday -> EmeraldContainer
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .clickable { selectedDate = date },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNumber.toString(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = when {
                                                        isSelected -> Color.White
                                                        isToday -> DeepForestGreen
                                                        else -> TextPrimary
                                                    }
                                                )
                                                if (hasEvent) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) SoftGold else RichGold)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    title = if (selectedDayEvents.isNotEmpty()) "Events on ${selectedDate.format(DateTimeFormatter.ofPattern("d MMM"))}" else "This Month's Events",
                    subtitle = "Synchronized from Masjid Admin"
                )
            }

            val displayList = if (selectedDayEvents.isNotEmpty()) selectedDayEvents else monthEvents
            if (displayList.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Event,
                        title = "No Scheduled Events",
                        message = "No Masjid events or announcements are scheduled for this period."
                    )
                }
            } else {
                items(displayList, key = { it.id }) { event ->
                    CalendarEventRowCard(event = event)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrduIslamicCalendarScreen(
    viewModel: MasjidViewModel,
    onBack: () -> Unit
) {
    val eventsState by viewModel.calendarEventsState.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()

    var offsetDays by remember(appSettings.hijriAdjustmentDays) {
        mutableStateOf(appSettings.hijriAdjustmentDays.toInt())
    }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val islamicInfo = remember(selectedDate, offsetDays) {
        IslamicCalendarHelper.toIslamicDate(selectedDate, offsetDays)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Urdu / Islamic Calendar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepForestGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = SoftGold
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(WarmIvoryBackground)
                .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EmeraldGradientCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "اسلامی ہجری کیلنڈر",
                            fontFamily = UrduFontFamily,
                            fontSize = 22.sp,
                            color = SoftGold
                        )
                        Text(
                            text = islamicInfo.formattedUrdu,
                            fontFamily = UrduFontFamily,
                            fontSize = 28.sp,
                            color = Color.White
                        )
                        Text(
                            text = islamicInfo.formattedEnglish,
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Day Navigator + Moon-Sighting Disclaimer
            item {
                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Day", tint = EmeraldPrimary)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Browse Hijri Date",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Admin Offset: ${if (offsetDays >= 0) "+$offsetDays" else "$offsetDays"} day(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            IconButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Day", tint = EmeraldPrimary)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GoldContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Hijri dates are calculated astronomically and adjusted by the Masjid Administrator (${appSettings.hijriAdjustmentDays} day offset) to align with local moon-sighting announcements.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Important Islamic Dates (Urdu + English)
            item {
                SectionHeaderRow(
                    title = "Important Islamic Dates",
                    subtitle = "اہم اسلامی تاریخیں"
                )
            }

            items(IslamicCalendarHelper.notableIslamicDates) { notable ->
                val isCurrentMonth = notable.hijriMonth == islamicInfo.monthNumber
                MasjidSectionCard(
                    borderColor = if (isCurrentMonth) RichGold else RichGold.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = notable.titleEnglish,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = notable.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = notable.titleUrdu,
                            fontFamily = UrduFontFamily,
                            fontSize = 18.sp,
                            color = EmeraldPrimary
                        )
                    }
                }
            }

            if (events.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        title = "Community Islamic Events",
                        subtitle = "Managed by Masjid Admin"
                    )
                }
                items(events, key = { it.id }) { event ->
                    CalendarEventRowCard(event = event)
                }
            }
        }
    }
}

@Composable
private fun CalendarEventRowCard(event: CalendarEvent) {
    MasjidSectionCard {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                    Text(
                        text = event.gregorianDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            if (event.titleUrdu.isNotBlank()) {
                Text(
                    text = event.titleUrdu,
                    fontFamily = UrduFontFamily,
                    fontSize = 16.sp,
                    color = EmeraldPrimary
                )
            }
            if (event.hijriLabel.isNotBlank()) {
                Text(
                    text = event.hijriLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = RichGold
                )
            }
            if (event.description.isNotBlank()) {
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
