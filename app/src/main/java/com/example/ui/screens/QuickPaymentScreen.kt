package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EqubMember
import com.example.security.FormatUtils
import com.example.ui.components.BalanceText
import com.example.ui.components.SectionHeader
import com.example.ui.components.balanceContainerColor
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkGreenDeep
import com.example.ui.theme.DarkGreenPrimary
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.SoftGreenContainer

@Composable
fun QuickPaymentScreen(
    members: List<EqubMember>,
    onBack: () -> Unit,
    onSavePayment: (memberDbId: Long, day: Int, amount: Long, onDone: () -> Unit) -> Unit,
    onAddMemberClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedMemberId by remember { mutableStateOf<Long?>(members.firstOrNull()?.id) }
    val selectedMember = members.firstOrNull { it.id == selectedMemberId } ?: members.firstOrNull()

    var selectedDay by remember { mutableIntStateOf(selectedMember?.nextEmptyDay() ?: 1) }
    var amountText by remember { mutableStateOf(selectedMember?.dailyRate?.toString() ?: "") }
    var showMemberPicker by remember { mutableStateOf(false) }
    var showDayGridPicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedMember?.id) {
        if (selectedMember != null) {
            selectedMemberId = selectedMember.id
            val nextDay = selectedMember.nextEmptyDay()
            selectedDay = nextDay
            val existing = selectedMember.days[nextDay] ?: 0L
            amountText = if (existing > 0L) existing.toString() else selectedMember.dailyRate.toString()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("quick_payment_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ተመለስ"
                    )
                }
                SectionHeader(
                    title = "ቅልጡፍ ክፍሊት (መዓልቲ 1–180)",
                    subtitle = "ኣባልን መዓልትን መሪፅኩም ብቅልጡፍ መዝግቡ",
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedMember == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("ዝተመዝገበ ኣባል የለን", fontWeight = FontWeight.Bold)
                        Button(onClick = onAddMemberClick) {
                            Text("ሓድሽ ኣባል ወስኽ")
                        }
                    }
                }
                return@Column
            }

            // 1. Member Selector Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showMemberPicker = true }
                    .testTag("quick_payment_member_selector"),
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
                            color = SoftGreenContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = DarkGreenPrimary,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "1. ኣባል ምረፅ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${selectedMember.serial}. ${selectedMember.name} (${selectedMember.memberId})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ማዓልታዊ: ${FormatUtils.formatBirr(selectedMember.dailyRate)} • ዝተኣከበ: ${FormatUtils.formatBirr(selectedMember.collected)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "ኣባል ቀይር",
                        tint = DarkGreenPrimary
                    )
                }
            }

            // 2. Day Selector Card (1 to 180)
            val existingForDay = selectedMember.days[selectedDay] ?: 0L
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "2. መዓልቲ ምረፅ (1–180)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ዝቕፅል ባዶ መዓልቲ፡ መዓልቲ ${selectedMember.nextEmptyDay()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkGreenPrimary
                            )
                        }
                        OutlinedButton(
                            onClick = { showDayGridPicker = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_day_grid_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("ሰንጠረዥ 1-180")
                        }
                    }

                    Surface(
                        color = SoftGreenContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { showDayGridPicker = true }
                            .testTag("selected_day_pill")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "መዓልቲ $selectedDay / 180",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreenDeep
                            )
                        }
                    }

                    if (existingForDay > 0L) {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GoldHighlight.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "መዘኻኸሪ፡ ኣብ መዓልቲ $selectedDay ድሮ ${FormatUtils.formatBirr(existingForDay)} ተኸፊሉ ኣሎ። ምዕቃብ ነዚ መጠን ክቕይሮ እዩ።",
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkGreenDeep,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // 3. Amount Card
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
                        text = "3. መጠን ክፍሊት (ብር)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ዝኽፈል መጠን (ብር)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_payment_amount_input")
                    )

                    // Live Preview of New Balance
                    val enteredAmount = amountText.toLongOrNull() ?: 0L
                    val simulatedCollected = (selectedMember.collected - existingForDay) + enteredAmount
                    val simulatedBalance = (simulatedCollected - selectedMember.taken) - selectedMember.serviceFee

                    Surface(
                        color = balanceContainerColor(simulatedBalance),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ሓድሽ ዝተኣከበ ብር፡", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = FormatUtils.formatBirr(simulatedCollected),
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreenPrimary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ሓድሽ Balance ብር፡", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                BalanceText(balance = simulatedBalance, fontSize = 16.sp, showPlusSign = true)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    onSavePayment(selectedMember.id, selectedDay, amount) {
                        val updatedNext = (selectedDay + 1).coerceAtMost(180)
                        selectedDay = updatedNext
                        val nextExisting = selectedMember.days[updatedNext] ?: 0L
                        amountText = if (nextExisting > 0L) nextExisting.toString() else selectedMember.dailyRate.toString()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_quick_payment_button")
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "ክፍሊት ዓቅብ (መዓልቲ $selectedDay)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showMemberPicker) {
        MemberPickerDialog(
            members = members,
            onDismiss = { showMemberPicker = false },
            onSelect = { chosen ->
                selectedMemberId = chosen.id
                val nextDay = chosen.nextEmptyDay()
                selectedDay = nextDay
                val existing = chosen.days[nextDay] ?: 0L
                amountText = if (existing > 0L) existing.toString() else chosen.dailyRate.toString()
                showMemberPicker = false
            }
        )
    }

    if (showDayGridPicker && selectedMember != null) {
        DayGridPickerDialog(
            member = selectedMember,
            currentSelectedDay = selectedDay,
            onDismiss = { showDayGridPicker = false },
            onSelectDay = { day ->
                selectedDay = day
                val existing = selectedMember.days[day] ?: 0L
                amountText = if (existing > 0L) existing.toString() else selectedMember.dailyRate.toString()
                showDayGridPicker = false
            }
        )
    }
}

@Composable
private fun MemberPickerDialog(
    members: List<EqubMember>,
    onDismiss: () -> Unit,
    onSelect: (EqubMember) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(members, query) {
        val q = query.trim()
        if (q.isEmpty()) members
        else members.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.memberId.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ኣባል ምረፅ", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ሽም ወይ መፍለይ ቁፅሪ...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { member ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(member) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CardOutline),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${member.serial}. ${member.name}",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${member.memberId} • ${member.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BalanceText(balance = member.balance, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ዕፀው")
            }
        }
    )
}

@Composable
private fun DayGridPickerDialog(
    member: EqubMember,
    currentSelectedDay: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    val days = remember { (1..180).toList() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("መዓልቲ ምረፅ (${member.name})", fontWeight = FontWeight.Bold) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 54.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(days, key = { it }) { day ->
                    val paid = (member.days[day] ?: 0L) > 0L
                    val selected = day == currentSelectedDay
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    selected -> DarkGreenPrimary
                                    paid -> SoftGreenContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected || paid) DarkGreenPrimary else CardOutline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectDay(day) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.toString(),
                            fontWeight = FontWeight.Bold,
                            color = when {
                                selected -> Color.White
                                paid -> DarkGreenPrimary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ዕፀው")
            }
        }
    )
}
