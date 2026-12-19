package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.fragment.app.FragmentActivity
import java.io.File
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.FileExportImportHelper
import com.example.data.repository.LocalBackupEntry
import com.example.data.repository.MemberMiniAppGenerator
import com.example.data.repository.SavedExportResult
import com.example.ui.components.ExportSuccessDialog
import com.example.ui.components.MemberFormDialog
import com.example.ui.components.RestoreBackupDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MemberProfileScreen
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.QuickPaymentScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.RaayEqubTheme
import com.example.ui.viewmodel.AuthSession
import com.example.ui.viewmodel.EqubViewModel
import com.example.ui.viewmodel.MainTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RaayEqubTheme {
                RaayEqubApp()
            }
        }
    }
}

private data class NavItemSpec(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val adminNavItems = listOf(
    NavItemSpec(MainTab.DASHBOARD, "ቀንዲ ገፅ", Icons.Filled.Home, Icons.Outlined.Home, "nav_dashboard"),
    NavItemSpec(MainTab.MEMBERS, "ኣባላት", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_members"),
    NavItemSpec(MainTab.REPORT, "ሪፖርት", Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_report"),
    NavItemSpec(MainTab.SETTINGS, "ተወሳኺ", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun RaayEqubApp(
    viewModel: EqubViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allMembers by viewModel.allMembers.collectAsStateWithLifecycle()
    val filteredMembers by viewModel.filteredMembers.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    var showIntroSplash by rememberSaveable { mutableStateOf(true) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var suggestedSerial by remember { mutableStateOf(1) }
    var suggestedMemberId by remember { mutableStateOf("RQ-01") }

    val openAddMemberDialog = {
        viewModel.getSuggestedNextSerialAndId { serial, mId ->
            suggestedSerial = serial
            suggestedMemberId = mId
            showAddMemberDialog = true
        }
    }

    var latestExportResult by remember { mutableStateOf<SavedExportResult?>(null) }
    var pendingSaveAsCachePath by rememberSaveable { mutableStateOf("") }
    var showRestoreBackupDialog by remember { mutableStateOf(false) }
    var localBackups by remember { mutableStateOf<List<LocalBackupEntry>>(emptyList()) }

    val handleSaveAsUriResult: (Uri?, String) -> Unit = { uri, successMsg ->
        val cachePath = pendingSaveAsCachePath
        if (uri != null && cachePath.isNotBlank()) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val content = File(cachePath).readText(Charsets.UTF_8)
                        FileExportImportHelper.writeTextToUri(context, uri, content)
                    }.getOrDefault(false)
                }
                viewModel.showMessage(
                    if (ok) successMsg else "ፋይል ምዕቃብ ኣይተኻእለን።"
                )
            }
        }
    }

    // Optional SAF "Save As" Launchers (always wrapped in try/catch when invoked)
    val saveAsCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        handleSaveAsUriResult(uri, "CSV / Excel ፋይል ብዓወት ተዓቂቡ ኣሎ።")
    }

    val saveAsJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        handleSaveAsUriResult(uri, "JSON Backup ብዓወት ተዓቂቡ ኣሎ።")
    }

    val saveAsHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
        handleSaveAsUriResult(uri, "ናይ ተሳታፊ ሚኒ ኣፕ ብዓወት ተዓቂቡ ኣሎ።")
    }

    val handleImportedUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    FileExportImportHelper.readTextFromUri(context, uri)
                }
                if (content != null) {
                    showRestoreBackupDialog = false
                    viewModel.importJsonBackup(content)
                } else {
                    viewModel.showMessage("ፋይል ምንባብ ኣይተኻእለን።")
                }
            }
        }
    }

    val importOpenDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? -> handleImportedUri(uri) }

    val importGetContentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> handleImportedUri(uri) }

    val exportCsvSafely = {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = viewModel.generateCsvContent()
                    val fileName = "raay_equb_report_${System.currentTimeMillis()}.csv"
                    FileExportImportHelper.saveExportFile(
                        context = context,
                        fileName = fileName,
                        mimeType = "text/csv",
                        content = csv
                    )
                }.getOrNull()
            }
            if (result != null) {
                pendingSaveAsCachePath = result.cacheFile.absolutePath
                latestExportResult = result
            } else {
                viewModel.showMessage("CSV ምድላው ኣይተኻእለን።")
            }
        }
    }

    val exportJsonSafely = {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = viewModel.generateJsonContent()
                    val fileName = "raay_equb_backup_${System.currentTimeMillis()}.json"
                    FileExportImportHelper.saveExportFile(
                        context = context,
                        fileName = fileName,
                        mimeType = "application/json",
                        content = json,
                        alsoSaveInternalBackup = true
                    )
                }.getOrNull()
            }
            if (result != null) {
                pendingSaveAsCachePath = result.cacheFile.absolutePath
                latestExportResult = result
            } else {
                viewModel.showMessage("JSON Backup ምድላው ኣይተኻእለን።")
            }
        }
    }

    val exportMiniAppSafely: (String) -> Unit = { targetUrl ->
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val logoUri = MemberMiniAppGenerator.loadLogoDataUri(context)
                    val html = MemberMiniAppGenerator.generateHtml(targetUrl, logoUri)
                    FileExportImportHelper.saveExportFile(
                        context = context,
                        fileName = "raay_equb_member_mini.html",
                        mimeType = "text/html",
                        content = html
                    )
                }.getOrNull()
            }
            if (result != null) {
                pendingSaveAsCachePath = result.cacheFile.absolutePath
                latestExportResult = result
            } else {
                viewModel.showMessage("ሚኒ ኣፕ ምውራድ ኣይተኻእለን።")
            }
        }
    }

    val openRestoreDialogSafely = {
        scope.launch {
            localBackups = withContext(Dispatchers.IO) {
                FileExportImportHelper.listLocalBackups(context)
            }
            showRestoreBackupDialog = true
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Crossfade(
        targetState = showIntroSplash,
        animationSpec = tween(durationMillis = 420),
        label = "splash_to_app_crossfade"
    ) { showingSplash ->
        if (showingSplash) {
            SplashIntroScreen(
                onFinished = { showIntroSplash = false }
            )
        } else if (!uiState.isInitialized) {
            Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0)) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DarkGreenPrimary)
                }
            }
        } else {
            Crossfade(
                targetState = uiState.session,
                animationSpec = tween(durationMillis = 320),
                label = "session_crossfade"
            ) { session ->
    when (session) {
        is AuthSession.LoggedOut -> {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                LoginScreen(
                    uiState = uiState,
                    onAdminLogin = viewModel::loginAdmin,
                    onBiometricAdminLogin = viewModel::loginAdminWithBiometric,
                    onMemberLogin = viewModel::loginMember,
                    onRefreshAutoTime = viewModel::refreshAutoTimeStatus,
                    onClearError = viewModel::clearLoginError,
                    onRebindDevice = viewModel::rebindCurrentDevice,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        is AuthSession.MemberReadOnly -> {
            val member = allMembers.firstOrNull { it.id == session.dbRowId }
                ?: allMembers.firstOrNull { it.memberId.equals(session.memberId, ignoreCase = true) }

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                if (member != null) {
                    MemberProfileScreen(
                        member = member,
                        isReadOnly = true,
                        isOnline = uiState.isOnline,
                        isSyncing = uiState.isSyncing,
                        onBack = {},
                        onLogout = { viewModel.logout() },
                        onRefreshOnline = viewModel::refreshReadOnlyMember,
                        onUpdateDayPayment = { _, _ -> },
                        onUpdateTakenAndFee = { _, _ -> },
                        onUpdateMemberInfo = { _, _, _, _, _, _, _ -> },
                        onDeleteMember = {},
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("መዝገብ ኣባል ኣይተረኸበን።")
                    }
                }
            }
        }

        is AuthSession.Admin -> {
            val selectedProfileMember = uiState.selectedMemberProfileId?.let { id ->
                allMembers.firstOrNull { it.id == id }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent()
                                viewModel.recordUserActivity()
                            }
                        }
                    }
            ) {
                val useNavigationRail = maxWidth >= 600.dp
                val showNavChrome = selectedProfileMember == null && uiState.activeTab != MainTab.QUICK_PAYMENT

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail && showNavChrome) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                adminNavItems.forEach { item ->
                                    val selected = uiState.activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail && showNavChrome) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                adminNavItems.forEach { item ->
                                    val selected = uiState.activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            if (selectedProfileMember != null) {
                                MemberProfileScreen(
                                    member = selectedProfileMember,
                                    isReadOnly = false,
                                    isOnline = uiState.isOnline,
                                    isSyncing = uiState.isSyncing,
                                    onBack = viewModel::closeMemberProfile,
                                    onLogout = { viewModel.logout() },
                                    onRefreshOnline = {},
                                    onUpdateDayPayment = { day, amount ->
                                        viewModel.recordDayPayment(selectedProfileMember.id, day, amount)
                                    },
                                    onUpdateTakenAndFee = { taken, fee ->
                                        viewModel.updateTakenAndServiceFee(selectedProfileMember.id, taken, fee)
                                    },
                                    onUpdateMemberInfo = { serial, name, memberId, phone, rate, taken, fee ->
                                        viewModel.updateMemberDetails(
                                            id = selectedProfileMember.id,
                                            serial = serial,
                                            name = name,
                                            memberId = memberId,
                                            phone = phone,
                                            dailyRate = rate,
                                            taken = taken,
                                            serviceFee = fee
                                        )
                                    },
                                    onDeleteMember = { viewModel.deleteMember(selectedProfileMember) }
                                )
                            } else {
                                when (uiState.activeTab) {
                                    MainTab.DASHBOARD -> DashboardScreen(
                                        members = allMembers,
                                        summary = summary,
                                        isOnline = uiState.isOnline,
                                        isSyncing = uiState.isSyncing,
                                        hasWebAppUrl = uiState.settings.webAppUrl.isNotBlank(),
                                        lastSyncTimestamp = uiState.settings.lastSyncTimestamp,
                                        onQuickPaymentClick = { viewModel.openQuickPayment(MainTab.DASHBOARD) },
                                        onAddMemberClick = openAddMemberDialog,
                                        onSyncClick = viewModel::syncWithGoogleSheet,
                                        onOpenSettingsForSync = { viewModel.selectTab(MainTab.SETTINGS) },
                                        onViewAllMembers = { viewModel.selectTab(MainTab.MEMBERS) },
                                        onMemberClick = viewModel::openMemberProfile,
                                        onLogout = { viewModel.logout() }
                                    )

                                    MainTab.MEMBERS -> MembersScreen(
                                        allMembers = allMembers,
                                        filteredMembers = filteredMembers,
                                        searchQuery = uiState.searchQuery,
                                        activeFilter = uiState.memberFilter,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onFilterChange = viewModel::updateMemberFilter,
                                        onMemberClick = viewModel::openMemberProfile,
                                        onAddMemberClick = openAddMemberDialog
                                    )

                                    MainTab.QUICK_PAYMENT -> QuickPaymentScreen(
                                        members = allMembers,
                                        onBack = viewModel::closeQuickPayment,
                                        onSavePayment = viewModel::recordDayPayment,
                                        onAddMemberClick = openAddMemberDialog
                                    )

                                    MainTab.REPORT -> ReportScreen(
                                        members = allMembers,
                                        summary = summary,
                                        onExportCsvClick = { exportCsvSafely() },
                                        onMemberClick = viewModel::openMemberProfile
                                    )

                                    MainTab.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        onOpenQuickPayment = { viewModel.openQuickPayment(MainTab.SETTINGS) },
                                        onSaveWebAppUrl = viewModel::saveWebAppUrl,
                                        onSyncNow = viewModel::syncWithGoogleSheet,
                                        onDownloadMemberMiniApp = { targetUrl ->
                                            exportMiniAppSafely(targetUrl)
                                        },
                                        onShareMemberMiniApp = { targetUrl ->
                                            scope.launch {
                                                val shareFile = withContext(Dispatchers.IO) {
                                                    runCatching {
                                                        val dir = File(context.cacheDir, "mini_app").apply { mkdirs() }
                                                        val file = File(dir, "raay_equb_member_mini.html")
                                                        val logoUri = MemberMiniAppGenerator.loadLogoDataUri(context)
                                                        val html = MemberMiniAppGenerator.generateHtml(targetUrl, logoUri)
                                                        file.writeText(html, Charsets.UTF_8)
                                                        file
                                                    }.getOrNull()
                                                }
                                                val shared = shareFile != null && FileExportImportHelper.shareExportFile(
                                                    context = context,
                                                    file = shareFile,
                                                    mimeType = "text/html",
                                                    chooserTitle = "ንተሳታፊ ሚኒ ኣፕ ስደድ",
                                                    subject = "ራኣይ ዕቁብ — ናይ ተሳታፊ ሚኒ ኣፕ"
                                                )
                                                if (!shared) {
                                                    viewModel.showMessage("ሚኒ ኣፕ ምድላው ወይ ምስዳድ ኣይተኻእለን።")
                                                }
                                            }
                                        },
                                        onExportJsonBackup = { exportJsonSafely() },
                                        onExportCsvBackup = { exportCsvSafely() },
                                        onImportJsonBackup = { openRestoreDialogSafely() },
                                        onToggleAutoTimeCheck = viewModel::setAutoTimeCheckEnabled,
                                        onToggleBiometric = viewModel::setBiometricEnabled,
                                        onChangePin = viewModel::changeAdminPin,
                                        onLogout = { viewModel.logout() },
                                        onShowMessage = viewModel::showMessage
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showAddMemberDialog) {
                MemberFormDialog(
                    title = "ሓድሽ ኣባል መዝግብ",
                    initialSerial = suggestedSerial,
                    initialMemberId = suggestedMemberId,
                    onDismiss = { showAddMemberDialog = false },
                    onConfirm = { serial, name, memberId, phone, rate, taken, fee ->
                        viewModel.addNewMember(
                            serial = serial,
                            name = name,
                            memberId = memberId,
                            phone = phone,
                            dailyRate = rate,
                            taken = taken,
                            serviceFee = fee,
                            onSuccess = { showAddMemberDialog = false }
                        )
                    }
                )
            }

            latestExportResult?.let { result ->
                ExportSuccessDialog(
                    result = result,
                    onShare = {
                        val shared = FileExportImportHelper.shareExportFile(
                            context = context,
                            file = result.cacheFile,
                            mimeType = result.mimeType,
                            chooserTitle = "ፋይል ስደድ / ክፈት",
                            subject = result.fileName
                        )
                        if (!shared) {
                            viewModel.showMessage("ፋይል ምስዳድ ኣይተኻእለን።")
                        }
                    },
                    onSaveAs = {
                        pendingSaveAsCachePath = result.cacheFile.absolutePath
                        val launched = runCatching {
                            when (result.mimeType) {
                                "text/csv" -> saveAsCsvLauncher.launch(result.fileName)
                                "application/json" -> saveAsJsonLauncher.launch(result.fileName)
                                else -> saveAsHtmlLauncher.launch(result.fileName)
                            }
                            true
                        }.getOrDefault(false)
                        if (!launched) {
                            viewModel.showMessage("ናይ ስልኪ ፋይል መምረፂ ኣይተረኸበን፤ ፋይል ኣብ ${result.locationLabel} ተዓቂቡ ኣሎ።")
                        }
                    },
                    onDismiss = { latestExportResult = null }
                )
            }

            if (showRestoreBackupDialog) {
                RestoreBackupDialog(
                    backups = localBackups,
                    onSelectLocalBackup = { entry ->
                        scope.launch {
                            val content = withContext(Dispatchers.IO) { entry.readContent() }
                            if (content != null) {
                                showRestoreBackupDialog = false
                                viewModel.importJsonBackup(content)
                            } else {
                                viewModel.showMessage("ናይ Backup ፋይል ምንባብ ኣይተኻእለን።")
                            }
                        }
                    },
                    onBrowseDeviceFile = {
                        val opened = runCatching {
                            importOpenDocLauncher.launch(arrayOf("*/*"))
                            true
                        }.getOrElse {
                            runCatching {
                                importGetContentLauncher.launch("*/*")
                                true
                            }.getOrDefault(false)
                        }
                        if (!opened) {
                            viewModel.showMessage("ናይ ስልኪ ፋይል መምረፂ ኣይተረኸበን፤ ካብቲ ዝርዝር ምረፁ ወይ JSON ፅሑፍ ኣልግቡ።")
                        }
                    },
                    onRestoreFromJsonText = { jsonText ->
                        showRestoreBackupDialog = false
                        viewModel.importJsonBackup(jsonText)
                    },
                    onDismiss = { showRestoreBackupDialog = false }
                )
            }
        }
    }
            }
        }
    }
}
