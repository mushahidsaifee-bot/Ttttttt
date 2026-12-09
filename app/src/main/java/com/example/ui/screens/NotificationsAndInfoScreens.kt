package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.NotificationItem
import com.example.data.model.OrganisationSettings
import com.example.data.model.UiState
import com.example.ui.components.EmeraldGradientCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.MasjidSectionCard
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
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.viewmodel.MasjidViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: MasjidViewModel,
    onBack: () -> Unit
) {
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = DeepForestGreen
                )
            )
        },
        containerColor = WarmIvoryBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val state = notificationsState) {
                is UiState.Loading -> {
                    items(3) { SkeletonShimmerBox(height = 96.dp) }
                }
                is UiState.Error -> {
                    item { ErrorStateCard(message = state.message) }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Notifications,
                                title = "No Notifications Yet",
                                message = "Important masjid announcements, prayer updates, and targeted community messages will appear here."
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { item ->
                            NotificationCard(item = item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(item: NotificationItem) {
    val icon = when (item.category.lowercase()) {
        "prayer" -> Icons.Filled.Mosque
        "event" -> Icons.Filled.Event
        "emergency" -> Icons.Filled.Warning
        "announcement" -> Icons.Filled.Campaign
        else -> Icons.Filled.Notifications
    }
    val dateLabel = item.createdAt?.toDate()?.let { date ->
        SimpleDateFormat("d MMM yyyy • h:mm a", Locale.ENGLISH).format(date)
    } ?: "Recent"

    MasjidSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.category.equals("emergency", ignoreCase = true))
                            MaterialTheme.colorScheme.errorContainer
                        else EmeraldContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.category,
                    tint = if (item.category.equals("emergency", ignoreCase = true))
                        MaterialTheme.colorScheme.error
                    else EmeraldPrimary
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldContainer,
                        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = item.category.uppercase(Locale.ENGLISH),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (item.targetType == "selected") {
                        Text(
                            text = "Direct",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

enum class InfoPageType(val title: String) {
    ABOUT_US("About Us"),
    PRIVACY_POLICY("Privacy Policy"),
    TERMS_CONDITIONS("Terms & Conditions")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    pageType: InfoPageType,
    viewModel: MasjidViewModel,
    onBack: () -> Unit
) {
    val orgState by viewModel.organisationSettingsState.collectAsStateWithLifecycle()
    val org = (orgState as? UiState.Success)?.data ?: OrganisationSettings()

    val bodyText = when (pageType) {
        InfoPageType.ABOUT_US -> buildString {
            append(org.introduction)
            if (org.aboutUs.isNotBlank()) {
                append("\n\n")
                append(org.aboutUs)
            }
        }
        InfoPageType.PRIVACY_POLICY -> org.privacyPolicy
        InfoPageType.TERMS_CONDITIONS -> org.termsConditions
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pageType.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("info_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = DeepForestGreen
                )
            )
        },
        containerColor = WarmIvoryBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EmeraldGradientCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = pageType.title,
                                    tint = SoftGold
                                )
                            }
                        }
                        Column {
                            Text(
                                text = org.organisationName.ifBlank { "GAZI" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = org.tagline.ifBlank { "Masjid-e-Ahlebaith Community" },
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGold
                            )
                        }
                    }
                }

                MasjidSectionCard {
                    Text(
                        text = pageType.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
