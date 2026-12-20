package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.MemberDao
import com.example.data.local.SecuritySettingsState
import com.example.data.model.EqubMember
import com.example.data.remote.GoogleSheetSyncService
import com.example.data.remote.RemoteMemberDto
import com.example.data.remote.SyncResult
import com.example.security.SecurityUtils
import kotlinx.coroutines.flow.Flow
import java.util.Locale

class EqubRepository(
    private val memberDao: MemberDao,
    private val preferences: AppPreferences,
    private val syncService: GoogleSheetSyncService
) {
    val membersFlow: Flow<List<EqubMember>> = memberDao.observeAllMembers()
    val settingsFlow: Flow<SecuritySettingsState> = preferences.settingsFlow

    fun observeMember(id: Long): Flow<EqubMember?> = memberDao.observeMemberById(id)

    suspend fun initializeApp() {
        preferences.ensureDeviceBindingInitialized()
        val settings = preferences.getSnapshot()
        if (!settings.hasSeededDefault && memberDao.countMembers() == 0) {
            memberDao.insertMember(EqubMember.seedSampleMember())
            preferences.markSeededDefault()
        } else if (!settings.hasSeededDefault) {
            preferences.markSeededDefault()
        }
    }

    suspend fun getNextSerialAndMemberId(): Pair<Int, String> {
        val existingMembers = memberDao.getAllMembersOnce()
        val nextSerial = (existingMembers.maxOfOrNull { it.serial } ?: 0) + 1
        val existingIds = existingMembers.map { it.memberId.trim().uppercase() }.toSet()
        var candidateNum = nextSerial.coerceAtLeast(1)
        var candidateId = String.format(Locale.US, "%03d", candidateNum)
        while (existingIds.contains(candidateId)) {
            candidateNum++
            candidateId = String.format(Locale.US, "%03d", candidateNum)
        }
        return nextSerial to candidateId
    }

    suspend fun saveNewMember(
        serial: Int,
        name: String,
        memberId: String,
        phone: String,
        dailyRate: Long,
        taken: Long,
        serviceFee: Long
    ): Result<Long> {
        val cleanMemberId = memberId.trim()
        val existing = memberDao.findByMemberId(cleanMemberId)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("መፍለይ ቁፅሪ '$cleanMemberId' ድሮ ኣሎ።"))
        }
        val serialConflict = memberDao.getAllMembersOnce().firstOrNull { it.serial == serial }
        if (serialConflict != null) {
            return Result.failure(IllegalArgumentException("ተራ ቁፅሪ '$serial' ብኻልእ ኣባል ተታሒዙ ኣሎ።"))
        }
        val member = EqubMember(
            serial = serial,
            name = name.trim(),
            memberId = cleanMemberId,
            phone = phone.trim(),
            dailyRate = dailyRate.coerceAtLeast(0L),
            days = emptyMap(),
            taken = taken.coerceAtLeast(0L),
            serviceFee = serviceFee.coerceAtLeast(0L),
            updatedAt = System.currentTimeMillis()
        )
        return try {
            val id = memberDao.insertMember(member)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMemberDetails(
        id: Long,
        serial: Int,
        name: String,
        memberId: String,
        phone: String,
        dailyRate: Long,
        taken: Long,
        serviceFee: Long
    ): Result<Unit> {
        val current = memberDao.getMemberById(id)
            ?: return Result.failure(IllegalStateException("ኣባል ኣይተረኸበን።"))
        val cleanMemberId = memberId.trim()
        val conflict = memberDao.findByMemberId(cleanMemberId)
        if (conflict != null && conflict.id != id) {
            return Result.failure(IllegalArgumentException("መፍለይ ቁፅሪ '$cleanMemberId' ብኻልእ ኣባል ተታሒዙ ኣሎ።"))
        }
        val serialConflict = memberDao.getAllMembersOnce().firstOrNull { it.serial == serial && it.id != id }
        if (serialConflict != null) {
            return Result.failure(IllegalArgumentException("ተራ ቁፅሪ '$serial' ብኻልእ ኣባል ተታሒዙ ኣሎ።"))
        }
        val updated = current.copy(
            serial = serial,
            name = name.trim(),
            memberId = cleanMemberId,
            phone = phone.trim(),
            dailyRate = dailyRate.coerceAtLeast(0L),
            taken = taken.coerceAtLeast(0L),
            serviceFee = serviceFee.coerceAtLeast(0L),
            updatedAt = System.currentTimeMillis()
        )
        return try {
            memberDao.updateMember(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordDayPayment(
        memberId: Long,
        day: Int,
        amount: Long,
        paymentTimestamp: Long = System.currentTimeMillis()
    ): Result<EqubMember> {
        if (day !in 1..EqubMember.CYCLE_DAYS) {
            return Result.failure(IllegalArgumentException("መዓልቲ ካብ 1 ክሳብ 180 ክኸውን ኣለዎ።"))
        }
        val current = memberDao.getMemberById(memberId)
            ?: return Result.failure(IllegalStateException("ኣባል ኣይተረኸበን።"))
        val newDays = current.days.toMutableMap()
        val newTimestamps = current.dayTimestamps.toMutableMap()
        if (amount <= 0L) {
            newDays.remove(day)
            newTimestamps.remove(day)
        } else {
            newDays[day] = amount
            newTimestamps[day] = paymentTimestamp
        }
        val updated = current.copy(
            days = newDays,
            dayTimestamps = newTimestamps,
            updatedAt = paymentTimestamp
        )
        memberDao.updateMember(updated)
        return Result.success(updated)
    }

    suspend fun updateTakenAndServiceFee(
        memberId: Long,
        taken: Long,
        serviceFee: Long
    ): Result<EqubMember> {
        val current = memberDao.getMemberById(memberId)
            ?: return Result.failure(IllegalStateException("ኣባል ኣይተረኸበን።"))
        val updated = current.copy(
            taken = taken.coerceAtLeast(0L),
            serviceFee = serviceFee.coerceAtLeast(0L),
            updatedAt = System.currentTimeMillis()
        )
        memberDao.updateMember(updated)
        return Result.success(updated)
    }

    suspend fun deleteMember(member: EqubMember) {
        memberDao.deleteMember(member)
    }

    suspend fun verifyAdminPin(pin: String): Boolean = preferences.verifyAdminPin(pin)

    suspend fun changeAdminPin(currentPin: String, newPin: String): Boolean {
        if (!preferences.verifyAdminPin(currentPin)) return false
        preferences.updateAdminPin(newPin)
        return true
    }

    suspend fun setAutoTimeCheckEnabled(enabled: Boolean) {
        preferences.setAutoTimeCheckEnabled(enabled)
    }

    suspend fun markUnlockedWithPinOnce() {
        preferences.markUnlockedWithPinOnce()
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        preferences.setBiometricEnabled(enabled)
    }

    suspend fun saveWebAppUrl(url: String) {
        preferences.saveWebAppUrl(url)
    }

    suspend fun rebindDevice() {
        preferences.rebindCurrentDevice()
    }

    suspend fun loginMember(
        memberIdInput: String,
        phoneInput: String,
        isOnline: Boolean
    ): Result<Pair<EqubMember, Boolean>> {
        val cleanId = memberIdInput.trim()
        val cleanPhone = SecurityUtils.normalizePhone(phoneInput)
        val settings = preferences.getSnapshot()

        // Try fetching latest from Google Sheet if online and URL is configured
        var fetchedFromOnline = false
        if (isOnline && settings.webAppUrl.isNotBlank()) {
            when (val result = syncService.fetchLatestMembers(settings.webAppUrl)) {
                is SyncResult.Success -> {
                    if (result.members.isNotEmpty()) {
                        mergeRemoteMembers(result.members)
                        preferences.updateLastSyncTimestamp(result.timestamp)
                    }
                    fetchedFromOnline = true
                }
                is SyncResult.Error -> {
                    // Fall back silently to offline Room cache
                }
            }
        }

        val allMembers = memberDao.getAllMembersOnce()
        val match = allMembers.firstOrNull {
            it.memberId.trim().equals(cleanId, ignoreCase = true) &&
                SecurityUtils.normalizePhone(it.phone) == cleanPhone
        }

        return if (match != null) {
            Result.success(match to fetchedFromOnline)
        } else {
            Result.failure(IllegalArgumentException("ዝተኣተወ መፍለይ ቁፅሪ ወይ ስልኪ ኣይተረኸበን።"))
        }
    }

    suspend fun refreshMemberFromRemote(memberId: String, phone: String): Result<EqubMember> {
        val settings = preferences.getSnapshot()
        if (settings.webAppUrl.isBlank()) {
            return Result.failure(IllegalStateException("Google Sheet URL ኣይተመዝገበን።"))
        }
        return when (val result = syncService.fetchLatestMembers(settings.webAppUrl)) {
            is SyncResult.Success -> {
                if (result.members.isNotEmpty()) {
                    mergeRemoteMembers(result.members)
                    preferences.updateLastSyncTimestamp(result.timestamp)
                }
                val updated = memberDao.getAllMembersOnce().firstOrNull {
                    it.memberId.trim().equals(memberId.trim(), ignoreCase = true) &&
                        SecurityUtils.normalizePhone(it.phone) == SecurityUtils.normalizePhone(phone)
                }
                if (updated != null) Result.success(updated)
                else Result.failure(IllegalStateException("ሓበሬታ ኣባል ኣይተረኸበን።"))
            }
            is SyncResult.Error -> Result.failure(IllegalStateException(result.message))
        }
    }

    suspend fun syncWithGoogleSheet(): Result<Int> {
        val settings = preferences.getSnapshot()
        if (settings.webAppUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("በጃኹም መጀመርያ ናይ Google Apps Script Web App URL የእትዉ።"))
        }
        val localMembers = memberDao.getAllMembersOnce()
        return when (val result = syncService.syncBidirectional(settings.webAppUrl, settings.deviceId, localMembers)) {
            is SyncResult.Success -> {
                if (result.members.isNotEmpty()) {
                    mergeRemoteMembers(result.members)
                }
                preferences.updateLastSyncTimestamp(result.timestamp)
                Result.success(memberDao.countMembers())
            }
            is SyncResult.Error -> Result.failure(IllegalStateException(result.message))
        }
    }

    private suspend fun mergeRemoteMembers(remoteList: List<RemoteMemberDto>) {
        val existingByMemberId = memberDao.getAllMembersOnce().associateBy { it.memberId.trim().uppercase() }
        val toSave = remoteList
            .filter { it.memberId.isNotBlank() && it.name.isNotBlank() }
            .map { dto ->
                val existing = existingByMemberId[dto.memberId.trim().uppercase()]
                if (existing != null) {
                    // Keep whichever has newer update or merge days conservatively when timestamps match
                    if (dto.updatedAt >= existing.updatedAt) {
                        dto.toEntity(
                            existingId = existing.id,
                            existingDays = existing.days,
                            existingDayTimestamps = existing.dayTimestamps
                        )
                    } else {
                        existing
                    }
                } else {
                    dto.toEntity(existingId = 0L)
                }
            }
        if (toSave.isNotEmpty()) {
            memberDao.insertAll(toSave)
        }
    }

    suspend fun exportCsvString(): String {
        return CsvJsonBackupHelper.exportCsv(memberDao.getAllMembersOnce())
    }

    suspend fun exportJsonString(): String {
        val settings = preferences.getSnapshot()
        return CsvJsonBackupHelper.exportJson(memberDao.getAllMembersOnce(), settings.deviceId)
    }

    suspend fun importJsonBackup(json: String): Result<Pair<Int, Boolean>> {
        val parsed = CsvJsonBackupHelper.parseJsonBackup(json)
            ?: return Result.failure(IllegalArgumentException("ቅርፂ JSON ፋይል ቅኑዕ ኣይኮነን።"))
        val settings = preferences.getSnapshot()
        val fromDifferentDevice = parsed.deviceId.isNotBlank() &&
            settings.deviceId.isNotBlank() &&
            parsed.deviceId != settings.deviceId

        val entities = parsed.members
            .filter { it.memberId.isNotBlank() && it.name.isNotBlank() }
            .mapIndexed { idx, dto ->
                val safeSerial = if (dto.serial > 0) dto.serial else idx + 1
                dto.copy(serial = safeSerial).toEntity(existingId = 0L)
            }
        if (entities.isEmpty()) {
            return Result.failure(IllegalArgumentException("ኣብቲ ፋይል ዝተመዝገቡ ኣባላት የለዉን።"))
        }
        memberDao.deleteAll()
        memberDao.insertAll(entities)
        preferences.markSeededDefault()
        return Result.success(entities.size to fromDifferentDevice)
    }
}
