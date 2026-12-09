package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleAuthHelper
import com.example.data.MasjidRepository
import com.example.ui.components.MasjidSectionCard
import com.example.ui.components.islamicGeometricPattern
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RichGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmIvoryBackground
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var activeAction by remember { mutableStateOf<String?>(null) }
    var isSignUpMode by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun triggerGoogleAuth(actionTag: String) {
        errorMessage = null
        isLoading = true
        activeAction = actionTag
        GoogleAuthHelper.onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                isLoading = false
                activeAction = null
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                activeAction = null
                errorMessage = msg
            },
            onAuthCancelled = {
                isLoading = false
                activeAction = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Mosque Architectural Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_masjid_main),
                    contentDescription = "Masjid-e-Ahlebaith",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    DeepForestGreen.copy(alpha = 0.48f),
                                    DeepForestGreen.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "اَلسَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
                        fontFamily = ArabicFontFamily,
                        fontSize = 22.sp,
                        color = SoftGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape,
                        color = DeepForestGreen,
                        border = BorderStroke(2.dp, RichGold)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Mosque,
                                contentDescription = "Masjid-e-Ahlebaith",
                                tint = SoftGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Masjid-e-Ahlebaith",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "GAZI Islamic Community Portal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Login / Sign Up Mode Selector
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, RichGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = { isSignUpMode = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!isSignUpMode) EmeraldPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("auth_mode_login_tab")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Login",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!isSignUpMode) Color.White else DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            onClick = { isSignUpMode = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSignUpMode) EmeraldPrimary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("auth_mode_signup_tab")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Sign Up",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSignUpMode) Color.White else DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = if (isSignUpMode) "Create Your Community Account" else "Welcome Back to Your Masjid",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isSignUpMode) {
                                "Sign up with Google and choose your unique @username to access prayer alerts, saved Islamic wallpapers, donations, and direct inquiries."
                            } else {
                                "Login with your Google account to sync your @username profile, favourite wallpapers, notifications, and inquiry history."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (!errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (!isSignUpMode) {
                            // Primary Login with Google
                            Button(
                                onClick = { triggerGoogleAuth("login") },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("login_with_google_button")
                            ) {
                                if (isLoading && activeAction == "login") {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = SoftGold
                                    )
                                    Spacer(Modifier.size(10.dp))
                                    Text(
                                        text = "Login with Google",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            // Secondary Sign Up with Google
                            OutlinedButton(
                                onClick = { triggerGoogleAuth("signup") },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, RichGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("signup_with_google_button")
                            ) {
                                if (isLoading && activeAction == "signup") {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = EmeraldPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                    Spacer(Modifier.size(10.dp))
                                    Text(
                                        text = "New Member? Sign Up with Google",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepForestGreen
                                    )
                                }
                            }
                        } else {
                            // Primary Sign Up with Google
                            Button(
                                onClick = { triggerGoogleAuth("signup") },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("signup_with_google_button")
                            ) {
                                if (isLoading && activeAction == "signup") {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = SoftGold
                                    )
                                    Spacer(Modifier.size(10.dp))
                                    Text(
                                        text = "Sign Up with Google",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            // Secondary Login with Google
                            OutlinedButton(
                                onClick = { triggerGoogleAuth("login") },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, RichGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("login_with_google_button")
                            ) {
                                if (isLoading && activeAction == "login") {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = EmeraldPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                    Spacer(Modifier.size(10.dp))
                                    Text(
                                        text = "Already Registered? Login with Google",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepForestGreen
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                        Text(
                            text = "Secured by Firebase Authentication & Google Identity. New accounts choose a unique @username immediately after Google Sign-Up.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompleteProfileScreen(
    firebaseUser: FirebaseUser,
    onCheckUsername: suspend (String) -> Result<Boolean>,
    onCompleteProfile: suspend (fullName: String, username: String, email: String, photoUrl: String) -> Result<Unit>,
    onSignOut: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val defaultName = firebaseUser.displayName.orEmpty()
    val defaultEmail = firebaseUser.email.orEmpty()
    val suggestedHandle = remember(defaultEmail, defaultName) {
        val base = defaultEmail.substringBefore("@")
            .ifBlank { defaultName }
            .lowercase()
            .replace(Regex("[^a-z0-9._]"), "")
            .take(20)
        if (base.length >= 3) base else "member_${firebaseUser.uid.take(5).lowercase()}"
    }

    var fullName by remember { mutableStateOf(defaultName) }
    var username by remember { mutableStateOf(suggestedHandle) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.08f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        MasjidSectionCard(modifier = Modifier.widthIn(max = 520.dp)) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Complete Your Community Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pick your unique @username (Instagram-style handle using lowercase letters, numbers, dots, or underscores).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_fullname_input")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = MasjidRepository.normalizeUsername(it)
                        statusText = null
                    },
                    label = { Text("Unique Username") },
                    prefix = { Text("@") },
                    leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
                    singleLine = true,
                    supportingText = { Text("3-30 characters: a-z, 0-9, . or _") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_username_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val res = onCheckUsername(username)
                                res.onSuccess { available ->
                                    isError = !available
                                    statusText = if (available) "@$username is available!" else "@$username is already taken."
                                }.onFailure { err ->
                                    isError = true
                                    statusText = err.message ?: "Invalid username."
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Check Availability")
                    }
                    OutlinedButton(onClick = onSignOut) {
                        Text("Switch Account")
                    }
                }

                if (!statusText.isNullOrBlank()) {
                    Text(
                        text = statusText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.error else EmeraldPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = {
                        isSaving = true
                        statusText = null
                        scope.launch {
                            val res = onCompleteProfile(
                                fullName,
                                username,
                                defaultEmail,
                                firebaseUser.photoUrl?.toString().orEmpty()
                            )
                            isSaving = false
                            res.onFailure { err ->
                                isError = true
                                statusText = err.localizedMessage ?: "Failed to save profile."
                            }
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_submit_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Enter Masjid-e-Ahlebaith")
                    }
                }
            }
        }
    }
}
