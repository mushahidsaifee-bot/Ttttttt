package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.GoogleAuthHelper
import com.example.data.MasjidRepository
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.MasjidSectionCard
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RichGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.viewmodel.MasjidViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MasjidViewModel,
    userProfile: UserProfile?,
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val localPrefs by viewModel.localPreferences.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryItemsState.collectAsStateWithLifecycle()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showFavouritesDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showSecurityInfo by remember { mutableStateOf(false) }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            viewModel.toggleNotifications(granted)
            onShowMessage(if (granted) "Notifications enabled." else "Notification permission denied on device.")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Account Summary
            item {
                MasjidSectionCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldContainer,
                            border = BorderStroke(2.dp, RichGold),
                            modifier = Modifier.size(56.dp)
                        ) {
                            val photo = userProfile?.photoUrl.orEmpty()
                            if (photo.isNotBlank()) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = userProfile?.fullName,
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile?.fullName.orEmpty().ifBlank { "Community Member" },
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "@${userProfile?.username.orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = userProfile?.email.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Edit Profile & Username
            item {
                SettingsActionRow(
                    icon = Icons.Filled.Edit,
                    title = "Edit Profile & Change Username",
                    subtitle = "Update display name or unique @username",
                    testTag = "settings_edit_profile",
                    onClick = { showEditProfileDialog = true }
                )
            }

            // Google Account Security Info
            item {
                SettingsActionRow(
                    icon = Icons.Filled.Security,
                    title = "Account Security",
                    subtitle = "Managed securely via Google Sign-In",
                    testTag = "settings_security",
                    onClick = { showSecurityInfo = true }
                )
            }

            // Notification Preferences
            item {
                MasjidSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = EmeraldPrimary)
                            Column {
                                Text("Push Notifications", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                                Text("Announcements, prayer reminders & notices", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Switch(
                            checked = userProfile?.notificationsEnabled ?: true,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    scope.launch {
                                        viewModel.toggleNotifications(wantEnable)
                                            .onSuccess {
                                                onShowMessage(if (wantEnable) "Notifications enabled." else "Notifications paused.")
                                            }
                                            .onFailure {
                                                onShowMessage(it.localizedMessage ?: "Failed to update setting.")
                                            }
                                    }
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                        )
                    }
                }
            }

            // Secondary Splash Screens Toggle
            item {
                MasjidSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Slideshow, contentDescription = null, tint = EmeraldPrimary)
                            Column {
                                Text("Mosque Splash Screens", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                                Text("Show GAZI & 3 Masjid intro on launch", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Switch(
                            checked = localPrefs.secondarySplashEnabled,
                            onCheckedChange = { viewModel.setSecondarySplashEnabled(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary)
                        )
                    }
                }
            }

            // Favourite Gallery Images
            item {
                val favCount = userProfile?.favouriteImageIds?.size ?: 0
                SettingsActionRow(
                    icon = Icons.Filled.Favorite,
                    title = "Favourite Gallery Images ($favCount)",
                    subtitle = "View your saved Islamic wallpapers",
                    testTag = "settings_favourites",
                    onClick = { showFavouritesDialog = true }
                )
            }

            // Privacy Policy & Terms
            item {
                SettingsActionRow(
                    icon = Icons.Filled.Policy,
                    title = "Privacy Policy",
                    subtitle = "Data protection & community privacy",
                    testTag = "settings_privacy",
                    onClick = onOpenPrivacy
                )
            }
            item {
                SettingsActionRow(
                    icon = Icons.Filled.Description,
                    title = "Terms and Conditions",
                    subtitle = "Usage guidelines",
                    testTag = "settings_terms",
                    onClick = onOpenTerms
                )
            }

            // Logout & Delete Account
            item {
                SettingsActionRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Logout",
                    subtitle = "Sign out of Masjid-e-Ahlebaith",
                    testTag = "settings_logout",
                    onClick = { showLogoutConfirm = true }
                )
            }
            item {
                SettingsActionRow(
                    icon = Icons.Filled.DeleteForever,
                    title = "Delete Account",
                    subtitle = "Permanently remove profile, username & inquiries",
                    tint = MaterialTheme.colorScheme.error,
                    testTag = "settings_delete_account",
                    onClick = { showDeleteConfirm = true }
                )
            }
        }
    }

    // Edit Profile & Username Dialog
    if (showEditProfileDialog && userProfile != null) {
        var newName by remember { mutableStateOf(userProfile.fullName) }
        var newUsername by remember { mutableStateOf(userProfile.username) }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        var saving by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!saving) showEditProfileDialog = false },
            title = { Text("Edit Profile & Username") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = {
                            newUsername = MasjidRepository.normalizeUsername(it)
                            errorMsg = null
                        },
                        label = { Text("Username") },
                        prefix = { Text("@") },
                        leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!errorMsg.isNullOrBlank()) {
                        Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        saving = true
                        scope.launch {
                            val res = viewModel.updateProfile(userProfile.username, newName, newUsername)
                            saving = false
                            res.onSuccess {
                                showEditProfileDialog = false
                                onShowMessage("Profile updated.")
                            }.onFailure { err ->
                                errorMsg = err.localizedMessage ?: "Failed to update profile."
                            }
                        }
                    },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text(if (saving) "Saving..." else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }, enabled = !saving) {
                    Text("Cancel")
                }
            }
        )
    }

    // Favourite Wallpapers Dialog
    if (showFavouritesDialog) {
        val allItems = (galleryState as? UiState.Success)?.data.orEmpty()
        val favIds = userProfile?.favouriteImageIds.orEmpty()
        val favItems = allItems.filter { it.id in favIds }

        AlertDialog(
            onDismissRequest = { showFavouritesDialog = false },
            title = { Text("Favourite Gallery Images") },
            text = {
                if (favItems.isEmpty()) {
                    Text("You haven't favourited any gallery wallpapers yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                } else {
                    LazyColumn(
                        modifier = Modifier.height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favItems, key = { it.id }) { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = item.title,
                                    placeholder = painterResource(R.drawable.img_hero_banner),
                                    error = painterResource(R.drawable.img_hero_banner),
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                                    Text(item.categoryName, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFavouritesDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Security Info Dialog
    if (showSecurityInfo) {
        AlertDialog(
            onDismissRequest = { showSecurityInfo = false },
            title = { Text("Account Security") },
            text = {
                Text(
                    "Your account uses Google Sign-In via Android Credential Manager and Firebase Authentication. No password is stored in Firestore. To change your Google password or 2-step verification, manage your Google Account security settings.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showSecurityInfo = false }) {
                    Text("OK")
                }
            }
        )
    }

    // Logout Confirmation
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to sign out of Masjid-e-Ahlebaith?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        viewModel.adhanPlayer.stopAndReleasePlayer()
                        GoogleAuthHelper.signOut(credentialManager, scope)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Account Confirmation
    if (showDeleteConfirm) {
        var deleting by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { if (!deleting) showDeleteConfirm = false },
            title = { Text("Delete Account Permanently?") },
            text = {
                Text(
                    "This removes your profile, releases @${userProfile?.username.orEmpty()}, deletes your submitted inquiries, and removes your authentication record. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deleting = true
                        scope.launch {
                            val res = viewModel.deleteAccount(userProfile?.username.orEmpty())
                            deleting = false
                            showDeleteConfirm = false
                            res.onSuccess {
                                GoogleAuthHelper.signOut(credentialManager, scope)
                            }.onFailure { err ->
                                onShowMessage(err.localizedMessage ?: "Account deletion may require a recent sign-in. Try logging out and signing back in first.")
                            }
                        }
                    },
                    enabled = !deleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (deleting) "Deleting..." else "Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }, enabled = !deleting) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    tint: Color = EmeraldPrimary,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, RichGold.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
