package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.CalendarEvent
import com.example.data.model.GalleryItem
import com.example.data.model.HomeBanner
import com.example.data.model.MosqueInfo
import com.example.data.model.NotificationItem
import com.example.data.model.OrganisationSettings
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EmeraldGradientCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MainTab
import com.example.ui.components.MasjidSectionCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SkeletonShimmerBox
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.ArabicFontFamily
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
import com.example.ui.viewmodel.NextPrayerSummary
import com.example.util.IslamicCalendarHelper
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MasjidViewModel,
    userProfile: UserProfile?,
    onNavigateTab: (MainTab) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenContactUs: () -> Unit,
    onOpenEnglishCalendar: () -> Unit,
    onOpenUrduCalendar: () -> Unit
) {
    val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
    val mosquesState by viewModel.mosquesState.collectAsStateWithLifecycle()
    val nextPrayer by viewModel.nextPrayerSummary.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val eventsState by viewModel.calendarEventsState.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryItemsState.collectAsStateWithLifecycle()
    val orgState by viewModel.organisationSettingsState.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val orgSettings = (orgState as? UiState.Success)?.data ?: OrganisationSettings()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()
    val galleryItems = (galleryState as? UiState.Success)?.data.orEmpty()
    val mosques = (mosquesState as? UiState.Success)?.data.orEmpty()

    val todayDates = remember(nextPrayer?.timezone, appSettings.hijriAdjustmentDays) {
        IslamicCalendarHelper.todayFormatted(
            timezoneId = nextPrayer?.timezone ?: "Asia/Kolkata",
            adjustmentDays = appSettings.hijriAdjustmentDays.toInt()
        )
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Top Greeting Bar
            item {
                HomeTopHeader(
                    userProfile = userProfile,
                    appSettings = appSettings,
                    notificationCount = notifications.size,
                    onOpenNotifications = onOpenNotifications
                )
            }

            // 2. Animated Horizontal Banner Slider
            item {
                HomeBannerSlider(
                    bannersState = bannersState,
                    onBannerClick = { target ->
                        when (target.lowercase()) {
                            "prayer" -> onNavigateTab(MainTab.PRAYER)
                            "gallery" -> onNavigateTab(MainTab.GALLERY)
                            "donate" -> onNavigateTab(MainTab.DONATE)
                            "contact" -> onOpenContactUs()
                            "calendar" -> onOpenUrduCalendar()
                            else -> onNavigateTab(MainTab.PRAYER)
                        }
                    }
                )
            }

            // 3. Next Prayer Countdown & Today's Prayer Card
            item {
                HomePrayerHighlightCard(
                    summary = nextPrayer,
                    gregorianDate = todayDates.first,
                    hijriUrdu = todayDates.second.formattedUrdu,
                    hijriEnglish = todayDates.second.formattedEnglish,
                    onOpenPrayerTab = { onNavigateTab(MainTab.PRAYER) }
                )
            }

            // 4. Quick Access Grid
            item {
                SectionHeaderRow(title = "Quick Access", subtitle = "Essential Masjid services")
                Spacer(Modifier.height(10.dp))
                QuickAccessGrid(
                    onPrayer = { onNavigateTab(MainTab.PRAYER) },
                    onGallery = { onNavigateTab(MainTab.GALLERY) },
                    onDonate = { onNavigateTab(MainTab.DONATE) },
                    onContact = onOpenContactUs,
                    onEnglishCal = onOpenEnglishCalendar,
                    onUrduCal = onOpenUrduCalendar
                )
            }

            // 5. Organisation Introduction & Main Mosques
            item {
                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Mosque,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = orgSettings.organisationName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = orgSettings.tagline,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RichGold
                                )
                            }
                        }
                        Text(
                            text = orgSettings.introduction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (mosques.isNotEmpty()) {
                item {
                    SectionHeaderRow(title = "Main Masjids", subtitle = "Three primary community mosques")
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(mosques, key = { it.id }) { mosque ->
                            MosquePreviewCard(mosque = mosque)
                        }
                    }
                }
            }

            // 6. Important Announcements
            item {
                SectionHeaderRow(
                    title = "Important Announcements",
                    subtitle = "Notices & community updates",
                    actionLabel = "View All",
                    onActionClick = onOpenNotifications
                )
                Spacer(Modifier.height(10.dp))
                if (notificationsState is UiState.Loading) {
                    SkeletonShimmerBox(height = 96.dp)
                } else if (notifications.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Filled.Campaign,
                        title = "No Active Announcements",
                        message = "Admin announcements and community notices will appear here."
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        notifications.take(3).forEach { notice ->
                            AnnouncementRowCard(notice = notice, onClick = onOpenNotifications)
                        }
                    }
                }
            }

            // 7. Upcoming Islamic Events
            item {
                SectionHeaderRow(
                    title = "Upcoming Islamic Events",
                    subtitle = "Gatherings & special dates",
                    actionLabel = "Calendar",
                    onActionClick = onOpenUrduCalendar
                )
                Spacer(Modifier.height(10.dp))
                if (events.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Filled.Event,
                        title = "Check Islamic Calendar",
                        message = "Explore upcoming Hijri dates and community programmes in the Calendar."
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        events.take(3).forEach { event ->
                            EventPreviewCard(event = event, onClick = onOpenUrduCalendar)
                        }
                    }
                }
            }

            // 8. Latest Gallery Strip
            item {
                SectionHeaderRow(
                    title = "Latest Gallery",
                    subtitle = "Islamic wallpapers & masjid photography",
                    actionLabel = "Explore",
                    onActionClick = { onNavigateTab(MainTab.GALLERY) }
                )
                Spacer(Modifier.height(10.dp))
                if (galleryItems.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Filled.Collections,
                        title = "Gallery Coming Soon",
                        message = "Administrators can add high-resolution Islamic wallpaper URLs from the Admin Panel."
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(galleryItems.take(6), key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = 3.dp,
                                border = BorderStroke(1.dp, RichGold.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(width = 148.dp, height = 186.dp)
                                    .clickable { onNavigateTab(MainTab.GALLERY) }
                            ) {
                                Box {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.title,
                                        placeholder = painterResource(R.drawable.img_hero_banner),
                                        error = painterResource(R.drawable.img_hero_banner),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, DeepForestGreen.copy(alpha = 0.9f))
                                                )
                                            )
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 9. Donation Call-to-Action Card
            item {
                EmeraldGradientCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Support Masjid-e-Ahlebaith",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Contribute toward masjid maintenance, utilities, and community charity via UPI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGold
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { onNavigateTab(MainTab.DONATE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RichGold,
                                    contentColor = DeepForestGreen
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("home_donate_cta")
                            ) {
                                Icon(Icons.Filled.VolunteerActivism, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Donate Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    userProfile: UserProfile?,
    appSettings: AppSettings,
    notificationCount: Int,
    onOpenNotifications: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(2.dp, RichGold),
                color = EmeraldContainer,
                modifier = Modifier.size(48.dp)
            ) {
                val photo = userProfile?.photoUrl.orEmpty()
                if (photo.isNotBlank()) {
                    AsyncImage(
                        model = photo,
                        contentDescription = userProfile?.fullName ?: "Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (userProfile?.fullName?.firstOrNull() ?: 'M').uppercaseChar().toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column {
                Text(
                    text = appSettings.welcomeTitle.ifBlank { "Assalamu Alaikum" },
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = userProfile?.fullName?.ifBlank { "Community Member" } ?: "Masjid-e-Ahlebaith",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!userProfile?.username.isNullOrBlank()) {
                    Text(
                        text = "@${userProfile?.username}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, RichGold.copy(alpha = 0.4f))
        ) {
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("home_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (notificationCount > 0) {
                            Badge(containerColor = EmeraldPrimary, contentColor = Color.White) {
                                Text(notificationCount.coerceAtMost(99).toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = DeepForestGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBannerSlider(
    bannersState: UiState<List<HomeBanner>>,
    onBannerClick: (String) -> Unit
) {
    when (bannersState) {
        is UiState.Loading -> SkeletonShimmerBox(height = 188.dp, cornerRadius = 22.dp)
        is UiState.Error, is UiState.Success -> {
            val remoteBanners = (bannersState as? UiState.Success)?.data.orEmpty()
            val displayBanners = if (remoteBanners.isNotEmpty()) {
                remoteBanners
            } else {
                listOf(
                    HomeBanner(
                        id = "default_1",
                        title = "Masjid-e-Ahlebaith",
                        description = "Stay connected with daily Salah & community gatherings",
                        imageUrl = "",
                        actionTarget = "prayer"
                    ),
                    HomeBanner(
                        id = "default_2",
                        title = "GAZI Islamic Community",
                        description = "Explore wallpapers, Islamic calendar & direct masjid inquiries",
                        imageUrl = "",
                        actionTarget = "calendar"
                    )
                )
            }

            val pagerState = rememberPagerState(pageCount = { displayBanners.size })
            LaunchedEffect(displayBanners.size) {
                if (displayBanners.size > 1) {
                    while (true) {
                        delay(4200L)
                        val next = (pagerState.currentPage + 1) % displayBanners.size
                        pagerState.animateScrollToPage(next)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 0.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val banner = displayBanners[page]
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 5.dp,
                        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(188.dp)
                            .clickable { onBannerClick(banner.actionTarget) }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val fallbackRes = if (page % 2 == 0) R.drawable.img_masjid_main else R.drawable.img_hero_banner
                            if (banner.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = banner.imageUrl,
                                    contentDescription = banner.title,
                                    placeholder = painterResource(fallbackRes),
                                    error = painterResource(fallbackRes),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(fallbackRes),
                                    contentDescription = banner.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                DeepForestGreen.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = banner.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                if (banner.description.isNotBlank()) {
                                    Text(
                                        text = banner.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftGold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (displayBanners.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(displayBanners.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(width = if (selected) 20.dp else 7.dp, height = 7.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) EmeraldPrimary else RichGold.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePrayerHighlightCard(
    summary: NextPrayerSummary?,
    gregorianDate: String,
    hijriUrdu: String,
    hijriEnglish: String,
    onOpenPrayerTab: () -> Unit
) {
    EmeraldGradientCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = gregorianDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftGold
                )
                Text(
                    text = hijriUrdu,
                    fontFamily = UrduFontFamily,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    text = hijriEnglish,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            Text(
                text = "اَلصَّلَاةُ",
                fontFamily = ArabicFontFamily,
                fontSize = 24.sp,
                color = SoftGold
            )
        }

        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenPrayerTab)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (summary != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Next Prayer: ${summary.nextPrayerName} • ${summary.nextPrayerTime}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = summary.countdownText,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGold
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Prayer Timetable",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View today's timings & offline Adhan audio",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Prayer Screen",
                    tint = SoftGold
                )
            }
        }
    }
}

@Composable
private fun QuickAccessGrid(
    onPrayer: () -> Unit,
    onGallery: () -> Unit,
    onDonate: () -> Unit,
    onContact: () -> Unit,
    onEnglishCal: () -> Unit,
    onUrduCal: () -> Unit
) {
    val actions = listOf(
        Triple("Prayer", Icons.Filled.Mosque, onPrayer),
        Triple("Gallery", Icons.Filled.Collections, onGallery),
        Triple("Donate", Icons.Filled.VolunteerActivism, onDonate),
        Triple("Contact Us", Icons.Filled.ContactPhone, onContact),
        Triple("English Cal", Icons.Filled.CalendarMonth, onEnglishCal),
        Triple("Urdu Cal", Icons.Filled.Event, onUrduCal)
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        actions.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { (label, icon, onClick) ->
                    QuickActionTile(
                        label = label,
                        icon = icon,
                        onClick = onClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(EmeraldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MosquePreviewCard(mosque: MosqueInfo) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.35f)),
        modifier = Modifier.width(230.dp)
    ) {
        Column {
            if (mosque.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = mosque.imageUrl,
                    contentDescription = mosque.name,
                    placeholder = painterResource(R.drawable.img_masjid_main),
                    error = painterResource(R.drawable.img_masjid_main),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.img_masjid_main),
                    contentDescription = mosque.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = mosque.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mosque.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AnnouncementRowCard(notice: NotificationItem, onClick: () -> Unit) {
    MasjidSectionCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Campaign,
                    contentDescription = null,
                    tint = EmeraldPrimary
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = notice.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EventPreviewCard(event: CalendarEvent, onClick: () -> Unit) {
    MasjidSectionCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Event,
                        contentDescription = null,
                        tint = EmeraldPrimary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                if (event.titleUrdu.isNotBlank()) {
                    Text(
                        text = event.titleUrdu,
                        fontFamily = UrduFontFamily,
                        fontSize = 14.sp,
                        color = EmeraldPrimary
                    )
                }
                Text(
                    text = listOf(event.gregorianDate, event.hijriLabel).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
