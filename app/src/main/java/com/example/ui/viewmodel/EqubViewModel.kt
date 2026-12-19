package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.EqubDatabase
import com.example.data.local.SecuritySettingsState
import com.example.data.model.EqubMember
import com.example.data.model.EqubSummary
import com.example.data.model.MemberFilter
import com.example.data.remote.GoogleSheetSyncService
import com.example.data.repository.EqubRepository
import com.example.security.SecurityUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthSession {
    data object LoggedOut : AuthSession
    data object Admin : AuthSession
    data class MemberReadOnly(
        val memberId: String,
        val phone: String,
        val dbRowId: Long,
        val fetchedOnline: Boolean
    ) : AuthSession
}

enum class MainTab {
    DASHBOARD,
    MEMBERS,
    QUICK_PAYMENT,
    REPORT,
    SETTINGS
}

data class EqubUiState(
    val isInitialized: Boolean = false,
    val session: AuthSession = AuthSession.LoggedOut,
    val activeTab: MainTab = MainTab.DASHBOARD,
    val quickPaymentReturnTab: MainTab = MainTab.SETTINGS,
    val selectedMemberProfileId: Long? = null,
    val isOnline: Boolean = false,
    val isAutoTimeEnabled: Boolean = true,
    val loginError: String? = null,
    val isLoggingIn: Boolean = false,
    val isSyncing: Boolean = false,
    val snackbarMessage: String? = null,
    val searchQuery: String = "",
    val memberFilter: MemberFilter = MemberFilter.ALL,
    val settings: SecuritySettingsState = SecuritySettingsState()
)

class EqubViewModel(application: Application) : AndroidViewModel(application) {
    private val database = EqubDatabase.getInstance(application)
    private val preferences = AppPreferences(application)
    private val syncService = GoogleSheetSyncService()
    private val repository = EqubRepository(database.memberDao(), preferences, syncService)

    private val _uiState = MutableStateFlow(EqubUiState())
    val uiState: StateFlow<EqubUiState> = _uiState.asStateFlow()

    val allMembers: StateFlow<List<EqubMember>> = repository.membersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val dayTicker = MutableStateFlow(System.currentTimeMillis())

    val summary: StateFlow<EqubSummary> = combine(
        allMembers,
        dayTicker
    ) { members, nowMillis ->
        computeSummary(members, nowMillis)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EqubSummary())

    val filteredMembers: StateFlow<List<EqubMember>> = combine(
        allMembers,
        _uiState
    ) { members, state ->
        val query = state.searchQuery.trim()
        members.filter { member ->
            val matchesFilter = when (state.memberFilter) {
                MemberFilter.ALL -> true
                MemberFilter.NEGATIVE -> member.balance < 0L
                MemberFilter.POSITIVE -> member.balance > 0L
                MemberFilter.ZERO -> member.balance == 0L
            }
            val matchesQuery = if (query.isEmpty()) {
                true
            } else {
                member.name.contains(query, ignoreCase = true) ||
                    member.memberId.contains(query, ignoreCase = true) ||
                    member.phone.contains(query, ignoreCase = true)
            }
            matchesFilter && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var lastActivityElapsedMs: Long = System.currentTimeMillis()
    private var inactivityTickerJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        viewModelScope.launch {
            repository.initializeApp()
            refreshAutoTimeStatus()
            _uiState.update { it.copy(isInitialized = true) }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
        observeConnectivity(application)
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                dayTicker.value = System.currentTimeMillis()
            }
        }
    }

    private fun observeConnectivity(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        _uiState.update { it.copy(isOnline = isCurrentlyConnected(cm)) }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _uiState.update { it.copy(isOnline = isCurrentlyConnected(cm)) }
            }

            override fun onLost(network: Network) {
                _uiState.update { it.copy(isOnline = isCurrentlyConnected(cm)) }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                _uiState.update { it.copy(isOnline = isCurrentlyConnected(cm)) }
            }
        }
        networkCallback = callback
        try {
            cm.registerNetworkCallback(NetworkRequest.Builder().build(), callback)
        } catch (_: Exception) {
            // Fallback to snapshot
        }
    }

    private fun isCurrentlyConnected(cm: ConnectivityManager): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun refreshAutoTimeStatus() {
        val autoTimeOk = SecurityUtils.isAutomaticDateTimeEnabled(getApplication())
        _uiState.update { it.copy(isAutoTimeEnabled = autoTimeOk) }
    }

    fun recordUserActivity() {
        lastActivityElapsedMs = System.currentTimeMillis()
    }

    private fun startAdminInactivityWatcher() {
        inactivityTickerJob?.cancel()
        lastActivityElapsedMs = System.currentTimeMillis()
        inactivityTickerJob = viewModelScope.launch {
            while (true) {
                delay(5_000L)
                if (_uiState.value.session is AuthSession.Admin) {
                    val idleMs = System.currentTimeMillis() - lastActivityElapsedMs
                    if (idleMs >= ADMIN_IDLE_TIMEOUT_MS) {
                        logout(reason = "ን5 ደቒቓ ስለዘይተንቀሳቐሱ ንደሕንነት ተዓፅዩ ኣሎ።")
                        break
                    }
                } else {
                    break
                }
            }
        }
    }

    fun loginAdmin(pin: String) {
        viewModelScope.launch {
            refreshAutoTimeStatus()
            val state = _uiState.value

            if (!state.settings.isDeviceBindingValid) {
                _uiState.update {
                    it.copy(
                        loginError = "እዚ መሳርሒ ፍቓድ የብሉን (Device Binding ኣይተሰማምዐን)። ዝተቐድሐ ዳታ ብዘይፍቓድ ክኽፈት ኣይክእልን።"
                    )
                }
                return@launch
            }

            if (state.settings.autoTimeCheckEnabled && !state.isAutoTimeEnabled) {
                _uiState.update {
                    it.copy(
                        loginError = "ኣውቶማቲክ ሰዓትን ዕለትን ስልክኹም ኣይተኸፈተን። ንደሕንነት ኣመሓዳሪ መጀመርያ ኣብ Settings > Date & Time ኣውቶማቲክ ወልዑ።"
                    )
                }
                return@launch
            }

            if (pin.length != 4) {
                _uiState.update { it.copy(loginError = "በጃኹም 4 ኣሃዛት PIN የእትዉ።") }
                return@launch
            }

            _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
            val valid = repository.verifyAdminPin(pin)
            if (valid) {
                repository.markUnlockedWithPinOnce()
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        session = AuthSession.Admin,
                        activeTab = MainTab.DASHBOARD,
                        selectedMemberProfileId = null,
                        loginError = null
                    )
                }
                startAdminInactivityWatcher()
            } else {
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        loginError = "ዘእተውዎ PIN ጌጋ እዩ። በጃኹም ደጊሞም ይፈትኑ።"
                    )
                }
            }
        }
    }

    fun loginAdminWithBiometric() {
        viewModelScope.launch {
            refreshAutoTimeStatus()
            val state = _uiState.value

            if (!state.settings.isDeviceBindingValid) {
                _uiState.update {
                    it.copy(
                        loginError = "እዚ መሳርሒ ፍቓድ የብሉን (Device Binding ኣይተሰማምዐን)። ዝተቐድሐ ዳታ ብዘይፍቓድ ክኽፈት ኣይክእልን።"
                    )
                }
                return@launch
            }

            if (state.settings.autoTimeCheckEnabled && !state.isAutoTimeEnabled) {
                _uiState.update {
                    it.copy(
                        loginError = "ኣውቶማቲክ ሰዓትን ዕለትን ስልክኹም ኣይተኸፈተን። ንደሕንነት ኣመሓዳሪ መጀመርያ ኣብ Settings > Date & Time ኣውቶማቲክ ወልዑ።"
                    )
                }
                return@launch
            }

            if (!state.settings.hasUnlockedWithPinOnce || !state.settings.biometricEnabled) {
                _uiState.update {
                    it.copy(loginError = "መጀመርያ ብPIN ምእታው የድሊ እዩ።")
                }
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoggingIn = false,
                    session = AuthSession.Admin,
                    activeTab = MainTab.DASHBOARD,
                    selectedMemberProfileId = null,
                    loginError = null
                )
            }
            startAdminInactivityWatcher()
        }
    }

    fun loginMember(memberId: String, phone: String) {
        if (memberId.isBlank() || phone.isBlank()) {
            _uiState.update { it.copy(loginError = "በጃኹም መፍለይ ቁፅርን ስልክን የእትዉ።") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
            val result = repository.loginMember(memberId, phone, _uiState.value.isOnline)
            result.fold(
                onSuccess = { (member, fetchedOnline) ->
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            session = AuthSession.MemberReadOnly(
                                memberId = member.memberId,
                                phone = member.phone,
                                dbRowId = member.id,
                                fetchedOnline = fetchedOnline
                            ),
                            selectedMemberProfileId = member.id,
                            loginError = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            loginError = error.message ?: "መእተዊ ሓበሬታ ኣይተረኸበን።"
                        )
                    }
                }
            )
        }
    }

    fun refreshReadOnlyMember() {
        val session = _uiState.value.session as? AuthSession.MemberReadOnly ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repository.refreshMemberFromRemote(session.memberId, session.phone)
            result.fold(
                onSuccess = { member ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            session = session.copy(dbRowId = member.id, fetchedOnline = true),
                            snackbarMessage = "ዝተሓደሰ ሓበሬታ ካብ Google Sheet ተረኺቡ ኣሎ።"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            snackbarMessage = err.message ?: "ምሕዳስ ኣይተኻእለን።"
                        )
                    }
                }
            )
        }
    }

    fun logout(reason: String? = null) {
        inactivityTickerJob?.cancel()
        _uiState.update {
            it.copy(
                session = AuthSession.LoggedOut,
                selectedMemberProfileId = null,
                loginError = reason
            )
        }
    }

    fun clearLoginError() {
        _uiState.update { it.copy(loginError = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun selectTab(tab: MainTab) {
        recordUserActivity()
        _uiState.update {
            it.copy(
                activeTab = tab,
                selectedMemberProfileId = null
            )
        }
    }

    fun openQuickPayment(fromTab: MainTab) {
        recordUserActivity()
        _uiState.update {
            it.copy(
                quickPaymentReturnTab = fromTab,
                activeTab = MainTab.QUICK_PAYMENT,
                selectedMemberProfileId = null
            )
        }
    }

    fun closeQuickPayment() {
        recordUserActivity()
        _uiState.update {
            it.copy(
                activeTab = it.quickPaymentReturnTab,
                selectedMemberProfileId = null
            )
        }
    }

    fun openMemberProfile(memberDbId: Long) {
        recordUserActivity()
        _uiState.update { it.copy(selectedMemberProfileId = memberDbId) }
    }

    fun closeMemberProfile() {
        recordUserActivity()
        _uiState.update { it.copy(selectedMemberProfileId = null) }
    }

    fun updateSearchQuery(query: String) {
        recordUserActivity()
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateMemberFilter(filter: MemberFilter) {
        recordUserActivity()
        _uiState.update { it.copy(memberFilter = filter) }
    }

    fun getSuggestedNextSerialAndId(onResult: (Int, String) -> Unit) {
        viewModelScope.launch {
            val (serial, memberId) = repository.getNextSerialAndMemberId()
            onResult(serial, memberId)
        }
    }

    fun addNewMember(
        serial: Int,
        name: String,
        memberId: String,
        phone: String,
        dailyRate: Long,
        taken: Long,
        serviceFee: Long,
        onSuccess: () -> Unit = {}
    ) {
        recordUserActivity()
        viewModelScope.launch {
            val result = repository.saveNewMember(
                serial = serial,
                name = name,
                memberId = memberId,
                phone = phone,
                dailyRate = dailyRate,
                taken = taken,
                serviceFee = serviceFee
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "ሓድሽ ኣባል '$name' ብዓወት ተመዝጊቡ ኣሎ።") }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "ምምዝጋብ ኣይተኻእለን።") }
                }
            )
        }
    }

    fun updateMemberDetails(
        id: Long,
        serial: Int,
        name: String,
        memberId: String,
        phone: String,
        dailyRate: Long,
        taken: Long,
        serviceFee: Long,
        onSuccess: () -> Unit = {}
    ) {
        recordUserActivity()
        viewModelScope.launch {
            val result = repository.updateMemberDetails(
                id = id,
                serial = serial,
                name = name,
                memberId = memberId,
                phone = phone,
                dailyRate = dailyRate,
                taken = taken,
                serviceFee = serviceFee
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "ሓበሬታ ኣባል ተመሓይሹ ኣሎ።") }
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "ምምሕያሽ ኣይተኻእለን።") }
                }
            )
        }
    }

    fun recordDayPayment(memberDbId: Long, day: Int, amount: Long, onDone: () -> Unit = {}) {
        recordUserActivity()
        viewModelScope.launch {
            val result = repository.recordDayPayment(memberDbId, day, amount)
            result.fold(
                onSuccess = { member ->
                    val msg = if (amount > 0L) {
                        "${member.name} — መዓልቲ $day (${amount} ብር) ተመዝጊቡ ኣሎ።"
                    } else {
                        "${member.name} — መዓልቲ $day ተሰሪዙ ኣሎ።"
                    }
                    _uiState.update { it.copy(snackbarMessage = msg) }
                    onDone()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "ክፍሊት ምምዝጋብ ኣይተኻእለን።") }
                }
            )
        }
    }

    fun updateTakenAndServiceFee(memberDbId: Long, taken: Long, serviceFee: Long) {
        recordUserActivity()
        viewModelScope.launch {
            val result = repository.updateTakenAndServiceFee(memberDbId, taken, serviceFee)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "ዝወሰዶን ግልጋሎት ክፍሊትን ተሓዲሱ ኣሎ።") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "ምሕዳስ ኣይተኻእለን።") }
                }
            )
        }
    }

    fun deleteMember(member: EqubMember) {
        recordUserActivity()
        viewModelScope.launch {
            repository.deleteMember(member)
            _uiState.update {
                it.copy(
                    selectedMemberProfileId = null,
                    snackbarMessage = "${member.name} ካብ መዝገብ ተሰሪዙ ኣሎ።"
                )
            }
        }
    }

    fun saveWebAppUrl(url: String) {
        recordUserActivity()
        viewModelScope.launch {
            repository.saveWebAppUrl(url)
            _uiState.update { it.copy(snackbarMessage = "ናይ Google Sheet URL ተዓቂቡ ኣሎ።") }
        }
    }

    fun syncWithGoogleSheet() {
        recordUserActivity()
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repository.syncWithGoogleSheet()
            result.fold(
                onSuccess = { count ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            snackbarMessage = "ምስ Google Sheet ብዓወት ተመሳሲሉ ኣሎ ($count ኣባላት)።"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            snackbarMessage = err.message ?: "ምምስሳል ኣይተኻእለን።"
                        )
                    }
                }
            )
        }
    }

    fun setAutoTimeCheckEnabled(enabled: Boolean) {
        recordUserActivity()
        viewModelScope.launch {
            repository.setAutoTimeCheckEnabled(enabled)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "ኣውቶማቲክ ሰዓትን ዕለትን ምርግጋፅ ተኸፊቱ ኣሎ።"
                    } else {
                        "ኣውቶማቲክ ሰዓትን ዕለትን ምርግጋፅ ተዓፅዩ ኣሎ።"
                    }
                )
            }
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        recordUserActivity()
        viewModelScope.launch {
            repository.setBiometricEnabled(enabled)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "ብዓሸራ (Fingerprint) ምእታው ተኸፊቱ ኣሎ።"
                    } else {
                        "ብዓሸራ (Fingerprint) ምእታው ተዓፅዩ ኣሎ።"
                    }
                )
            }
        }
    }

    fun changeAdminPin(currentPin: String, newPin: String, onDone: (Boolean) -> Unit) {
        recordUserActivity()
        if (newPin.length != 4 || newPin.any { !it.isDigit() }) {
            _uiState.update { it.copy(snackbarMessage = "ሓድሽ PIN 4 ኣሃዛት ክኸውን ኣለዎ።") }
            onDone(false)
            return
        }
        viewModelScope.launch {
            val changed = repository.changeAdminPin(currentPin, newPin)
            if (changed) {
                _uiState.update { it.copy(snackbarMessage = "PIN ብዓወት ተቐይሩ ኣሎ።") }
            } else {
                _uiState.update { it.copy(snackbarMessage = "ዘሎ PIN ጌጋ እዩ።") }
            }
            onDone(changed)
        }
    }

    fun rebindCurrentDevice() {
        viewModelScope.launch {
            repository.rebindDevice()
            _uiState.update {
                it.copy(
                    loginError = null,
                    snackbarMessage = "መፍለይ መሳርሒ (Device ID) ተሓዲሱ ኣሎ።"
                )
            }
        }
    }

    suspend fun generateCsvContent(): String = repository.exportCsvString()

    suspend fun generateJsonContent(): String = repository.exportJsonString()

    fun importJsonBackup(jsonText: String) {
        recordUserActivity()
        viewModelScope.launch {
            val result = repository.importJsonBackup(jsonText)
            result.fold(
                onSuccess = { (count, diffDevice) ->
                    val warning = if (diffDevice) {
                        " ($count ኣባላት ካብ ካልእ መሳርሒ ተወሲዶም ኣለዉ)"
                    } else {
                        " ($count ኣባላት)"
                    }
                    _uiState.update {
                        it.copy(snackbarMessage = "Backup ብዓወት ተመሊሱ ኣሎ$warning።")
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.message ?: "Backup ምምላስ ኣይተኻእለን።")
                    }
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        inactivityTickerJob?.cancel()
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val cb = networkCallback
        if (cm != null && cb != null) {
            try {
                cm.unregisterNetworkCallback(cb)
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        const val ADMIN_IDLE_TIMEOUT_MS = 5 * 60 * 1000L

        fun computeSummary(
            members: List<EqubMember>,
            referenceMillis: Long = System.currentTimeMillis()
        ): EqubSummary {
            return EqubSummary(
                totalMembers = members.size,
                todayIncome = members.sumOf { it.collectedOnDay(referenceMillis) },
                totalCollected = members.sumOf { it.collected },
                totalTaken = members.sumOf { it.taken },
                totalServiceFee = members.sumOf { it.serviceFee },
                netBalance = members.sumOf { it.balance },
                negativeCount = members.count { it.balance < 0L },
                positiveCount = members.count { it.balance > 0L },
                zeroCount = members.count { it.balance == 0L }
            )
        }
    }
}
