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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqubMember
import com.example.data.model.EqubSummary
import com.example.security.FormatUtils
import com.example.ui.components.BalanceText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTileCard
import com.example.ui.components.balanceContainerColor
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.NegativeRedContainer
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositiveGreenContainer
import com.example.ui.theme.SoftGreenContainer
import com.example.ui.theme.SoftOliveSurface

@Composable
fun ReportScreen(
    members: List<EqubMember>,
    summary: EqubSummary,
    onExportCsvClick: () -> Unit,
    onMemberClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "ፀብፃብን ሪፖርትን",
                    subtitle = "ሓፈሻዊ ሕሳብ 180 መዓልታዊ ዕቁብ"
                )
            }

            // Net Balance Hero Card
            item {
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
                            color = balanceContainerColor(summary.netBalance),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Balance ብር (ጠቕላላ)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                BalanceText(
                                    balance = summary.netBalance,
                                    fontSize = 22.sp,
                                    showPlusSign = true,
                                    modifier = Modifier.testTag("report_net_balance")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTileCard(
                                label = "በዝሒ ኣባል ዕቁብ",
                                value = "${summary.totalMembers} ኣባላት",
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ማዓልታዊ ኣታዊ (ድማር)",
                                value = FormatUtils.formatBirr(summary.totalDailyRate),
                                valueColor = DarkGreenPrimary,
                                containerColor = SoftGreenContainer.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTileCard(
                                label = "ግልጋሎት ክፍሊት",
                                value = FormatUtils.formatBirr(summary.totalServiceFee),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ዕለት (ኢትዮጵያ)",
                                value = FormatUtils.formatEthiopianDate(System.currentTimeMillis()),
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTileCard(
                                label = "ኣሉታ (<0)",
                                value = "${summary.negativeCount}",
                                valueColor = NegativeRed,
                                containerColor = NegativeRedContainer.copy(alpha = 0.55f),
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ኣወንታ (>0)",
                                value = "${summary.positiveCount}",
                                valueColor = PositiveGreen,
                                containerColor = PositiveGreenContainer.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f)
                            )
                            StatTileCard(
                                label = "ዜሮ (=0)",
                                value = "${summary.zeroCount}",
                                containerColor = SoftOliveSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Export CSV / Excel Button
            item {
                Button(
                    onClick = onExportCsvClick,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("export_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "ናብ CSV / Excel ኣውፅእ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Text(
                    text = "ዝርዝር ፀብፃብ ኣባላት",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(members, key = { it.id }) { member ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onMemberClick(member.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${member.serial}. ${member.name} (${member.memberId})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            BalanceText(balance = member.balance, fontSize = 15.sp, showPlusSign = true)
                        }
                        HorizontalDivider(color = CardOutline.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ዝተኣከበ: ${FormatUtils.formatNumber(member.collected)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "ዝወሰዶ: ${FormatUtils.formatNumber(member.taken)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "ግልጋሎት: ${FormatUtils.formatNumber(member.serviceFee)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
