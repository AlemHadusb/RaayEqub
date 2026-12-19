package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqubMember
import com.example.data.model.MemberFilter
import com.example.security.FormatUtils
import com.example.ui.components.BalanceText
import com.example.ui.components.SectionHeader
import com.example.ui.components.balanceContainerColor
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.NegativeRedContainer
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.PositiveGreenContainer
import com.example.ui.theme.SoftGreenContainer

@Composable
fun MembersScreen(
    allMembers: List<EqubMember>,
    filteredMembers: List<EqubMember>,
    searchQuery: String,
    activeFilter: MemberFilter,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (MemberFilter) -> Unit,
    onMemberClick: (Long) -> Unit,
    onAddMemberClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allCount = allMembers.size
    val negativeCount = allMembers.count { it.balance < 0L }
    val positiveCount = allMembers.count { it.balance > 0L }
    val zeroCount = allMembers.count { it.balance == 0L }
    val filteredTotalBalance = filteredMembers.sumOf { it.balance }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "ኣባላት ዕቁብ",
                    subtitle = "ብሽም፣ ስልኪ ወይ መፍለይ ቁፅሪ ድለዩ"
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("ሽም፣ ስልኪ ወይ መፍለይ ቁፅሪ ድለ...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "ድለ")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "ኣፅሪ")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("members_search_input")
                )

                // Four filter chips with live member counts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeFilter == MemberFilter.ALL,
                        onClick = { onFilterChange(MemberFilter.ALL) },
                        label = { Text("ኩሎም ($allCount)", fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkGreenPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_chip_all")
                    )

                    FilterChip(
                        selected = activeFilter == MemberFilter.NEGATIVE,
                        onClick = { onFilterChange(MemberFilter.NEGATIVE) },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("ኣሉታ (<0)", fontWeight = FontWeight.SemiBold)
                                Badge(
                                    containerColor = if (activeFilter == MemberFilter.NEGATIVE) Color.White else NegativeRed,
                                    contentColor = if (activeFilter == MemberFilter.NEGATIVE) NegativeRed else Color.White
                                ) {
                                    Text(negativeCount.toString())
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NegativeRedContainer.copy(alpha = 0.65f),
                            labelColor = NegativeRed,
                            selectedContainerColor = NegativeRed,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_chip_negative")
                    )

                    FilterChip(
                        selected = activeFilter == MemberFilter.POSITIVE,
                        onClick = { onFilterChange(MemberFilter.POSITIVE) },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("ኣወንታ (>0)", fontWeight = FontWeight.SemiBold)
                                Badge(
                                    containerColor = if (activeFilter == MemberFilter.POSITIVE) Color.White else PositiveGreen,
                                    contentColor = if (activeFilter == MemberFilter.POSITIVE) PositiveGreen else Color.White
                                ) {
                                    Text(positiveCount.toString())
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PositiveGreenContainer.copy(alpha = 0.8f),
                            labelColor = PositiveGreen,
                            selectedContainerColor = PositiveGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_chip_positive")
                    )

                    FilterChip(
                        selected = activeFilter == MemberFilter.ZERO,
                        onClick = { onFilterChange(MemberFilter.ZERO) },
                        label = { Text("ዜሮ (=0) ($zeroCount)", fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("filter_chip_zero")
                    )
                }

                // Compact summary strip showing total Balance of currently filtered list
                Surface(
                    color = balanceContainerColor(filteredTotalBalance),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ድምር Balance (${filteredMembers.size} ኣባላት)፡",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        BalanceText(
                            balance = filteredTotalBalance,
                            fontSize = 16.sp,
                            showPlusSign = true,
                            modifier = Modifier.testTag("filtered_total_balance")
                        )
                    }
                }
            }

            if (filteredMembers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonSearch,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "ዝተረኸበ ኣባል የለን",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "መድለዪ ወይ መምረፂ (Filter) ቀይርኩም ፈትኑ።",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredMembers, key = { it.id }) { member ->
                        MemberListCard(
                            member = member,
                            onClick = { onMemberClick(member.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddMemberClick,
            containerColor = DarkGreenPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_member_fab")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "ሓድሽ ኣባል ወስኽ")
        }
    }
}

@Composable
private fun MemberListCard(
    member: EqubMember,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("member_card_${member.memberId}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CardOutline),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = SoftGreenContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "#${member.serial}",
                            color = DarkGreenPrimary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${member.memberId} • ${member.phone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "መዝገብ ክፈት",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ዝተኣከበ: ${FormatUtils.formatBirr(member.collected)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "መዓልቲ: ${member.paidDaysCount}/180",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BalanceText(balance = member.balance, fontSize = 15.sp)
            }
        }
    }
}
