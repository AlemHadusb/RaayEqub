package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.security.FormatUtils
import com.example.ui.components.ConnectivityPill
import com.example.ui.components.DeveloperInfoCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.NegativeRed
import com.example.ui.viewmodel.EqubUiState

@Composable
fun SettingsScreen(
    uiState: EqubUiState,
    onOpenQuickPayment: () -> Unit,
    onSaveWebAppUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onDownloadMemberMiniApp: (String) -> Unit,
    onShareMemberMiniApp: (String) -> Unit,
    onExportJsonBackup: () -> Unit,
    onExportCsvBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onToggleAutoTimeCheck: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onChangePin: (currentPin: String, newPin: String, onDone: (Boolean) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var urlInput by remember(uiState.settings.webAppUrl) { mutableStateOf(uiState.settings.webAppUrl) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showAppsScriptGuide by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "ተወሳኺን Syncን",
                        subtitle = "ምምስሳል Google Sheet፣ Backup፣ ደሕንነት",
                        modifier = Modifier.weight(1f)
                    )
                    ConnectivityPill(isOnline = uiState.isOnline)
                }
            }

            // Quick Payment Card moved from Bottom Navigation
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenQuickPayment)
                        .testTag("settings_quick_payment_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, DarkGreenPrimary.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = com.example.ui.theme.SoftGreenContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddCard,
                                    contentDescription = null,
                                    tint = DarkGreenPrimary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "ክፍሊት (ቅልጡፍ ክፍሊት)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreenPrimary
                                )
                                Text(
                                    text = "መዓልታዊ ክፍሊት ኣባላት (1–180) ብቅልጡፍ መዝግቡ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "ክፍሊት ክፈት",
                            tint = DarkGreenPrimary
                        )
                    }
                }
            }

            // Google Sheet Sync Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Google Apps Script Web App Sync",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "መወዳእታ ዝተመሳሰለሉ እዋን፡ ${FormatUtils.formatTimestamp(uiState.settings.lastSyncTimestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            label = { Text("Google Apps Script Web App URL") },
                            placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("web_app_url_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSaveWebAppUrl(urlInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_url_button")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("URL ዓቅብ")
                            }

                            Button(
                                onClick = {
                                    if (urlInput.trim() != uiState.settings.webAppUrl) {
                                        onSaveWebAppUrl(urlInput)
                                    }
                                    onSyncNow()
                                },
                                enabled = uiState.isOnline && !uiState.isSyncing && urlInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("sync_now_button")
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("ምስ Google Sheet ኣመሳስል")
                                }
                            }
                        }

                        TextButton(
                            onClick = { showAppsScriptGuide = true },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("ናይ Google Apps Script ኮድ ርአ")
                        }
                    }
                }
            }

            // Member Mini App Download & Share Card (enabled once URL is filled)
            item {
                val effectiveUrl = urlInput.trim().ifBlank { uiState.settings.webAppUrl.trim() }
                val hasValidUrl = effectiveUrl.startsWith("https://") || effectiveUrl.startsWith("http://")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = DarkGreenPrimary
                            )
                            Text(
                                text = "ናይ ተሳታፊ (ዓሚል) ሚኒ ኣፕ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "URL ምስተመልአ እዚ ዋና ኣፕሊከሽን URL ዝተዓሸጎ ናይ ተሳታፊ ሚኒ ኣፕ (Read-Only) የዳሉ። ተሳተፍቲ ኣብ ስልኮም ከፊቶም ናይ ባዕሎም መዝገብ ጥራይ ይርእዩ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!hasValidUrl) {
                            Text(
                                text = "መጀመርያ ላዕሊ ዘሎ Google Apps Script URL ምስ መላእኹም ሚኒ ኣፕ ምውራድ ይኽፈት።",
                                style = MaterialTheme.typography.bodySmall,
                                color = NegativeRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (effectiveUrl != uiState.settings.webAppUrl) {
                                        onSaveWebAppUrl(effectiveUrl)
                                    }
                                    onDownloadMemberMiniApp(effectiveUrl)
                                },
                                enabled = hasValidUrl,
                                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("download_member_mini_app_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("ሚኒ ኣፕ ኣውርድ")
                            }

                            OutlinedButton(
                                onClick = {
                                    if (effectiveUrl != uiState.settings.webAppUrl) {
                                        onSaveWebAppUrl(effectiveUrl)
                                    }
                                    onShareMemberMiniApp(effectiveUrl)
                                },
                                enabled = hasValidUrl,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("share_member_mini_app_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("ንተሳታፊ ስደድ")
                            }
                        }
                    }
                }
            }

            // Backup & Restore Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Backup ምውፃእን ምምላስን",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ሙሉእ መዝገብ ኣብ ስልኪ ብJSON ወይ CSV/Excel ዓቅቡ ወይ ዝነበረ Backup መልሱ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExportJsonBackup,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_json_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("JSON ኣውፅእ")
                            }

                            OutlinedButton(
                                onClick = onExportCsvBackup,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_export_csv_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("CSV ኣውፅእ")
                            }
                        }

                        Button(
                            onClick = onImportJsonBackup,
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("import_json_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Backup መልስ (Import JSON)")
                        }
                    }
                }
            }

            // Security & Device Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = DarkGreenPrimary)
                            Text(
                                text = "ውሕስነትን ምርግጋፅ መሳርሒን",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ኣውቶማቲክ ሰዓትን ዕለትን ኣረጋግፅ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (uiState.isAutoTimeEnabled) {
                                        "ስልኪ ኣውቶማቲክ ሰዓት ወሊዑ ኣሎ (ቅኑዕ)"
                                    } else {
                                        "መጠንቀቕታ፡ ኣውቶማቲክ ሰዓት ስልኪ ኣይተኸፈተን"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.isAutoTimeEnabled) DarkGreenPrimary else NegativeRed
                                )
                            }
                            Switch(
                                checked = uiState.settings.autoTimeCheckEnabled,
                                onCheckedChange = onToggleAutoTimeCheck,
                                modifier = Modifier.testTag("auto_time_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = DarkGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "ብዓሸራ (Fingerprint) ምእታው",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "ድሕሪ PIN ምእታው ብዓሸራ ብቅልጡፍ ክትኣትዉ የኽእል",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.settings.biometricEnabled,
                                onCheckedChange = onToggleBiometric,
                                modifier = Modifier.testTag("biometric_switch")
                            )
                        }

                        Text(
                            text = "መፍለይ መሳርሒ (Device ID)፡ ${uiState.settings.deviceId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "ን5 ደቒቓ እንተዘይተንቀሳቐሱ ኣመሓዳሪ ብኣውቶማቲክ ይዕፆ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = { showChangePinDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("change_pin_button")
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("PIN ኣመሓዳሪ ቀይር")
                        }

                        Button(
                            onClick = onLogout,
                            colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("ካብ ኣመሓዳሪ ውፃእ / ዓፁ")
                        }
                    }
                }
            }

            item {
                DeveloperInfoCard()
            }
        }
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onDismiss = { showChangePinDialog = false },
            onSubmit = { oldPin, newPin ->
                onChangePin(oldPin, newPin) { success ->
                    if (success) showChangePinDialog = false
                }
            }
        )
    }

    if (showAppsScriptGuide) {
        AppsScriptGuideDialog(
            onDismiss = { showAppsScriptGuide = false },
            onCopied = { onShowMessage("ናይ Google Apps Script ኮድ ተቐዲሑ ኣሎ።") }
        )
    }
}

@Composable
private fun ChangePinDialog(
    onDismiss: () -> Unit,
    onSubmit: (currentPin: String, newPin: String) -> Unit
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("4 ኣሃዛት PIN ቀይር", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { if (it.length <= 4) currentPin = it.filter { c -> c.isDigit() } },
                    label = { Text("ዘሎ PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it.filter { c -> c.isDigit() } },
                    label = { Text("ሓድሽ PIN (4 ኣሃዛት)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4) confirmPin = it.filter { c -> c.isDigit() } },
                    label = { Text("ሓድሽ PIN ኣረጋግፅ") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (localError != null) {
                    Text(localError!!, color = NegativeRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        currentPin.length != 4 -> localError = "ዘሎ 4 ኣሃዝ PIN የእትዉ።"
                        newPin.length != 4 -> localError = "ሓድሽ PIN 4 ኣሃዛት ክኸውን ኣለዎ።"
                        newPin != confirmPin -> localError = "ሓድሽ PIN ኣይተሰማምዐን።"
                        else -> onSubmit(currentPin, newPin)
                    }
                }
            ) {
                Text("ቀይር")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ስረዝ")
            }
        }
    )
}

@Composable
private fun AppsScriptGuideDialog(
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val scriptSnippet = remember {
        """
        function doGet(e) {
          var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];
          var rows = sheet.getDataRange().getValues();
          var members = [];
          for (var i = 1; i < rows.length; i++) {
            var r = rows[i];
            if (!r[1]) continue;
            members.push({
              serial: Number(r[0]),
              memberId: String(r[1]),
              name: String(r[2]),
              phone: String(r[3]),
              dailyRate: Number(r[4]) || 0,
              taken: Number(r[6]) || 0,
              serviceFee: Number(r[7]) || 0,
              days: r[9] ? JSON.parse(r[9]) : {},
              updatedAt: Number(r[10]) || 0,
              dayTimestamps: r[11] ? JSON.parse(r[11]) : {}
            });
          }
          return ContentService.createTextOutput(JSON.stringify({ members: members }))
            .setMimeType(ContentService.MimeType.JSON);
        }

        function doPost(e) {
          var data = JSON.parse(e.postData.contents);
          var sheet = SpreadsheetApp.getActiveSpreadsheet().getSheets()[0];
          sheet.clearContents();
          sheet.appendRow(["Serial","MemberID","Name","Phone","DailyRate","Collected","Taken","ServiceFee","Balance","DaysJSON","UpdatedAt","DayTimestampsJSON"]);
          (data.members || []).forEach(function(m) {
            sheet.appendRow([m.serial, m.memberId, m.name, m.phone, m.dailyRate, m.collected, m.taken, m.serviceFee, m.balance, JSON.stringify(m.days || {}), m.updatedAt, JSON.stringify(m.dayTimestamps || {})]);
          });
          return ContentService.createTextOutput(JSON.stringify({ status: "ok" }))
            .setMimeType(ContentService.MimeType.JSON);
        }
        """.trimIndent()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Google Apps Script Web App ኮድ", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ነዚ ኮድ ኣብ Google Sheet > Extensions > Apps Script ኣእቲኹም Deploy > Web App (Anyone) ግበሩ፡",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = scriptSnippet,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(scriptSnippet))
                    onCopied()
                    onDismiss()
                }
            ) {
                Text("ኮድ ቅዳሕ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ዕፀው")
            }
        }
    )
}
