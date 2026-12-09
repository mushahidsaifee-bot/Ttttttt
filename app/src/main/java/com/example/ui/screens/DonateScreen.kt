package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DonationSettings
import com.example.data.model.UiState
import com.example.ui.components.EmeraldGradientCard
import com.example.ui.components.MasjidSectionCard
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
import com.example.util.QrCodeGenerator

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DonateScreen(
    viewModel: MasjidViewModel,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val settingsState by viewModel.donationSettingsState.collectAsStateWithLifecycle()
    val settings = (settingsState as? UiState.Success)?.data ?: DonationSettings()

    var amountText by remember { mutableStateOf("500") }
    var selectedPurpose by remember(settings.purposes) {
        mutableStateOf(settings.purposes.firstOrNull() ?: "General donations")
    }
    var showConfirmationInfoDialog by remember { mutableStateOf(false) }
    var lastLaunchedAppName by remember { mutableStateOf("UPI App") }

    LaunchedEffect(settings.purposes) {
        if (selectedPurpose !in settings.purposes && settings.purposes.isNotEmpty()) {
            selectedPurpose = settings.purposes.first()
        }
    }

    val upiUriString = remember(settings.upiId, settings.payeeName, amountText, selectedPurpose) {
        QrCodeGenerator.buildUpiUri(
            upiId = settings.upiId,
            payeeName = settings.payeeName,
            amount = amountText,
            purpose = selectedPurpose
        )
    }

    val qrBitmap = remember(upiUriString) {
        QrCodeGenerator.generateQrBitmap(upiUriString, 540)
    }

    fun launchUpiPayment(targetPackage: String?, label: String) {
        val uri = Uri.parse(upiUriString)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
        }
        val started = runCatching {
            if (targetPackage.isNullOrBlank()) {
                context.startActivity(Intent.createChooser(intent, "Pay with UPI"))
            } else {
                context.startActivity(intent)
            }
            true
        }.getOrElse {
            // Fallback to generic UPI chooser if specific app is not installed
            runCatching {
                val fallback = Intent(Intent.ACTION_VIEW, uri)
                context.startActivity(Intent.createChooser(fallback, "Pay with UPI"))
                true
            }.getOrDefault(false)
        }

        if (started) {
            lastLaunchedAppName = label
            showConfirmationInfoDialog = true
        } else {
            onShowMessage("No UPI app detected on this device. You can copy the UPI ID or scan the QR code.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground)
            .islamicGeometricPattern(tint = RichGold.copy(alpha = 0.05f)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EmeraldGradientCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolunteerActivism,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(36.dp)
                    )
                    Column {
                        Text(
                            text = "Masjid Donations",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sadaqah & Masjid Support • ${settings.payeeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGold
                        )
                    }
                }
            }
        }

        // Amount & Purpose Card
        item {
            MasjidSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "1. Select Purpose & Amount",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        settings.purposes.forEach { purpose ->
                            FilterChip(
                                selected = selectedPurpose == purpose,
                                onClick = { selectedPurpose = purpose },
                                label = { Text(purpose) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() || it == '.' }) {
                                amountText = input.take(8)
                            }
                        },
                        label = { Text("Donation Amount (INR)") },
                        prefix = { Text("₹ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("donation_amount_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("100", "500", "1000", "2500").forEach { preset ->
                            OutlinedButton(
                                onClick = { amountText = preset },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Text("₹$preset", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // UPI ID + QR Code Card
        item {
            MasjidSectionCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Scan QR or Copy UPI ID",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldContainer,
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Official UPI ID", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(
                                    text = settings.upiId,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Masjid UPI ID", settings.upiId))
                                    onShowMessage("UPI ID copied: ${settings.upiId}")
                                },
                                modifier = Modifier.testTag("copy_upi_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UPI ID", tint = EmeraldPrimary)
                            }
                        }
                    }

                    if (qrBitmap != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(2.dp, RichGold),
                            shadowElevation = 3.dp
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "UPI Donation QR Code",
                                modifier = Modifier
                                    .size(210.dp)
                                    .padding(12.dp)
                            )
                        }
                    } else {
                        Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(120.dp), tint = EmeraldPrimary)
                    }
                }
            }
        }

        // Payment App Buttons
        item {
            MasjidSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. Pay via UPI App",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { launchUpiPayment("com.google.android.apps.nbu.paisa.user", "Google Pay") },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pay_gpay_button")
                    ) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pay with Google Pay")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launchUpiPayment("com.phonepe.app", "PhonePe") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("PhonePe")
                        }
                        OutlinedButton(
                            onClick = { launchUpiPayment(null, "UPI App") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Other UPI Apps")
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = DeepForestGreen, modifier = Modifier.size(18.dp))
                            Text(
                                text = settings.instructions,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmationInfoDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmationInfoDialog = false },
            title = { Text("Donation Information") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "$lastLaunchedAppName was opened for your donation request.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "UPI ID: ${settings.upiId}\nPurpose: $selectedPurpose\nAmount: ${if (amountText.isBlank()) "Custom" else "₹$amountText"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Note: Payment status is confirmed exclusively inside your UPI app and bank statement. This app does not auto-verify external UPI settlements.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepForestGreen
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showConfirmationInfoDialog = false }) {
                    Text("Understood")
                }
            }
        )
    }
}
