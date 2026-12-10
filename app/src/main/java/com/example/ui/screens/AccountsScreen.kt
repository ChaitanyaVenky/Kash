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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountType
import com.example.data.BankAccount
import com.example.data.IndianBankDirectory
import com.example.data.IndianBankInfo
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VaultCard
import com.example.ui.components.VaultIconBadge
import com.example.ui.components.VaultOutlineButton
import com.example.ui.components.VaultPrimaryButton
import com.example.ui.components.vaultTextFieldColors
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.VaultTheme
import com.example.util.Formatters

@Composable
fun AccountsScreen(
    accounts: List<BankAccount>,
    totalNetBalance: Double,
    hasSmsPermission: Boolean,
    isSyncingSms: Boolean,
    onSyncSms: () -> Unit,
    onRequestSmsPermission: () -> Unit,
    onSaveAccount: (BankAccount) -> Unit,
    onAdjustBalance: (Long, Double) -> Unit,
    onDeleteAccount: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    var editingAccount by remember { mutableStateOf<BankAccount?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var quickBalanceAccount by remember { mutableStateOf<BankAccount?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvas,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            VaultFab(
                icon = Icons.Filled.Add,
                contentDescription = "Add Bank Account",
                onClick = {
                    editingAccount = null
                    showEditor = true
                },
                modifier = Modifier.testTag("add_bank_account_fab")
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
                        title = "Bank Accounts",
                        trailing = {
                            if (hasSmsPermission) {
                                VaultOutlineButton(
                                    text = if (isSyncingSms) "Syncing..." else "SMS Sync",
                                    icon = Icons.Filled.Sync,
                                    enabled = !isSyncingSms,
                                    onClick = onSyncSms,
                                    containerColor = colors.skySoft,
                                    contentColor = colors.sky
                                )
                            } else {
                                VaultOutlineButton(
                                    text = "Allow SMS",
                                    icon = Icons.Filled.Sync,
                                    onClick = onRequestSmsPermission,
                                    containerColor = colors.skySoft,
                                    contentColor = colors.sky
                                )
                            }
                        }
                    )
                }

                // Hero Net Bank Balance Card (Stitch Obsidian Mint)
                item {
                    VaultCard(
                        modifier = Modifier.fillMaxWidth(),
                        heroGlow = true,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "NET BANK BALANCE",
                                    style = MonoMicroLabelStyle.copy(fontSize = 10.5.sp),
                                    color = colors.inkMuted
                                )
                                StatusBadge(
                                    text = "OFFLINE",
                                    containerColor = colors.well,
                                    contentColor = colors.brand
                                )
                            }
                            Text(
                                text = Formatters.formatInr(totalNetBalance, showDecimals = false),
                                style = MonoTabularStyle.copy(
                                    fontSize = 34.sp,
                                    lineHeight = 40.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1.0).sp
                                ),
                                color = colors.ink
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.brand)
                                )
                                Text(
                                    text = "${accounts.size} Indian ${if (accounts.size == 1) "Account" else "Accounts"} Linked · Local SMS Sync",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkMuted
                                )
                            }
                        }
                    }
                }

                if (accounts.isEmpty()) {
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
                                    icon = Icons.Filled.AccountBalance,
                                    contentDescription = "No Bank Accounts",
                                    containerColor = colors.brandSoft,
                                    iconTint = colors.brand,
                                    size = 46.dp
                                )
                                Text(
                                    text = "No Bank Accounts Yet",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.ink
                                )
                                Text(
                                    text = "Auto-detect your accounts directly from local bank SMS, or pick your bank from our searchable list.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkMuted,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                VaultPrimaryButton(
                                    text = "Select Bank",
                                    onClick = {
                                        editingAccount = null
                                        showEditor = true
                                    },
                                    modifier = Modifier.testTag("empty_add_account_button")
                                )
                            }
                        }
                    }
                } else {
                    items(accounts, key = { "bank_${it.id}" }) { account ->
                        BankAccountCard(
                            account = account,
                            onClick = {
                                editingAccount = account
                                showEditor = true
                            },
                            onQuickAdjustBalance = {
                                quickBalanceAccount = account
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        BankAccountEditorDialog(
            existing = editingAccount,
            onDismiss = { showEditor = false },
            onSave = { saved ->
                onSaveAccount(saved)
                showEditor = false
            },
            onDelete = { id ->
                onDeleteAccount(id)
                showEditor = false
            }
        )
    }

    quickBalanceAccount?.let { acct ->
        QuickBalanceAdjustDialog(
            account = acct,
            onDismiss = { quickBalanceAccount = null },
            onConfirm = { newBalance ->
                onAdjustBalance(acct.id, newBalance)
                quickBalanceAccount = null
            }
        )
    }
}

@Composable
private fun BankMonogramBadge(
    bankName: String,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val bankInfo = remember(bankName) { IndianBankDirectory.findByName(bankName) }
    val code = remember(bankName) { IndianBankDirectory.badgeCodeFor(bankName) }
    val tint = bankInfo?.accentColor ?: colors.brand
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(shape)
            .background(tint.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
            .border(BorderStroke(1.25.dp, tint.copy(alpha = 0.7f)), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code.take(4),
            style = MonoMicroLabelStyle.copy(
                fontSize = if (code.length >= 4) 9.sp else 10.5.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = if (colors.isDark) colors.ink else tint,
            maxLines = 1
        )
    }
}

@Composable
private fun BankAccountCard(
    account: BankAccount,
    onClick: () -> Unit,
    onQuickAdjustBalance: () -> Unit
) {
    val colors = VaultTheme.colors

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_account_card_${account.id}"),
        shadowOffset = 2.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BankMonogramBadge(bankName = account.bankName)

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.nickname.ifBlank { account.bankName },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${account.bankName.uppercase()} · XX${account.last4Digits}",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.5.sp),
                        color = colors.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = Formatters.formatInr(account.currentBalance, showDecimals = false),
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
                Text(
                    text = "UPDATED VIA LOCAL SMS",
                    style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
                    color = colors.inkMuted
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.well)
                        .border(BorderStroke(1.dp, colors.border), RoundedCornerShape(6.dp))
                        .clickable(onClick = onQuickAdjustBalance)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Adjust Balance",
                        tint = colors.brand,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "ADJUST BALANCE",
                        style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
                        color = colors.brand
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickBalanceAdjustDialog(
    account: BankAccount,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val colors = VaultTheme.colors
    var balanceText by remember(account) {
        mutableStateOf(
            if (account.currentBalance % 1.0 == 0.0) {
                account.currentBalance.toLong().toString()
            } else {
                account.currentBalance.toString()
            }
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = RoundedCornerShape(16.dp),
        title = {
            Column {
                Text("Adjust Balance", style = MaterialTheme.typography.titleLarge, color = colors.ink)
                Text(
                    text = "${account.bankName.uppercase()} · XX${account.last4Digits}",
                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                    color = colors.inkMuted
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "If your real bank balance differs from local SMS tracking, enter the current balance below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted
                )
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it },
                    label = { Text("Current Balance (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(text = errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.negative)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = balanceText.toDoubleOrNull()
                    if (parsed == null) {
                        errorMsg = "Enter a valid amount."
                        return@Button
                    }
                    onConfirm(parsed)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.pillActiveBg,
                    contentColor = colors.pillActiveText
                ),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel", color = colors.inkMuted)
            }
        }
    )
}

@Composable
private fun BankPickerDialog(
    initialSelection: String,
    onDismiss: () -> Unit,
    onSelectBank: (String) -> Unit
) {
    val colors = VaultTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    val filteredBanks = remember(searchQuery) { IndianBankDirectory.search(searchQuery) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = RoundedCornerShape(16.dp),
        title = {
            Column {
                Text("Select Bank", style = MaterialTheme.typography.titleLarge, color = colors.ink)
                Text(
                    text = "SEARCH OR PICK FROM POPULAR INDIAN BANKS",
                    style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
                    color = colors.inkMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search bank name (HDFC, SBI, Axis...)", color = colors.inkMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search Banks",
                            tint = colors.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = colors.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (searchQuery.isBlank()) {
                        item {
                            Text(
                                text = "POPULAR BANKS",
                                style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                                color = colors.inkMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val popularRows = remember { IndianBankDirectory.popularBanks.chunked(3) }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                popularRows.forEach { rowBanks ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowBanks.forEach { bank ->
                                            PopularBankTile(
                                                bank = bank,
                                                isSelected = bank.name.equals(initialSelection, ignoreCase = true),
                                                onClick = { onSelectBank(bank.name) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(3 - rowBanks.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "ALL BANKS",
                                style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                                color = colors.inkMuted
                            )
                        }
                    }

                    items(filteredBanks, key = { it.name }) { bank ->
                        val selected = bank.name.equals(initialSelection, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) colors.brandSoft else colors.well)
                                .border(
                                    BorderStroke(1.dp, if (selected) colors.brand else colors.hairline),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectBank(bank.name) }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BankMonogramBadge(
                                bankName = bank.name,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = bank.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = colors.inkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (searchQuery.isNotBlank() && filteredBanks.none { it.name.equals(searchQuery.trim(), ignoreCase = true) }) {
                        item {
                            VaultOutlineButton(
                                text = "Use \"${searchQuery.trim()}\"",
                                onClick = { onSelectBank(searchQuery.trim()) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.inkMuted)
            }
        }
    )
}

@Composable
private fun PopularBankTile(
    bank: IndianBankInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) colors.brandSoft else colors.well)
            .border(BorderStroke(1.25.dp, if (isSelected) colors.brand else colors.hairline), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BankMonogramBadge(bankName = bank.name, modifier = Modifier.size(34.dp))
        Text(
            text = bank.shortCode,
            style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BankAccountEditorDialog(
    existing: BankAccount?,
    onDismiss: () -> Unit,
    onSave: (BankAccount) -> Unit,
    onDelete: (Long) -> Unit
) {
    val colors = VaultTheme.colors
    var bankName by remember(existing) { mutableStateOf(existing?.bankName ?: "") }
    var nickname by remember(existing) { mutableStateOf(existing?.nickname ?: "") }
    var last4 by remember(existing) { mutableStateOf(existing?.last4Digits ?: "") }
    var balanceText by remember(existing) {
        mutableStateOf(
            existing?.currentBalance?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var showBankPicker by remember { mutableStateOf(false) }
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
                    text = if (existing == null) "Add Bank Account" else "Edit Account",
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
                            contentDescription = "Delete Account",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // PhonePe/CRED-style Bank Picker Selector Row
                Text(
                    text = "BANK",
                    style = MonoMicroLabelStyle,
                    color = colors.inkMuted
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.well)
                        .border(BorderStroke(1.5.dp, colors.border), RoundedCornerShape(10.dp))
                        .clickable { showBankPicker = true }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("account_bank_picker_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bankName.isNotBlank()) {
                        BankMonogramBadge(bankName = bankName, modifier = Modifier.size(32.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = bankName.ifBlank { "Search or select bank..." },
                        style = MaterialTheme.typography.titleSmall,
                        color = if (bankName.isBlank()) colors.inkMuted else colors.ink,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Choose Bank",
                        tint = colors.inkMuted
                    )
                }

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Nickname (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_nickname_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = last4,
                        onValueChange = { input ->
                            last4 = input.filter { it.isDigit() }.take(4)
                        },
                        label = { Text("Last 4") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("account_last4_input")
                    )
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { balanceText = it },
                        label = { Text("Balance (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("account_balance_input")
                    )
                }

                Text(
                    text = "Kash checks all added accounts directly from local SMS — no account type or manual cycle dates needed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted
                )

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
                    val trimmedBank = bankName.trim()
                    val balance = balanceText.toDoubleOrNull()
                    if (trimmedBank.isEmpty()) {
                        errorMsg = "Please select a bank."
                        return@Button
                    }
                    if (last4.length != 4) {
                        errorMsg = "Enter exact 4 digits."
                        return@Button
                    }
                    if (balance == null) {
                        errorMsg = "Enter a valid balance."
                        return@Button
                    }

                    onSave(
                        BankAccount(
                            id = existing?.id ?: 0L,
                            bankName = trimmedBank,
                            nickname = nickname.trim().ifBlank { trimmedBank },
                            last4Digits = last4,
                            currentBalance = balance,
                            accountType = existing?.accountType ?: AccountType.CHECKING,
                            expectedSalaryAmount = existing?.expectedSalaryAmount,
                            salaryWindowStartDay = existing?.salaryWindowStartDay,
                            salaryWindowEndDay = existing?.salaryWindowEndDay,
                            confirmedMonthlySalary = existing?.confirmedMonthlySalary,
                            lastSalaryConfirmedMonth = existing?.lastSalaryConfirmedMonth,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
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
                    .testTag("save_account_button")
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

    if (showBankPicker) {
        BankPickerDialog(
            initialSelection = bankName,
            onDismiss = { showBankPicker = false },
            onSelectBank = { chosen ->
                bankName = chosen
                if (nickname.isBlank()) {
                    nickname = chosen
                }
                showBankPicker = false
            }
        )
    }
}
