package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.repository.LocalBackupEntry
import com.example.data.repository.SavedExportResult
import com.example.security.FormatUtils
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenDeep
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.SoftGreenContainer
import com.example.ui.theme.SoftOliveSurface

@Composable
fun ExportSuccessDialog(
    result: SavedExportResult,
    onShare: () -> Unit,
    onSaveAs: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = DarkGreenPrimary
                )
                Text(
                    text = if (result.savedToDownloads) {
                        "ፋይል ብዓወት ወሪዱ ኣሎ"
                    } else {
                        "ፋይል ተዳልዩ ኣሎ"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = SoftGreenContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = result.fileName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreenDeep
                        )
                        Text(
                            text = if (result.savedToDownloads) {
                                "ቦታ፡ ${result.locationLabel} (ኣብ My Files > Downloads ይርከብ)"
                            } else {
                                "ብስደድ (Share) ወይ Save As ኣብ ስልክኹም ኣቐምጥዎ።"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = DarkGreenDeep
                        )
                    }
                }

                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_dialog_share_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("ስደድ / ክፈት (Share)")
                }

                OutlinedButton(
                    onClick = onSaveAs,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_dialog_save_as_button")
                ) {
                    Icon(Icons.Default.SaveAs, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("ካልእ ቦታ ኣቐምጥ (Save As)")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("እሺ / ዕፀው", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun RestoreBackupDialog(
    backups: List<LocalBackupEntry>,
    onSelectLocalBackup: (LocalBackupEntry) -> Unit,
    onBrowseDeviceFile: () -> Unit,
    onRestoreFromJsonText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showPasteBox by remember { mutableStateOf(false) }
    var pastedJson by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Backup መልስ (Import JSON)",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ቅድሚ ሕዚ ዝተዓቀቡ Backup መረፁ ወይ ካብ ስልክኹም JSON ፋይል ኣምፅኡ፡",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onBrowseDeviceFile,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("restore_browse_file_button")
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("ካብ ስልኪ ፋይል ምረፅ")
                }

                if (backups.isNotEmpty()) {
                    Text(
                        text = "ኣብ ስልኪ ዝተረኸቡ Backup (${backups.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreenPrimary
                    )

                    backups.take(8).forEach { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLocalBackup(entry) },
                            colors = CardDefaults.cardColors(containerColor = SoftOliveSurface),
                            border = BorderStroke(1.dp, CardOutline),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = DarkGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.fileName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.sourceLabel} • ${FormatUtils.formatTimestamp(entry.modifiedMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = SoftOliveSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ቅድሚ ሕዚ ብ'JSON ኣውፅእ' ዝተዓቀበ ፋይል ገና የለን።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showPasteBox = !showPasteBox },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (showPasteBox) "JSON ፅሑፍ ሕባእ" else "JSON ፅሑፍ ብምልጣፍ መልስ")
                }

                if (showPasteBox) {
                    OutlinedTextField(
                        value = pastedJson,
                        onValueChange = {
                            pastedJson = it
                            pasteError = null
                        },
                        label = { Text("JSON ፅሑፍ ኣብዚ ኣልግቡ") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pasteError != null) {
                        Text(
                            text = pasteError!!,
                            color = NegativeRed,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(
                        onClick = {
                            if (pastedJson.isBlank()) {
                                pasteError = "በጃኹም ናይ Backup JSON ፅሑፍ የእትዉ።"
                            } else {
                                onRestoreFromJsonText(pastedJson)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("ካብዚ JSON መልስ")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("ስረዝ")
            }
        }
    )
}
