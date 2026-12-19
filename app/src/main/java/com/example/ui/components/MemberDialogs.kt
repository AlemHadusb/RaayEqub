package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.EqubMember
import com.example.security.FormatUtils
import com.example.ui.theme.NegativeRed

@Composable
fun MemberFormDialog(
    title: String,
    initialSerial: Int,
    initialName: String = "",
    initialMemberId: String,
    initialPhone: String = "",
    initialDailyRate: Long = 10_000L,
    initialTaken: Long = 0L,
    initialServiceFee: Long = 0L,
    onDismiss: () -> Unit,
    onConfirm: (
        serial: Int,
        name: String,
        memberId: String,
        phone: String,
        dailyRate: Long,
        taken: Long,
        serviceFee: Long
    ) -> Unit
) {
    var serialText by remember { mutableStateOf(initialSerial.toString()) }
    var name by remember { mutableStateOf(initialName) }
    var memberId by remember { mutableStateOf(initialMemberId) }
    var phone by remember { mutableStateOf(initialPhone) }
    var dailyRateText by remember { mutableStateOf(initialDailyRate.toString()) }
    var takenText by remember { mutableStateOf(initialTaken.toString()) }
    var serviceFeeText by remember { mutableStateOf(initialServiceFee.toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serialText,
                        onValueChange = { serialText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ተራ ቁፅሪ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.4f)
                            .testTag("member_serial_input")
                    )
                    OutlinedTextField(
                        value = memberId,
                        onValueChange = { memberId = it.uppercase() },
                        label = { Text("መፍለይ ቁፅሪ") },
                        placeholder = { Text("RQ-02") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("member_id_input")
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ሙሉእ ሽም") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("ስልኪ") },
                    placeholder = { Text("09...") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_phone_input")
                )

                OutlinedTextField(
                    value = dailyRateText,
                    onValueChange = { dailyRateText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("ማዓልታዊ ክፍሊት (ብር)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_daily_rate_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = takenText,
                        onValueChange = { takenText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ዝወሰዶ ብር") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("member_taken_input")
                    )
                    OutlinedTextField(
                        value = serviceFeeText,
                        onValueChange = { serviceFeeText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ግልጋሎት ክፍሊት") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("member_service_fee_input")
                    )
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = NegativeRed,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = serialText.toIntOrNull()
                    val rate = dailyRateText.toLongOrNull() ?: 0L
                    val taken = takenText.toLongOrNull() ?: 0L
                    val fee = serviceFeeText.toLongOrNull() ?: 0L
                    when {
                        s == null || s <= 0 -> errorMsg = "ቅኑዕ ተራ ቁፅሪ የእትዉ።"
                        memberId.isBlank() -> errorMsg = "መፍለይ ቁፅሪ የእትዉ።"
                        name.isBlank() -> errorMsg = "ሙሉእ ሽም የእትዉ።"
                        phone.isBlank() -> errorMsg = "ስልኪ ቁፅሪ የእትዉ።"
                        rate <= 0L -> errorMsg = "ማዓልታዊ ክፍሊት ካብ 0 ክዓቢ ኣለዎ።"
                        else -> onConfirm(s, name.trim(), memberId.trim(), phone.trim(), rate, taken, fee)
                    }
                },
                modifier = Modifier.testTag("save_member_button")
            ) {
                Text("ዓቅብ")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_member_button")
            ) {
                Text("ስረዝ")
            }
        }
    )
}

@Composable
fun DayPaymentDialog(
    member: EqubMember,
    day: Int,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    val existingAmount = member.days[day] ?: 0L
    var amountText by remember {
        mutableStateOf(
            if (existingAmount > 0L) existingAmount.toString() else member.dailyRate.toString()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "መዓልቲ $day — ${member.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ማዓልታዊ ክፍሊት፡ ${FormatUtils.formatBirr(member.dailyRate)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("ዝተኸፈለ መጠን (ብር)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("day_payment_amount_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { amountText = member.dailyRate.toString() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("1x")
                    }
                    OutlinedButton(
                        onClick = { amountText = (member.dailyRate * 2).toString() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("2x")
                    }
                    OutlinedButton(
                        onClick = { amountText = "0" },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("0 ብር")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    onSave(amount)
                },
                modifier = Modifier.testTag("confirm_day_payment_button")
            ) {
                Text("ኣፅድቕ")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (existingAmount > 0L) {
                    TextButton(
                        onClick = { onSave(0L) },
                        colors = ButtonDefaults.textButtonColors(contentColor = NegativeRed)
                    ) {
                        Text("ኣጥፍእ")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("ዕፀው")
                }
            }
        }
    )
}

@Composable
fun EditTakenAndFeeDialog(
    member: EqubMember,
    onDismiss: () -> Unit,
    onSave: (taken: Long, serviceFee: Long) -> Unit
) {
    var takenText by remember { mutableStateOf(member.taken.toString()) }
    var feeText by remember { mutableStateOf(member.serviceFee.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ዝወሰዶን ግልጋሎትን — ${member.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = takenText,
                    onValueChange = { takenText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("መጠን ብር ዝወሰዶ (ብር)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_taken_input")
                )
                OutlinedTextField(
                    value = feeText,
                    onValueChange = { feeText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("ግልጋሎት ክፍሊት (ብር)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_fee_input")
                )
                val previewTaken = takenText.toLongOrNull() ?: 0L
                val previewFee = feeText.toLongOrNull() ?: 0L
                val previewBalance = (member.collected - previewTaken) - previewFee
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ሓድሽ Balance ብር፡", style = MaterialTheme.typography.bodyMedium)
                    BalanceText(balance = previewBalance)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        takenText.toLongOrNull() ?: 0L,
                        feeText.toLongOrNull() ?: 0L
                    )
                },
                modifier = Modifier.testTag("save_taken_fee_button")
            ) {
                Text("ዓቅብ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ስረዝ")
            }
        }
    )
}
