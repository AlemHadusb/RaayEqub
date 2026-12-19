package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqubMember
import com.example.data.model.EqubSummary
import com.example.security.FormatUtils
import com.example.ui.components.BalanceText
import com.example.ui.components.ConnectivityPill
import com.example.ui.components.RaayLogoAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTileCard
import com.example.ui.components.balanceContainerColor
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenDeep
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.SoftGreenContainer
import com.example.ui.theme.SoftOliveSurface

@Composable
fun DashboardScreen(
    members: List<EqubMember>,
    summary: EqubSummary,
    isOnline: Boolean,
    isSyncing: Boolean,
    hasWebAppUrl: Boolean,
    lastSyncTimestamp: Long,
    onQuickPaymentClick: () -> Unit,
    onAddMemberClick: () -> Unit,
    onSyncClick: () -> Unit,
    onOpenSettingsForSync: () -> Unit,
    onViewAllMembers: () -> Unit,
    onMemberClick: (Long) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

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
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RaayLogoAvatar(size = 50.dp)
                        Column {
                            Text(
                                text = "ራኣይ ዕቁብ",
                                style = MaterialTheme.typography.headlineSmall,
                                color = DarkGreenPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = DarkGreenPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = FormatUtils.formatTimestamp(nowMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        ConnectivityPill(isOnline = isOnline)
                        IconButton(
                            onClick = {
                                if (hasWebAppUrl) onSyncClick() else onOpenSettingsForSync()
                            },
                            enabled = !isSyncing && (!hasWebAppUrl || isOnline),
                            modifier = Modifier.testTag("dashboard_header_sync_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    color = DarkGreenPrimary,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                val syncTint = when {
                                    !isOnline -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    hasWebAppUrl && lastSyncTimestamp > 0L -> DarkGreenPrimary
                                    hasWebAppUrl -> com.example.ui.theme.GoldDeep
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = if (hasWebAppUrl) "ምስ Google Sheet ኣመሳስል" else "ናይ Sync URL ኣእቱ",
                                    tint = syncTint
                                )
                            }
                        }
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier.testTag("dashboard_logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "ውፃእ",
                                tint = DarkGreenPrimary
                            )
                        }
                    }
                }
            }

            // Hero Total Balance Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, DarkGreenPrimary.copy(alpha = 0.2f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ጠቕላላ Balance ብር",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(
                                color = GoldContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${summary.totalMembers} ኣባላት",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DarkGreenDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            color = balanceContainerColor(summary.netBalance),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                BalanceText(
                                    balance = summary.netBalance,
                                    fontSize = 26.sp,
                                    showPlusSign = true,
                                    modifier = Modifier.testTag("dashboard_net_balance")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTileCard(
                                label = "ዝተኣከበ ብር",
                                value = FormatUtils.formatBirr(summary.totalCollected),
                                valueColor = DarkGreenPrimary,
                                containerColor = SoftGreenContainer.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "መጠን ብር ዝወሰዶ",
                                value = FormatUtils.formatBirr(summary.totalTaken),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTileCard(
                                label = "ግልጋሎት ክፍሊት",
                                value = FormatUtils.formatBirr(summary.totalServiceFee),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ማዓልታዊ ኣታዊ (ድማር)",
                                value = FormatUtils.formatBirr(summary.totalDailyRate),
                                valueColor = DarkGreenPrimary,
                                containerColor = SoftGreenContainer.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_daily_income_sum")
                            )
                        }

                        Text(
                            text = "መወዳእታ ምምስሳል፡ ${FormatUtils.formatTimestamp(lastSyncTimestamp)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onQuickPaymentClick,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("dashboard_quick_payment_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCard,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "ቅልጡፍ ክፍሊት",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onAddMemberClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, DarkGreenPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("dashboard_add_member_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GroupAdd,
                            contentDescription = null,
                            tint = DarkGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "ሓድሽ ኣባል",
                            color = DarkGreenPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Members preview
            item {
                SectionHeader(
                    title = "ኣባላት ዕቁብ",
                    subtitle = "ዝርዝር ክፍሊት ንምርኣይ ኣብ ሽም ኣባል ጠውቑ",
                    trailing = {
                        TextButton(onClick = onViewAllMembers) {
                            Text("ኩሎም (${members.size})")
                        }
                    }
                )
            }

            items(members.take(5), key = { it.id }) { member ->
                DashboardMemberRow(
                    member = member,
                    onClick = { onMemberClick(member.id) }
                )
            }
        }
    }
}

@Composable
private fun DashboardMemberRow(
    member: EqubMember,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dashboard_member_card_${member.memberId}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CardOutline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${member.serial}. ${member.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${member.memberId} • ${member.phone} • ${member.paidDaysCount}/180 መዓልቲ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BalanceText(balance = member.balance, fontSize = 15.sp)
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
