package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.EmeraldGradientCard
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RichGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmIvoryBackground

private data class MoreMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun MoreScreen(
    onOpenContactUs: () -> Unit,
    onOpenEnglishCalendar: () -> Unit,
    onOpenUrduCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAboutUs: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    val menuItems = listOf(
        MoreMenuItem(
            title = "Contact Us",
            subtitle = "Address, map, WhatsApp inquiry card & messaging",
            icon = Icons.Filled.ContactPhone,
            testTag = "more_contact_us",
            onClick = onOpenContactUs
        ),
        MoreMenuItem(
            title = "English Calendar",
            subtitle = "Gregorian monthly schedule & community events",
            icon = Icons.Filled.CalendarMonth,
            testTag = "more_english_calendar",
            onClick = onOpenEnglishCalendar
        ),
        MoreMenuItem(
            title = "Urdu / Islamic Calendar",
            subtitle = "Hijri dates, Urdu months & blessed occasions",
            icon = Icons.Filled.Event,
            testTag = "more_urdu_calendar",
            onClick = onOpenUrduCalendar
        ),
        MoreMenuItem(
            title = "Settings",
            subtitle = "Profile, @username, notifications & account",
            icon = Icons.Filled.Settings,
            testTag = "more_settings",
            onClick = onOpenSettings
        ),
        MoreMenuItem(
            title = "About Us",
            subtitle = "GAZI organisation & Masjid-e-Ahlebaith mission",
            icon = Icons.Filled.Info,
            testTag = "more_about_us",
            onClick = onOpenAboutUs
        ),
        MoreMenuItem(
            title = "Privacy Policy",
            subtitle = "How your account and inquiry data are protected",
            icon = Icons.Filled.Policy,
            testTag = "more_privacy",
            onClick = onOpenPrivacyPolicy
        ),
        MoreMenuItem(
            title = "Terms and Conditions",
            subtitle = "Community guidelines and terms of service",
            icon = Icons.Filled.Description,
            testTag = "more_terms",
            onClick = onOpenTerms
        ),
        MoreMenuItem(
            title = "Share Application",
            subtitle = "Invite family and community members",
            icon = Icons.Filled.Share,
            testTag = "more_share_app",
            onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Assalamu Alaikum! Join Masjid-e-Ahlebaith (GAZI) for daily prayer timings, Adhan audio, Islamic calendar, and community updates: https://play.google.com/store/apps/details?id=${context.packageName}"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Masjid-e-Ahlebaith"))
            }
        ),
        MoreMenuItem(
            title = "Rate Application",
            subtitle = "Share your feedback on Google Play",
            icon = Icons.Filled.StarRate,
            testTag = "more_rate_app",
            onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")))
                } catch (_: ActivityNotFoundException) {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}"))
                        )
                    }.onFailure {
                        onShowMessage("Play Store listing will be available once published.")
                    }
                }
            }
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EmeraldGradientCard {
                Text(
                    text = "More & Community",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Calendars, masjid contact, settings & GAZI policies",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftGold
                )
            }
        }

        items(menuItems, key = { it.title }) { item ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, RichGold.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = item.onClick)
                    .testTag(item.testTag)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}
