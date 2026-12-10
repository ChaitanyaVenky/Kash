package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BankAccount
import com.example.data.CommitmentFrequency
import com.example.data.CommitmentKind
import com.example.data.CreditCardMeta
import com.example.data.LinkedSourceType
import com.example.data.RecurringCommitment
import com.example.ui.CommitmentUiItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VaultCard
import com.example.ui.components.VaultIconBadge
import com.example.ui.components.VaultPillChip
import com.example.ui.components.VaultPrimaryButton
import com.example.ui.components.vaultTextFieldColors
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.VaultTheme
import com.example.util.Formatters
import java.util.Calendar

@Composable
fun CommitmentsScreen(
    commitments: List<CommitmentUiItem>,
    bankAccounts: List<BankAccount>,
    creditCards: List<CreditCardMeta>,
    onSaveCommitment: (RecurringCommitment) -> Unit,
    onDeleteCommitment: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    var editingItem by remember { mutableStateOf<RecurringCommitment?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var kindFilter by remember { mutableStateOf<CommitmentKind?>(null) }

    val filteredCommitments = remember(commitments, kindFilter) {
        if (kindFilter == null) commitments else commitments.filter { it.commitment.kind == kindFilter }
    }

    val monthlyTotal = commitments.sumOf { item ->
        if (item.commitment.frequency == CommitmentFrequency.MONTHLY) {
            item.commitment.amount
        } else {
            item.commitment.amount / 12.0
        }
    }
    val dueSoonCount = commitments.count { it.isDueSoon }
    val lowBalanceCount = commitments.count { it.isLowBalance }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvas,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            VaultFab(
                icon = Icons.Filled.Add,
                contentDescription = "Add EMI or Subscription",
                onClick = {
                    editingItem = null
                    showEditor = true
                },
                modifier = Modifier.testTag("add_commitment_fab")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionHeader(
                        title = "EMIs & Bills",
                        subtitle = "100% OFFLINE · AUTO-TRACKED COMMITMENTS",
                        trailing = {
                            StatusBadge(
                                text = "LOCAL VAULT",
                                containerColor = colors.brandSoft,
                                contentColor = colors.brand
                            )
                        }
                    )
                }

                // Hero Summary Card with Segmented Filter (Stitch Obsidian Mint)
                item {
                    VaultCard(
                        modifier = Modifier.fillMaxWidth(),
                        heroGlow = true,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "MONTHLY COMMITMENTS",
                                        style = MonoMicroLabelStyle.copy(fontSize = 10.5.sp),
                                        color = colors.inkMuted
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = Formatters.formatInr(monthlyTotal, showDecimals = false),
                                            style = MonoTabularStyle.copy(
                                                fontSize = 32.sp,
                                                lineHeight = 38.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-1.0).sp
                                            ),
                                            color = colors.ink
                                        )
                                        Text(
                                            text = " /mo",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkMuted,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }
                                if (lowBalanceCount > 0) {
                                    StatusBadge(
                                        text = "$lowBalanceCount SHORTFALL",
                                        containerColor = colors.negativeSoft,
                                        contentColor = colors.negative
                                    )
                                } else {
                                    StatusBadge(
                                        text = "${commitments.size} ACTIVE · $dueSoonCount DUE SOON",
                                        containerColor = colors.brandSoft,
                                        contentColor = colors.brand
                                    )
                                }
                            }

                            // 3-way segmented filter: All / EMIs / Subscriptions
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.well)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    null to "All",
                                    CommitmentKind.EMI to "EMIs",
                                    CommitmentKind.SUBSCRIPTION to "Subscriptions"
                                ).forEach { (kind, label) ->
                                    val selected = kindFilter == kind
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) colors.card else Color.Transparent)
                                            .border(
                                                width = if (selected) 1.dp else 0.dp,
                                                color = if (selected) colors.border else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { kindFilter = kind }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) colors.ink else colors.inkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredCommitments.isEmpty()) {
                    item {
                        VaultCard(
                            modifier = Modifier.fillMaxWidth(),
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(22.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VaultIconBadge(
                                    icon = Icons.Filled.EventRepeat,
                                    contentDescription = "No EMIs or Subscriptions",
                                    containerColor = colors.warningSoft,
                                    iconTint = colors.warning,
                                    size = 46.dp
                                )
                                Text(
                                    text = "No Recurring Commitments",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.ink
                                )
                                Text(
                                    text = "Track monthly or yearly loans, EMIs, and subscriptions. Daily WorkManager alerts warn you before due dates if your linked account is short.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                VaultPrimaryButton(
                                    text = "Add EMI or Subscription",
                                    onClick = {
                                        editingItem = null
                                        showEditor = true
                                    },
                                    modifier = Modifier.testTag("empty_add_commitment_button")
                                )
                            }
                        }
                    }
                } else {
                    items(filteredCommitments, key = { "commitment_${it.commitment.id}" }) { item ->
                        CommitmentCard(
                            item = item,
                            onClick = {
                                editingItem = item.commitment
                                showEditor = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        CommitmentEditorDialog(
            existing = editingItem,
            bankAccounts = bankAccounts,
            creditCards = creditCards,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveCommitment(saved)
                showEditor = false
            },
            onDelete = { id ->
                onDeleteCommitment(id)
                showEditor = false
            }
        )
    }
}

@Composable
private fun CommitmentCard(
    item: CommitmentUiItem,
    onClick: () -> Unit
) {
    val colors = VaultTheme.colors
    val c = item.commitment
    val isEmi = c.kind == CommitmentKind.EMI

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("commitment_card_${c.id}"),
        borderColor = if (item.isLowBalance) colors.negative else colors.border,
        shadowOffset = 2.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VaultIconBadge(
                    icon = if (isEmi) Icons.Filled.Payments else Icons.Filled.Subscriptions,
                    contentDescription = c.kind.displayName,
                    containerColor = if (isEmi) colors.brandSoft else colors.warningSoft,
                    iconTint = if (isEmi) colors.brand else colors.warning,
                    size = 42.dp
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        StatusBadge(
                            text = if (isEmi) "EMI" else "SUB",
                            containerColor = colors.well,
                            contentColor = colors.inkMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${c.frequency.displayName.uppercase()} · ${item.linkedLabel.uppercase()}",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = Formatters.formatInr(c.amount, showDecimals = false),
                    style = MonoTabularStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                    color = colors.ink
                )
            }

            HorizontalDivider(thickness = 1.dp, color = colors.hairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DUE ${Formatters.formatDate(c.nextDueDateEpochMs).uppercase()}",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.inkMuted
                    )
                    val reminderText = when (val d = c.reminderDaysBefore) {
                        null -> "REMINDER OFF"
                        0 -> "ALERT · SAME DAY"
                        1 -> "ALERT · 1D BEFORE"
                        else -> "ALERT · ${d}D BEFORE"
                    }
                    Text(
                        text = reminderText,
                        style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
                        color = if (c.reminderDaysBefore == null) colors.inkMuted else colors.brand
                    )
                }

                when {
                    item.isLowBalance -> StatusBadge(
                        text = "INSUFFICIENT FUNDS",
                        containerColor = colors.negativeSoft,
                        contentColor = colors.negative
                    )
                    item.daysUntilDue < 0 -> StatusBadge(
                        text = Formatters.formatDueLabel(item.daysUntilDue),
                        containerColor = colors.negativeSoft,
                        contentColor = colors.negative
                    )
                    item.isDueSoon -> StatusBadge(
                        text = Formatters.formatDueLabel(item.daysUntilDue),
                        containerColor = colors.warningSoft,
                        contentColor = colors.warning
                    )
                    else -> StatusBadge(
                        text = Formatters.formatDueLabel(item.daysUntilDue),
                        containerColor = colors.well,
                        contentColor = colors.inkMuted
                    )
                }
            }

            if (item.isLowBalance && item.linkedBalance != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.negativeSoft)
                        .border(BorderStroke(1.dp, colors.negative.copy(alpha = 0.6f)), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Low Balance Warning",
                        tint = colors.negative,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Balance ${Formatters.formatInr(item.linkedBalance, false)} · Short by ${Formatters.formatInr(c.amount - item.linkedBalance, false)}",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.negative
                    )
                }
            }
        }
    }
}

@Composable
private fun CommitmentEditorDialog(
    existing: RecurringCommitment?,
    bankAccounts: List<BankAccount>,
    creditCards: List<CreditCardMeta>,
    onDismiss: () -> Unit,
    onSave: (RecurringCommitment) -> Unit,
    onDelete: (Long) -> Unit
) {
    val colors = VaultTheme.colors
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var amountText by remember(existing) {
        mutableStateOf(
            existing?.amount?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var kind by remember(existing) { mutableStateOf(existing?.kind ?: CommitmentKind.EMI) }
    var frequency by remember(existing) {
        mutableStateOf(existing?.frequency ?: CommitmentFrequency.MONTHLY)
    }
    var daysUntilDueText by remember(existing) {
        val days = existing?.let { Formatters.daysUntilDue(it.nextDueDateEpochMs).coerceAtLeast(0) } ?: 2
        mutableStateOf(days.toString())
    }
    var selectedSourceType by remember(existing) {
        mutableStateOf(existing?.linkedSourceType ?: LinkedSourceType.UNLINKED)
    }
    var selectedSourceId by remember(existing) {
        mutableStateOf(existing?.linkedSourceId)
    }
    var reminderDaysBefore by remember(existing) {
        mutableStateOf(if (existing == null) 1 else existing.reminderDaysBefore)
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "Add Commitment" else "Edit Commitment",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                if (existing != null) {
                    TextButton(
                        onClick = { onDelete(existing.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.negative)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Commitment",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CommitmentKind.entries.forEach { k ->
                        VaultPillChip(
                            label = k.displayName.uppercase(),
                            selected = kind == k,
                            onClick = { kind = k },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (e.g. Home Loan / Netflix)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("commitment_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("commitment_amount_input")
                    )
                    OutlinedTextField(
                        value = daysUntilDueText,
                        onValueChange = { daysUntilDueText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Due (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("commitment_due_days_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CommitmentFrequency.entries.forEach { freq ->
                        VaultPillChip(
                            label = freq.displayName.uppercase(),
                            selected = frequency == freq,
                            onClick = { frequency = freq },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "NOTIFICATION REMINDER",
                    style = MonoMicroLabelStyle,
                    color = colors.inkMuted
                )
                val reminderOptions = remember {
                    listOf(
                        null to "OFF",
                        0 to "SAME DAY",
                        1 to "1D BEFORE",
                        3 to "3D BEFORE",
                        5 to "5D BEFORE"
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reminderOptions.forEach { (days, label) ->
                        VaultPillChip(
                            label = label,
                            selected = reminderDaysBefore == days,
                            onClick = { reminderDaysBefore = days }
                        )
                    }
                }

                Text(
                    text = "LINKED PAYMENT SOURCE",
                    style = MonoMicroLabelStyle,
                    color = colors.inkMuted
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VaultPillChip(
                        label = "UNLINKED",
                        selected = selectedSourceType == LinkedSourceType.UNLINKED,
                        onClick = {
                            selectedSourceType = LinkedSourceType.UNLINKED
                            selectedSourceId = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    bankAccounts.forEach { bank ->
                        VaultPillChip(
                            label = "${bank.bankName.uppercase()} XX${bank.last4Digits} · ${Formatters.formatCompactInr(bank.currentBalance)}",
                            selected = selectedSourceType == LinkedSourceType.BANK && selectedSourceId == bank.id,
                            onClick = {
                                selectedSourceType = LinkedSourceType.BANK
                                selectedSourceId = bank.id
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    creditCards.forEach { card ->
                        VaultPillChip(
                            label = "${card.cardName.uppercase()} CARD · XX${card.last4Digits}",
                            selected = selectedSourceType == LinkedSourceType.CARD && selectedSourceId == card.id,
                            onClick = {
                                selectedSourceType = LinkedSourceType.CARD
                                selectedSourceId = card.id
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.negative
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (name.isBlank()) {
                        errorMsg = "Enter a name."
                        return@Button
                    }
                    if (amt == null || amt <= 0.0) {
                        errorMsg = "Enter a valid positive amount."
                        return@Button
                    }
                    val dueDays = (daysUntilDueText.toIntOrNull() ?: 1).coerceIn(0, 365)
                    val dueCal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, dueDays)
                    }

                    onSave(
                        RecurringCommitment(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            kind = kind,
                            amount = amt,
                            frequency = frequency,
                            nextDueDateEpochMs = dueCal.timeInMillis,
                            linkedSourceType = selectedSourceType,
                            linkedSourceId = selectedSourceId,
                            isAutoDetected = existing?.isAutoDetected ?: false,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                            reminderDaysBefore = reminderDaysBefore
                        )
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.pillActiveBg,
                    contentColor = colors.pillActiveText
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_commitment_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", color = colors.inkMuted)
            }
        }
    )
}
