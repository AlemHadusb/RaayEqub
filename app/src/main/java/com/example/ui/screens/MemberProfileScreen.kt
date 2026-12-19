package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqubMember
import com.example.security.FormatUtils
import com.example.ui.components.BalanceText
import com.example.ui.components.ConnectivityPill
import com.example.ui.components.DayPaymentDialog
import com.example.ui.components.DeveloperInfoCard
import com.example.ui.components.EditTakenAndFeeDialog
import com.example.ui.components.MemberFormDialog
import com.example.ui.components.RaayLogoAvatar
import com.example.ui.components.StatTileCard
import com.example.ui.components.balanceContainerColor
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenDeep
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.SoftGreenContainer
import com.example.ui.theme.SoftOliveSurface

@Composable
fun MemberProfileScreen(
    member: EqubMember,
    isReadOnly: Boolean,
    isOnline: Boolean,
    isSyncing: Boolean,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onRefreshOnline: () -> Unit,
    onUpdateDayPayment: (day: Int, amount: Long) -> Unit,
    onUpdateTakenAndFee: (taken: Long, serviceFee: Long) -> Unit,
    onUpdateMemberInfo: (
        serial: Int,
        name: String,
        memberId: String,
        phone: String,
        dailyRate: Long,
        taken: Long,
        serviceFee: Long
    ) -> Unit,
    onDeleteMember: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isReadOnly) {
        BackHandler(onBack = onBack)
    }

    var selectedDayForEdit by remember { mutableStateOf<Int?>(null) }
    var showTakenFeeDialog by remember { mutableStateOf(false) }
    var showEditMemberDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val allDays = remember { (1..EqubMember.CYCLE_DAYS).toList() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 72.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isReadOnly) {
                            RaayLogoAvatar(size = 42.dp)
                        } else {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("profile_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "ተመለስ"
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ተራ #${member.serial} • ${member.memberId} • ${member.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isReadOnly) {
                            ConnectivityPill(isOnline = isOnline)
                            IconButton(
                                onClick = onRefreshOnline,
                                enabled = isOnline && !isSyncing,
                                modifier = Modifier.testTag("member_refresh_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "ኣሐድስ"
                                    )
                                }
                            }
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier.testTag("member_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "ውፃእ",
                                    tint = DarkGreenPrimary
                                )
                            }
                        } else {
                            IconButton(
                                onClick = { showEditMemberDialog = true },
                                modifier = Modifier.testTag("edit_member_info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "ሓበሬታ ኣመሓይሽ",
                                    tint = DarkGreenPrimary
                                )
                            }
                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.testTag("delete_member_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "ኣባል ሰርዝ",
                                    tint = NegativeRed
                                )
                            }
                        }
                    }
                }
            }

            if (isReadOnly) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ናይ ተሳታፊ ገፅ (ንባብ ጥራይ) — ክፍሊት ንምምሕያሽ ምስ ኣመሓዳሪ ተራኸቡ።",
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkGreenDeep,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Balance + Summary Stats Card
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = balanceContainerColor(member.balance),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Balance ብር",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                BalanceText(
                                    balance = member.balance,
                                    fontSize = 22.sp,
                                    showPlusSign = true,
                                    modifier = Modifier.testTag("profile_balance_text")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTileCard(
                                label = "ዝተኣከበ ብር",
                                value = FormatUtils.formatBirr(member.collected),
                                valueColor = DarkGreenPrimary,
                                containerColor = SoftGreenContainer.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ማዓልታዊ ክፍሊት",
                                value = FormatUtils.formatBirr(member.dailyRate),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTileCard(
                                label = "መጠን ብር ዝወሰዶ",
                                value = FormatUtils.formatBirr(member.taken),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ግልጋሎት ክፍሊት",
                                value = FormatUtils.formatBirr(member.serviceFee),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (!isReadOnly) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showTakenFeeDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("edit_taken_fee_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("ዝወሰዶ / ግልጋሎት ኣስተኻኽል")
                                }
                            }
                        }
                    }
                }
            }

            // 180-Day Grid Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "መዝገብ 180 መዓልታት (${member.paidDaysCount}/180)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isReadOnly) "ዝተኸፈሉ መዓልታት ብሓምለዋይ ይረኣዩ" else "ንምምዝጋብ ወይ ንምቕያር ኣብ መዓልቲ ጠውቑ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!isReadOnly) {
                        val nextDay = member.nextEmptyDay()
                        Button(
                            onClick = { selectedDayForEdit = nextDay },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_next_day_button")
                        ) {
                            Text("መዓልቲ $nextDay ክፈል")
                        }
                    }
                }
            }

            // Day 1..180 Cells
            items(allDays, key = { it }) { day ->
                val paidAmount = member.days[day] ?: 0L
                val isPaid = paidAmount > 0L
                val cellModifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isPaid) SoftGreenContainer else MaterialTheme.colorScheme.surface)
                    .border(
                        width = if (isPaid) 1.5.dp else 1.dp,
                        color = if (isPaid) DarkGreenPrimary else CardOutline,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .let { base ->
                        if (!isReadOnly) {
                            base.clickable { selectedDayForEdit = day }
                        } else {
                            base
                        }
                    }
                    .testTag("day_cell_$day")

                Column(
                    modifier = cellModifier.padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "መ-$day",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isPaid) DarkGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isPaid) FormatUtils.formatNumber(paidAmount) else "—",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isPaid) FontWeight.Bold else FontWeight.Normal,
                        color = if (isPaid) DarkGreenDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                DeveloperInfoCard(modifier = Modifier.padding(top = 6.dp))
            }
        }
    }

    if (!isReadOnly && selectedDayForEdit != null) {
        val day = selectedDayForEdit!!
        DayPaymentDialog(
            member = member,
            day = day,
            onDismiss = { selectedDayForEdit = null },
            onSave = { amount ->
                onUpdateDayPayment(day, amount)
                selectedDayForEdit = null
            }
        )
    }

    if (!isReadOnly && showTakenFeeDialog) {
        EditTakenAndFeeDialog(
            member = member,
            onDismiss = { showTakenFeeDialog = false },
            onSave = { taken, fee ->
                onUpdateTakenAndFee(taken, fee)
                showTakenFeeDialog = false
            }
        )
    }

    if (!isReadOnly && showEditMemberDialog) {
        MemberFormDialog(
            title = "ሓበሬታ ኣባል ኣመሓይሽ",
            initialSerial = member.serial,
            initialName = member.name,
            initialMemberId = member.memberId,
            initialPhone = member.phone,
            initialDailyRate = member.dailyRate,
            initialTaken = member.taken,
            initialServiceFee = member.serviceFee,
            onDismiss = { showEditMemberDialog = false },
            onConfirm = { serial, name, mId, phone, rate, taken, fee ->
                onUpdateMemberInfo(serial, name, mId, phone, rate, taken, fee)
                showEditMemberDialog = false
            }
        )
    }

    if (!isReadOnly && showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("ኣባል ይሰረዝ ድዩ?", fontWeight = FontWeight.Bold) },
            text = { Text("${member.name} (${member.memberId}) ካብ መዝገብ ንሓዋሩ ክስረዝ እዩ።") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMember()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                    modifier = Modifier.testTag("confirm_delete_member_button")
                ) {
                    Text("እወ፣ ሰርዝ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("ስረዝ")
                }
            }
        )
    }
}
