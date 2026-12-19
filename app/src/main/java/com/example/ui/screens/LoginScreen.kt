package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.security.FormatUtils
import com.example.ui.components.ConnectivityPill
import com.example.ui.components.DeveloperInfoCard
import com.example.ui.components.RaayLogoAvatar
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DarkGreenDeep
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.NegativeRedContainer
import com.example.ui.theme.SoftGreenContainer
import com.example.ui.theme.SoftOliveSurface
import com.example.ui.viewmodel.EqubUiState
import kotlinx.coroutines.delay

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
fun LoginScreen(
    uiState: EqubUiState,
    onAdminLogin: (String) -> Unit,
    onBiometricAdminLogin: () -> Unit,
    onMemberLogin: (memberId: String, phone: String) -> Unit,
    onRefreshAutoTime: () -> Unit,
    onClearError: () -> Unit,
    onRebindDevice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshAutoTime()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var selectedRole by remember { mutableIntStateOf(0) } // 0 = Admin, 1 = Member
    var adminPin by remember { mutableStateOf("") }
    var memberIdInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var biometricMessage by remember { mutableStateOf<String?>(null) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val biometricStatus = remember(context) {
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
    }
    val canUseBiometric = biometricStatus == BiometricManager.BIOMETRIC_SUCCESS
    val biometricReadyForAdmin = uiState.settings.hasUnlockedWithPinOnce &&
        uiState.settings.biometricEnabled &&
        canUseBiometric

    val launchFingerprintPrompt = remember(context, onBiometricAdminLogin) {
        {
            val activity = context.findFragmentActivity()
            if (activity != null) {
                val executor = ContextCompat.getMainExecutor(context)
                val callback = object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        biometricMessage = null
                        onBiometricAdminLogin()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                            errorCode != BiometricPrompt.ERROR_USER_CANCELED
                        ) {
                            biometricMessage = "ብዓሸራ ምእታው ኣይተሳኽዐን። ብPIN ክትኣትዉ ትኽእሉ።"
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        biometricMessage = "ዓሸራ ኣይተሰማምዐን፡ ደጊምኩም ፈትኑ።"
                    }
                }
                val prompt = BiometricPrompt(activity, executor, callback)
                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("ራኣይ ዕቁብ — ብዓሸራ እቶ")
                    .setSubtitle("ናይ ኣመሓዳሪ መዝገብ ንምኽፋት ዓሸራኹም የንብሩ")
                    .setNegativeButtonText("ብPIN እቶ")
                    .build()
                prompt.authenticate(promptInfo)
            }
        }
    }

    var hasAutoPromptedBiometric by remember { mutableStateOf(false) }
    val autoTimeBlockedForPrompt = uiState.settings.autoTimeCheckEnabled && !uiState.isAutoTimeEnabled
    LaunchedEffect(
        selectedRole,
        biometricReadyForAdmin,
        autoTimeBlockedForPrompt,
        uiState.settings.isDeviceBindingValid
    ) {
        if (selectedRole == 0 &&
            biometricReadyForAdmin &&
            !autoTimeBlockedForPrompt &&
            uiState.settings.isDeviceBindingValid &&
            !hasAutoPromptedBiometric
        ) {
            hasAutoPromptedBiometric = true
            launchFingerprintPrompt()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SoftGreenContainer.copy(alpha = 0.7f),
                        CreamBackground,
                        CreamBackground
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = GoldContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "ውሕስነት",
                            tint = DarkGreenDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "180 መዓልታዊ ዕቁብ",
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkGreenDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                ConnectivityPill(isOnline = uiState.isOnline)
            }

            Spacer(modifier = Modifier.height(4.dp))

            RaayLogoAvatar(size = 112.dp)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ራኣይ ዕቁብ",
                    style = MaterialTheme.typography.displaySmall,
                    color = DarkGreenPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ምምሕዳር ዕቁብን መዝገብ ክፍሊትን",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = SoftOliveSurface,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CardOutline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "ናይ ኢትዮጵያ ዓውደ ኣዋርሕ",
                            tint = DarkGreenPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = FormatUtils.formatTimestamp(nowMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkGreenDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Role Switcher
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_role_selector")
            ) {
                SegmentedButton(
                    selected = selectedRole == 0,
                    onClick = {
                        selectedRole = 0
                        onClearError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("role_admin_tab")
                ) {
                    Text("ኣመሓዳሪ", fontWeight = FontWeight.SemiBold)
                }
                SegmentedButton(
                    selected = selectedRole == 1,
                    onClick = {
                        selectedRole = 1
                        onClearError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("role_member_tab")
                ) {
                    Text("ተሳታፊ / ዓሚል", fontWeight = FontWeight.SemiBold)
                }
            }

            // Device binding warning if tampered
            AnimatedVisibility(visible = !uiState.settings.isDeviceBindingValid) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NegativeRedContainer),
                    border = BorderStroke(1.dp, NegativeRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = NegativeRed)
                            Text(
                                text = "ዘይተፈቕደ መሳርሒ (Device Binding)",
                                color = NegativeRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "እዚ መዝገብ ምስዚ ስልኪ ኣይተኣሳሰረን። ብዘይፍቓድ ዝተቐድሐ ክፋል ከይሰርሕ ተዓፅዩ ኣሎ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        OutlinedButton(onClick = onRebindDevice) {
                            Text("መሳርሒ ኣሐድስ")
                        }
                    }
                }
            }

            // Automatic Date & Time warning for Admin role
            val autoTimeBlocked = selectedRole == 0 &&
                uiState.settings.autoTimeCheckEnabled &&
                !uiState.isAutoTimeEnabled

            AnimatedVisibility(visible = autoTimeBlocked) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NegativeRedContainer),
                    border = BorderStroke(1.dp, NegativeRed.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = NegativeRed)
                            Text(
                                text = "ኣውቶማቲክ ሰዓትን ዕለትን ኣይተኸፈተን",
                                color = NegativeRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "ኣመሓዳሪ ንምእታው ኣብ ናይ ስልኪ Settings > Date & Time 'Automatic date & time' ወልዑ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_DATE_SETTINGS))
                                }
                            },
                            modifier = Modifier.testTag("open_date_settings_button")
                        ) {
                            Text("ናብ Date & Time Settings ኪድ")
                        }
                    }
                }
            }

            // Error banner
            AnimatedVisibility(visible = !uiState.loginError.isNullOrBlank()) {
                Surface(
                    color = NegativeRedContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NegativeRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.loginError.orEmpty(),
                        color = NegativeRed,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (selectedRole == 0) {
                // Admin PIN Login Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = DarkGreenPrimary
                            )
                            Text(
                                text = "4 ኣሃዛት PIN ኣመሓዳሪ የእትዉ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // 4 PIN Dots Indicator
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            repeat(4) { index ->
                                val filled = index < adminPin.length
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (filled) DarkGreenPrimary else Color.Transparent
                                        )
                                        .border(
                                            width = 2.dp,
                                            color = if (filled) DarkGreenPrimary else CardOutline,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }

                        // Outdoor-friendly Numeric PIN Pad
                        PinKeypad(
                            onDigit = { digit ->
                                onClearError()
                                if (adminPin.length < 4) {
                                    val next = adminPin + digit
                                    adminPin = next
                                    if (next.length == 4) {
                                        onAdminLogin(next)
                                    }
                                }
                            },
                            onBackspace = {
                                onClearError()
                                if (adminPin.isNotEmpty()) {
                                    adminPin = adminPin.dropLast(1)
                                }
                            },
                            onClear = {
                                onClearError()
                                adminPin = ""
                            }
                        )

                        Button(
                            onClick = { onAdminLogin(adminPin) },
                            enabled = adminPin.length == 4 && !uiState.isLoggingIn && !autoTimeBlocked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("admin_login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary)
                        ) {
                            if (uiState.isLoggingIn) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "ከም ኣመሓዳሪ እቶ",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (biometricReadyForAdmin) {
                            OutlinedButton(
                                onClick = {
                                    onClearError()
                                    biometricMessage = null
                                    launchFingerprintPrompt()
                                },
                                enabled = !uiState.isLoggingIn && !autoTimeBlocked && uiState.settings.isDeviceBindingValid,
                                border = BorderStroke(1.5.dp, DarkGreenPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("fingerprint_login_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = "ብዓሸራ እቶ",
                                    tint = DarkGreenPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "ብዓሸራ (Fingerprint) እቶ",
                                    color = DarkGreenPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (!uiState.settings.hasUnlockedWithPinOnce && canUseBiometric) {
                            Text(
                                text = "መጀመርያ PIN ምስ ኣእተኹም ቀፂሉ ብዓሸራ (Fingerprint) ክትኣትዉ ትኽእሉ።",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (!biometricMessage.isNullOrBlank()) {
                            Text(
                                text = biometricMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = NegativeRed,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                // Member Read-Only Login Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "ናይ ባዕልኹም መዝገብ ርኣዩ (ንባብ ጥራይ)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "መፍለይ ቁፅርኹምን ስልክኹምን ብምእታው ዝተኣከበ ብር፣ ዝወሰድኩምዎን Balanceን ክትርእዩ ትኽእሉ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = memberIdInput,
                            onValueChange = {
                                memberIdInput = it.uppercase()
                                onClearError()
                            },
                            label = { Text("መፍለይ ቁፅሪ (Member ID)") },
                            placeholder = { Text("ንኣብነት፡ RQ-01") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("member_login_id_input")
                        )

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = {
                                phoneInput = it
                                onClearError()
                            },
                            label = { Text("ስልኪ (Phone)") },
                            placeholder = { Text("09...") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onMemberLogin(memberIdInput, phoneInput) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("member_login_phone_input")
                        )

                        Button(
                            onClick = { onMemberLogin(memberIdInput, phoneInput) },
                            enabled = !uiState.isLoggingIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("member_login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary)
                        ) {
                            if (uiState.isLoggingIn) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "መዝገበይ ክፈት",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            DeveloperInfoCard()

            if (uiState.settings.deviceId.isNotBlank()) {
                Text(
                    text = "መፍለይ መሳርሒ፡ ${uiState.settings.deviceId.take(8).uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PinKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { digit ->
                    OutlinedButton(
                        onClick = { onDigit(digit) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("pin_key_$digit")
                    ) {
                        Text(
                            text = digit,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TextButton(
                onClick = onClear,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("pin_key_clear")
            ) {
                Text("ኣፅሪ", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = { onDigit("0") },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("pin_key_0")
            ) {
                Text(
                    text = "0",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            OutlinedButton(
                onClick = onBackspace,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardOutline),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("pin_key_backspace")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "ደምስስ"
                )
            }
        }
    }
}
