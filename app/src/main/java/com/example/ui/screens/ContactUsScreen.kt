package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.data.model.ContactSettings
import com.example.data.model.Inquiry
import com.example.data.model.OrganisationSettings
import com.example.data.model.UiState
import com.example.data.model.UserProfile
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
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.viewmodel.MasjidViewModel
import com.example.util.InquiryCardData
import com.example.util.InquiryCardGenerator
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(
    viewModel: MasjidViewModel,
    userProfile: UserProfile?,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val contactState by viewModel.contactSettingsState.collectAsStateWithLifecycle()
    val orgState by viewModel.organisationSettingsState.collectAsStateWithLifecycle()
    val inquiriesState by viewModel.myInquiriesState.collectAsStateWithLifecycle()

    val contact = (contactState as? UiState.Success)?.data ?: ContactSettings()
    val org = (orgState as? UiState.Success)?.data ?: OrganisationSettings()
    val myInquiries = (inquiriesState as? UiState.Success)?.data.orEmpty()

    var fullName by remember(userProfile?.fullName) { mutableStateOf(userProfile?.fullName.orEmpty()) }
    var mobileNumber by remember { mutableStateOf("") }
    var email by remember(userProfile?.email) { mutableStateOf(userProfile?.email.orEmpty()) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var showRecipientDialog by remember { mutableStateOf(false) }
    var selectedRecipient by remember { mutableStateOf("Maulana") }
    var isSubmitting by remember { mutableStateOf(false) }

    var generatedCardPreview by remember { mutableStateOf<Bitmap?>(null) }
    var generatedCardUri by remember { mutableStateOf<Uri?>(null) }

    fun openInGoogleMaps() {
        val uri = Uri.parse("geo:${contact.latitude},${contact.longitude}?q=${contact.latitude},${contact.longitude}(${Uri.encode(contact.masjidName)})")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        runCatching { context.startActivity(intent) }.onFailure {
            val webUri = Uri.parse("https://maps.google.com/?q=${contact.latitude},${contact.longitude}")
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    fun getDirections() {
        val navUri = Uri.parse("google.navigation:q=${contact.latitude},${contact.longitude}")
        val intent = Intent(Intent.ACTION_VIEW, navUri)
        runCatching { context.startActivity(intent) }.onFailure {
            val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${contact.latitude},${contact.longitude}")
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Us") },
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
            // 1. Top Masjid Contact Information
            item {
                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Mosque, contentDescription = null, tint = EmeraldPrimary)
                            }
                            Column {
                                Text(
                                    text = contact.masjidName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = org.organisationName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RichGold
                                )
                            }
                        }
                        ContactDetailRow(Icons.Filled.LocationOn, contact.address)
                        if (contact.phone.isNotBlank()) ContactDetailRow(Icons.Filled.Phone, contact.phone)
                        if (contact.email.isNotBlank()) ContactDetailRow(Icons.Filled.Email, contact.email)
                        if (contact.officeDetails.isNotBlank()) ContactDetailRow(Icons.Filled.AccessTime, contact.officeDetails)
                    }
                }
            }

            // 2. Compact Interactive Map Section
            item {
                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Masjid Location",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )

                        val mapsKey = BuildConfig.MAPS_API_KEY
                        val hasMapsKey = mapsKey.isNotBlank() && mapsKey != "MY_MAPS_API_KEY"
                        val mosqueLatLng = remember(contact.latitude, contact.longitude) {
                            LatLng(contact.latitude, contact.longitude)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, RichGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        ) {
                            if (hasMapsKey) {
                                val cameraState = rememberCameraPositionState {
                                    position = CameraPosition.fromLatLngZoom(mosqueLatLng, 15f)
                                }
                                LaunchedEffect(mosqueLatLng) {
                                    cameraState.position = CameraPosition.fromLatLngZoom(mosqueLatLng, 15f)
                                }
                                GoogleMap(
                                    modifier = Modifier.fillMaxSize(),
                                    cameraPositionState = cameraState
                                ) {
                                    Marker(
                                        state = MarkerState(position = mosqueLatLng),
                                        title = contact.masjidName,
                                        snippet = contact.address
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painter = painterResource(R.drawable.img_masjid_main),
                                        contentDescription = contact.masjidName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(DeepForestGreen.copy(alpha = 0.72f))
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Map,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = contact.masjidName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Coordinates: ${String.format("%.4f", contact.latitude)}, ${String.format("%.4f", contact.longitude)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftGold
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { openInGoogleMaps() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_google_maps_button")
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open in Maps")
                            }
                            Button(
                                onClick = { getDirections() },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("get_directions_button")
                            ) {
                                Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Directions")
                            }
                        }
                    }
                }
            }

            // 3. Inquiry Form with Share Inquiry (Image Card) & Send Inquiry (Firestore)
            item {
                MasjidSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Masjid Inquiry Form",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Generate an Official WhatsApp Inquiry Card image or send directly to masjid leadership.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_name_input")
                        )
                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            label = { Text("Mobile Number") },
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_phone_input")
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_email_input")
                        )
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_subject_input")
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Message") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_message_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (fullName.isBlank() || subject.isBlank() || message.isBlank()) {
                                        onShowMessage("Please fill Full Name, Subject, and Message first.")
                                        return@OutlinedButton
                                    }
                                    scope.launch {
                                        val data = InquiryCardData(
                                            masjidName = contact.masjidName,
                                            organisationName = org.organisationName,
                                            fullName = fullName,
                                            mobileNumber = mobileNumber,
                                            emailAddress = email,
                                            subject = subject,
                                            message = message,
                                            recipientLabel = selectedRecipient,
                                            contactDisplay = contact.whatsappNumber.ifBlank { contact.phone }
                                        )
                                        val (bmp, uri) = withContext(Dispatchers.IO) {
                                            val b = InquiryCardGenerator.renderInquiryCardBitmap(context, data)
                                            val u = InquiryCardGenerator.generateAndSaveInquiryCard(context, data)
                                            b to u
                                        }
                                        generatedCardPreview = bmp
                                        generatedCardUri = uri
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("share_inquiry_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Inquiry")
                            }

                            Button(
                                onClick = {
                                    if (fullName.isBlank() || mobileNumber.trim().length < 5 || email.isBlank() || subject.isBlank() || message.isBlank()) {
                                        onShowMessage("Please complete all inquiry fields before sending.")
                                        return@Button
                                    }
                                    showRecipientDialog = true
                                },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("send_inquiry_button")
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Send Inquiry")
                                }
                            }
                        }
                    }
                }
            }

            // 4. User's Submitted Inquiries
            if (myInquiries.isNotEmpty()) {
                item {
                    SectionHeaderRow(title = "Your Submitted Inquiries", subtitle = "Live status from Masjid Admin")
                }
                items(myInquiries, key = { it.id }) { inquiry ->
                    InquiryStatusCard(inquiry = inquiry)
                }
            }
        }
    }

    // Recipient Selection Dialog
    if (showRecipientDialog) {
        val roles = listOf("Maulana", "Mouzene", "Trust Member")
        AlertDialog(
            onDismissRequest = { showRecipientDialog = false },
            title = { Text("Select Recipient") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Choose who should receive your inquiry in the Masjid Admin Portal:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    roles.forEach { role ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedRecipient = role }
                                .padding(vertical = 6.dp)
                        ) {
                            RadioButton(selected = selectedRecipient == role, onClick = { selectedRecipient = role })
                            Text(text = role, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRecipientDialog = false
                        isSubmitting = true
                        scope.launch {
                            val result = viewModel.submitInquiry(
                                fullName = fullName,
                                mobileNumber = mobileNumber,
                                email = email,
                                subject = subject,
                                message = message,
                                recipientRole = selectedRecipient
                            )
                            isSubmitting = false
                            result.onSuccess {
                                subject = ""
                                message = ""
                                onShowMessage("Inquiry submitted to $selectedRecipient successfully.")
                            }.onFailure { err ->
                                onShowMessage(err.localizedMessage ?: "Failed to submit inquiry.")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecipientDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Preview & Share Generated Official Inquiry Card Dialog
    val previewBmp = generatedCardPreview
    val previewUri = generatedCardUri
    if (previewBmp != null && previewUri != null) {
        AlertDialog(
            onDismissRequest = {
                generatedCardPreview = null
                generatedCardUri = null
            },
            title = { Text("Official Inquiry Card") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "Generated Masjid Inquiry Card",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = "Share this inquiry card via WhatsApp or Android Sharesheet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, previewUri)
                            putExtra(Intent.EXTRA_TEXT, "Assalamu Alaikum — Inquiry for ${contact.masjidName}")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Inquiry Card"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Image")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    generatedCardPreview = null
                    generatedCardUri = null
                }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ContactDetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

@Composable
private fun InquiryStatusCard(inquiry: Inquiry) {
    val badgeColor = when (inquiry.status) {
        "resolved" -> EmeraldContainer
        "in_progress" -> GoldContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    MasjidSectionCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = inquiry.subject,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = RoundedCornerShape(50), color = badgeColor) {
                    Text(
                        text = inquiry.status.replace("_", " ").uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "To: ${inquiry.recipientRole}",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldPrimary
            )
            Text(
                text = inquiry.message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
