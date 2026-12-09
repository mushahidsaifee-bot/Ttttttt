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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UiState
import com.example.ui.components.EmeraldGradientCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.MasjidSectionCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SkeletonShimmerBox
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
import com.example.ui.viewmodel.PrayerEntry
import com.example.util.IslamicCalendarHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(viewModel: MasjidViewModel) {
    val timingsState by viewModel.prayerTimingsState.collectAsStateWithLifecycle()
    val nextSummary by viewModel.nextPrayerSummary.collectAsStateWithLifecycle()
    val adhanSettings by viewModel.adhanSettings.collectAsStateWithLifecycle()
    val adhanState by viewModel.adhanState.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    // Ensure no unnecessary background playback when leaving Prayer tab
    DisposableEffect(Unit) {
        onDispose {
            viewModel.adhanPlayer.pause()
        }
    }

    val tz = nextSummary?.timezone ?: "Asia/Kolkata"
    val todayDates = remember(tz, appSettings.hijriAdjustmentDays) {
        IslamicCalendarHelper.todayFormatted(tz, appSettings.hijriAdjustmentDays.toInt())
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshAll() },
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EmeraldGradientCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Daily Prayer Timings",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = todayDates.first,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGold
                            )
                            Text(
                                text = todayDates.second.formattedUrdu,
                                fontFamily = UrduFontFamily,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${todayDates.second.formattedEnglish} • $tz",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Mosque,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    if (nextSummary != null) {
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "UPCOMING: ${nextSummary!!.nextPrayerName.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = "Adhan at ${nextSummary!!.nextPrayerTime}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = RichGold
                                ) {
                                    Text(
                                        text = nextSummary!!.countdownText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Timetable section (never hardcoded)
            item {
                SectionHeaderRow(
                    title = "Today's Salah Schedule",
                    subtitle = "Synchronized live from Masjid Admin"
                )
            }

            when (val state = timingsState) {
                is UiState.Loading -> {
                    item { SkeletonShimmerBox(height = 240.dp) }
                }
                is UiState.Error -> {
                    item { ErrorStateCard(message = state.message) }
                }
                is UiState.Success -> {
                    if (state.data == null || nextSummary == null) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.AccessTime,
                                title = "Prayer Timings Pending",
                                message = "The Masjid Administrator has not published today's timetable yet. Once configured in the Admin Panel, all 5 daily prayers and Friday timings will appear here automatically."
                            )
                        }
                    } else {
                        val summary = nextSummary!!
                        if (summary.specialAnnouncement.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GoldContainer,
                                    border = BorderStroke(1.dp, RichGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = DeepForestGreen)
                                        Text(
                                            text = summary.specialAnnouncement,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            MasjidSectionCard {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("PRAYER", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(1.3f))
                                        Text("ADHAN", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(1f))
                                        Text("JAMAAT", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(1f))
                                    }
                                    summary.prayers.forEach { entry ->
                                        PrayerRowItem(entry = entry)
                                    }
                                }
                            }
                        }

                        // Jummah Card
                        item {
                            MasjidSectionCard(borderColor = RichGold) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Jummah (Friday) Prayer",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = DeepForestGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Adhan: ${summary.jummahAdhan}  •  Jamaat: ${summary.jummahJamaat}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Mosque,
                                        contentDescription = "Jummah",
                                        tint = RichGold,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Offline Adhan Audio Player (5 bundled tracks)
            item {
                SectionHeaderRow(
                    title = "Offline Adhan Audio",
                    subtitle = "5 bundled Adhan tracks with volume & track selection"
                )
                Spacer(Modifier.height(10.dp))
                val defaultNames = listOf(
                    "Fajr Dawn Adhan",
                    "Makkah Haram Style",
                    "Madinah Nabawi Style",
                    "Al-Aqsa Classic",
                    "Masjid-e-Ahlebaith Chime"
                )
                val trackTitles = List(5) { idx ->
                    adhanSettings.trackTitles.getOrNull(idx)?.takeIf { it.isNotBlank() } ?: defaultNames[idx]
                }

                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trackTitles[adhanState.selectedTrackIndex],
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (adhanState.isPlaying) "Playing offline track..." else "Ready for offline playback",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            FilledIconButton(
                                onClick = { viewModel.adhanPlayer.togglePlayPause() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .size(50.dp)
                                    .testTag("adhan_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (adhanState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (adhanState.isPlaying) "Pause Adhan" else "Play Adhan"
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { adhanState.progressFraction },
                            color = EmeraldPrimary,
                            trackColor = EmeraldContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Volume",
                                tint = EmeraldPrimary
                            )
                            Slider(
                                value = adhanState.volume,
                                onValueChange = { viewModel.setAdhanVolume(it) },
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldPrimary,
                                    activeTrackColor = EmeraldPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${(adhanState.volume * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            trackTitles.forEachIndexed { index, title ->
                                val selected = index == adhanState.selectedTrackIndex
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = if (selected) BorderStroke(1.dp, EmeraldPrimary) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectAdhanTrack(index, autoPlay = true) }
                                        .testTag("adhan_track_$index")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = if (selected) EmeraldPrimary else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${index + 1}. $title",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) DeepForestGreen else TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (selected) {
                                            Text(
                                                text = if (adhanState.isPlaying) "Playing" else "Selected",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerRowItem(entry: PrayerEntry) {
    val icon: ImageVector = when (entry.name) {
        "Fajr" -> Icons.Filled.WbTwilight
        "Dhuhr" -> Icons.Filled.WbSunny
        "Asr" -> Icons.Filled.LightMode
        "Maghrib" -> Icons.Filled.NightsStay
        else -> Icons.Filled.Bedtime
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (entry.isNext) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = if (entry.isNext) BorderStroke(1.2.dp, EmeraldPrimary) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1.3f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (entry.isNext) EmeraldPrimary else Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = entry.name,
                        tint = if (entry.isNext) Color.White else EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold,
                    color = DeepForestGreen
                )
            }
            Text(
                text = entry.adhanTime,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = entry.jamaatTime,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
