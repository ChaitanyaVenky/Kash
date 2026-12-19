package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.data.CreditCardMeta
import com.example.security.BiometricAuthHelper
import com.example.security.ClipboardCountdownState
import com.example.security.CreditCardSecret
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VaultCard
import com.example.ui.components.VaultIconBadge
import com.example.ui.components.VaultOutlineButton
import com.example.ui.components.VaultPrimaryButton
import com.example.ui.components.VaultProgressBar
import com.example.ui.components.vaultTextFieldColors
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.VaultTheme
import com.example.util.Formatters

@Composable
fun CardVaultScreen(
    cards: List<CreditCardMeta>,
    unlockedSecrets: Map<Long, CreditCardSecret>,
    clipboardCountdown: ClipboardCountdownState?,
    onSaveCard: (CreditCardMeta, String, String, String) -> Unit,
    onDeleteCard: (Long) -> Unit,
    onRequestUnlockCard: (Long) -> Unit,
    onLockAllCards: () -> Unit,
    onCopyField: (String, String) -> Unit,
    onClearClipboardNow: () -> Unit,
    getExistingSecretForEdit: (Long) -> CreditCardSecret?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val colors = VaultTheme.colors

    // Enforce FLAG_SECURE while the Credit Card Vault screen is active
    DisposableEffect(activity) {
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    var editingCard by remember { mutableStateOf<CreditCardMeta?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    fun authenticateAndExecute(onAuthed: () -> Unit) {
        if (activity == null) {
            onAuthed()
            return
        }
        BiometricAuthHelper.authenticate(
            activity = activity,
            title = "Authenticate Card Vault",
            subtitle = "Verify identity to reveal encrypted card credentials.",
            onSuccess = {
                authErrorMessage = null
                onAuthed()
            },
            onError = { msg ->
                authErrorMessage = msg
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.canvas,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            VaultFab(
                icon = Icons.Filled.Add,
                contentDescription = "Add Credit Card",
                onClick = {
                    editingCard = null
                    showEditor = true
                },
                modifier = Modifier.testTag("add_credit_card_fab")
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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Card Vault",
                            trailing = {
                                if (unlockedSecrets.isNotEmpty()) {
                                    VaultOutlineButton(
                                        text = "Lock All",
                                        icon = Icons.Filled.Lock,
                                        onClick = onLockAllCards
                                    )
                                }
                            }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(colors.brandSoft)
                                .border(BorderStroke(1.dp, colors.brand.copy(alpha = 0.3f)), RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = "Keystore Protected",
                                tint = colors.brand,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "KEYSTORE ENCRYPTED · SCREENSHOT BLOCKED",
                                style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                                color = colors.brand,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Active 45-second Clipboard Auto-Clear Countdown Banner
                if (clipboardCountdown != null) {
                    item {
                        ClipboardCountdownBanner(
                            countdown = clipboardCountdown,
                            onClearNow = onClearClipboardNow
                        )
                    }
                }

                if (!authErrorMessage.isNullOrBlank()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.negativeSoft)
                                .border(BorderStroke(1.25.dp, colors.negative), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = authErrorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.negative
                            )
                        }
                    }
                }

                if (cards.isEmpty()) {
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
                                    icon = Icons.Filled.Shield,
                                    contentDescription = "Encrypted Credit Card Vault",
                                    containerColor = colors.brandSoft,
                                    iconTint = colors.brand,
                                    size = 46.dp
                                )
                                Text(
                                    text = "Hardware-Backed Card Vault",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.ink
                                )
                                Text(
                                    text = "PAN, expiry, and CVV stay strictly inside Android Keystore and never touch SQLite. Screenshots are blocked on this screen.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                VaultPrimaryButton(
                                    text = "Add Credit Card",
                                    onClick = {
                                        editingCard = null
                                        showEditor = true
                                    },
                                    modifier = Modifier.testTag("empty_add_card_button")
                                )
                            }
                        }
                    }
                } else {
                    items(cards, key = { "card_${it.id}" }) { card ->
                        val secret = unlockedSecrets[card.id]
                        CreditCardVaultCard(
                            card = card,
                            unlockedSecret = secret,
                            onRevealRequest = {
                                authenticateAndExecute {
                                    onRequestUnlockCard(card.id)
                                }
                            },
                            // Already authenticated when card is unlocked -> instant 1-tap Bitwarden copy
                            onCopyNumber = { number ->
                                onCopyField("Card Number", number)
                            },
                            onCopyExpiry = { expiry ->
                                onCopyField("Card Expiry", expiry)
                            },
                            onCopyCvv = { cvv ->
                                onCopyField("Card CVV", cvv)
                            },
                            onEdit = {
                                editingCard = card
                                showEditor = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        val current = editingCard
        val existingSecret = if (current != null && unlockedSecrets.containsKey(current.id)) {
            getExistingSecretForEdit(current.id)
        } else null

        CreditCardEditorDialog(
            existingMeta = current,
            existingSecret = existingSecret,
            isEditingLockedExisting = current != null && existingSecret == null,
            onDismiss = { showEditor = false },
            onSave = { meta, number, expiry, cvv ->
                onSaveCard(meta, number, expiry, cvv)
                showEditor = false
            },
            onDelete = { id ->
                onDeleteCard(id)
                showEditor = false
            }
        )
    }
}

@Composable
private fun ClipboardCountdownBanner(
    countdown: ClipboardCountdownState,
    onClearNow: () -> Unit
) {
    val colors = VaultTheme.colors
    val progress = countdown.secondsRemaining.toFloat() / countdown.totalSeconds.toFloat()

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clipboard_countdown_banner"),
        containerColor = colors.warningSoft,
        borderColor = colors.warning.copy(alpha = 0.45f),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = "Clipboard Auto-Clear Timer",
                        tint = colors.warning,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${countdown.label} clears in ${countdown.secondsRemaining}s",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.warning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                VaultOutlineButton(
                    text = "Clear Now",
                    onClick = onClearNow,
                    containerColor = colors.warning.copy(alpha = 0.16f),
                    contentColor = colors.warning
                )
            }
            VaultProgressBar(
                progress = progress,
                fillColor = colors.warning,
                height = 5.dp
            )
        }
    }
}

@Composable
private fun CreditCardVaultCard(
    card: CreditCardMeta,
    unlockedSecret: CreditCardSecret?,
    onRevealRequest: () -> Unit,
    onCopyNumber: (String) -> Unit,
    onCopyExpiry: (String) -> Unit,
    onCopyCvv: (String) -> Unit,
    onEdit: () -> Unit
) {
    val colors = VaultTheme.colors
    val usedAmount = (card.actualCreditLimit - card.availableCreditLimit).coerceAtLeast(0.0)
    val utilizationRatio = if (card.actualCreditLimit > 0.0) {
        (usedAmount / card.actualCreditLimit).toFloat().coerceIn(0f, 1f)
    } else 0f
    val utilizationPct = (utilizationRatio * 100).toInt()
    val isUnlocked = unlockedSecret != null
    var showUnmaskedNumbers by remember(card.id, isUnlocked) { mutableStateOf(isUnlocked) }

    VaultCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("credit_card_vault_item_${card.id}"),
        heroGlow = true,
        cornerRadius = 22.dp,
        borderColor = if (isUnlocked) colors.brand.copy(alpha = 0.55f) else colors.border,
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Metallic EMV Chip Icon
                    Box(
                        modifier = Modifier
                            .size(width = 42.dp, height = 30.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFD4AF37), Color(0xFF9E7B23))
                                )
                            )
                            .border(BorderStroke(1.dp, Color(0xFFFDE68A).copy(alpha = 0.45f)), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CreditCard,
                            contentDescription = "Credit Card",
                            tint = Color(0xFF2B2107),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = card.bankName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = colors.sky
                        )
                        Text(
                            text = card.cardName,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(
                        text = if (isUnlocked) "Unlocked" else "Locked",
                        containerColor = if (isUnlocked) colors.brandSoft else colors.well,
                        contentColor = if (isUnlocked) colors.brand else colors.inkMuted
                    )
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit Credit Card",
                            tint = colors.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Limit & Utilization Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Available ${Formatters.formatInr(card.availableCreditLimit, false)}",
                        style = MonoTabularStyle.copy(fontSize = 13.sp),
                        color = colors.positive
                    )
                    Text(
                        text = "Limit ${Formatters.formatInr(card.actualCreditLimit, false)}",
                        style = MonoTabularStyle.copy(fontSize = 13.sp),
                        color = colors.inkMuted
                    )
                }
                VaultProgressBar(
                    progress = utilizationRatio,
                    fillColor = when {
                        utilizationPct >= 75 -> colors.negative
                        utilizationPct >= 40 -> colors.warning
                        else -> colors.brand
                    },
                    height = 9.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "USED $utilizationPct% (${Formatters.formatCompactInr(usedAmount)})",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.inkMuted
                    )
                    Text(
                        text = "BILL D${card.billingCycleDay} · DUE D${card.paymentDueDay}",
                        style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                        color = colors.inkMuted
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = colors.hairline)

            // Sensitive Vault Section
            if (!isUnlocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "•••• •••• •••• ${card.last4Digits}",
                            style = MonoTabularStyle.copy(fontSize = 16.sp),
                            color = colors.ink
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "BIOMETRIC UNLOCK TO REVEAL",
                            style = MonoMicroLabelStyle.copy(fontSize = 9.5.sp),
                            color = colors.inkMuted
                        )
                    }
                    VaultPrimaryButton(
                        text = "Unlock",
                        icon = Icons.Filled.Fingerprint,
                        onClick = onRevealRequest,
                        modifier = Modifier.testTag("reveal_card_button_${card.id}")
                    )
                }
            } else {
                val secret = unlockedSecret
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = "KEYSTORE UNLOCKED",
                            containerColor = colors.positiveSoft,
                            contentColor = colors.positive
                        )
                        IconButton(onClick = { showUnmaskedNumbers = !showUnmaskedNumbers }) {
                            Icon(
                                imageVector = if (showUnmaskedNumbers) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showUnmaskedNumbers) "Hide Card Digits" else "Show Card Digits",
                                tint = colors.ink
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.well)
                            .border(BorderStroke(1.25.dp, colors.border), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (showUnmaskedNumbers) {
                                    Formatters.formatCardNumberSpaced(secret.fullCardNumber)
                                        .ifBlank { "Not stored" }
                                } else {
                                    "•••• •••• •••• ${card.last4Digits}"
                                },
                                style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                                color = colors.ink,
                                modifier = Modifier.testTag("revealed_card_number_${card.id}")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                Text(
                                    text = "EXP ${if (showUnmaskedNumbers) secret.expiryMmYy.ifBlank { "--/--" } else "••/••"}",
                                    style = MonoTabularStyle.copy(fontSize = 13.sp),
                                    color = colors.inkMuted
                                )
                                Text(
                                    text = "CVV ${if (showUnmaskedNumbers) secret.cvv.ifBlank { "---" } else "•••"}",
                                    style = MonoTabularStyle.copy(fontSize = 13.sp),
                                    color = colors.inkMuted
                                )
                            }
                        }
                    }

                    // 1-tap Copy Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VaultOutlineButton(
                            text = "Number",
                            icon = Icons.Filled.ContentCopy,
                            enabled = secret.fullCardNumber.isNotBlank(),
                            onClick = { onCopyNumber(secret.fullCardNumber) },
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("copy_card_number_${card.id}")
                        )
                        VaultOutlineButton(
                            text = "Expiry",
                            enabled = secret.expiryMmYy.isNotBlank(),
                            onClick = { onCopyExpiry(secret.expiryMmYy) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_card_expiry_${card.id}")
                        )
                        VaultOutlineButton(
                            text = "CVV",
                            enabled = secret.cvv.isNotBlank(),
                            onClick = { onCopyCvv(secret.cvv) },
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("copy_card_cvv_${card.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditCardEditorDialog(
    existingMeta: CreditCardMeta?,
    existingSecret: CreditCardSecret?,
    isEditingLockedExisting: Boolean,
    onDismiss: () -> Unit,
    onSave: (CreditCardMeta, String, String, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    val colors = VaultTheme.colors
    var cardName by remember(existingMeta) { mutableStateOf(existingMeta?.cardName ?: "") }
    var bankName by remember(existingMeta) { mutableStateOf(existingMeta?.bankName ?: "") }
    var last4 by remember(existingMeta) { mutableStateOf(existingMeta?.last4Digits ?: "") }
    var actualLimitText by remember(existingMeta) {
        mutableStateOf(
            existingMeta?.actualCreditLimit?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var availableLimitText by remember(existingMeta) {
        mutableStateOf(
            existingMeta?.availableCreditLimit?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var billingDayText by remember(existingMeta) {
        mutableStateOf((existingMeta?.billingCycleDay ?: 15).toString())
    }
    var dueDayText by remember(existingMeta) {
        mutableStateOf((existingMeta?.paymentDueDay ?: 5).toString())
    }

    var fullNumber by remember(existingSecret) {
        mutableStateOf(existingSecret?.fullCardNumber ?: "")
    }
    var expiry by remember(existingSecret) {
        mutableStateOf(existingSecret?.expiryMmYy ?: "")
    }
    var cvv by remember(existingSecret) {
        mutableStateOf(existingSecret?.cvv ?: "")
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
                    text = if (existingMeta == null) "Add Card" else "Edit Card",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                if (existingMeta != null) {
                    TextButton(
                        onClick = { onDelete(existingMeta.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.negative)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Card",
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
                OutlinedTextField(
                    value = cardName,
                    onValueChange = { cardName = it },
                    label = { Text("Card Name (e.g. Millennia)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_name_input")
                )
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Issuing Bank (e.g. HDFC)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_bank_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = actualLimitText,
                        onValueChange = { actualLimitText = it },
                        label = { Text("Total Limit (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_actual_limit_input")
                    )
                    OutlinedTextField(
                        value = availableLimitText,
                        onValueChange = { availableLimitText = it },
                        label = { Text("Available (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_avail_limit_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = billingDayText,
                        onValueChange = { billingDayText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Bill Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dueDayText,
                        onValueChange = { dueDayText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Due Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = colors.hairline)
                Text(
                    text = "KEYSTORE VAULT SECRETS",
                    style = MonoMicroLabelStyle,
                    color = colors.brand
                )
                if (isEditingLockedExisting) {
                    Text(
                        text = "Card is locked. Leave secret fields blank to keep existing encrypted values.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkMuted
                    )
                }

                OutlinedTextField(
                    value = fullNumber,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(19)
                        fullNumber = digits
                        if (digits.length >= 4) {
                            last4 = digits.takeLast(4)
                        }
                    },
                    label = { Text("Full Card Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_full_number_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = last4,
                        onValueChange = { last4 = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Last 4") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_last4_input")
                    )
                    OutlinedTextField(
                        value = expiry,
                        onValueChange = { raw -> expiry = Formatters.formatExpiryInput(raw) },
                        label = { Text("MM/YY") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_expiry_input")
                    )
                    OutlinedTextField(
                        value = cvv,
                        onValueChange = { cvv = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("CVV") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = vaultTextFieldColors(),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("card_cvv_input")
                    )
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
                    val actualLimit = actualLimitText.toDoubleOrNull()
                    val availLimit = availableLimitText.toDoubleOrNull() ?: actualLimit
                    if (cardName.isBlank() || bankName.isBlank()) {
                        errorMsg = "Card name and bank name are required."
                        return@Button
                    }
                    if (last4.length != 4) {
                        errorMsg = "Enter 4 digits (or enter full card number)."
                        return@Button
                    }
                    if (actualLimit == null || actualLimit <= 0.0 || availLimit == null) {
                        errorMsg = "Enter valid credit limits."
                        return@Button
                    }
                    onSave(
                        CreditCardMeta(
                            id = existingMeta?.id ?: 0L,
                            cardName = cardName.trim(),
                            bankName = bankName.trim(),
                            last4Digits = last4,
                            actualCreditLimit = actualLimit,
                            availableCreditLimit = availLimit.coerceIn(0.0, actualLimit),
                            billingCycleDay = (billingDayText.toIntOrNull() ?: 15).coerceIn(1, 31),
                            paymentDueDay = (dueDayText.toIntOrNull() ?: 5).coerceIn(1, 31),
                            createdAt = existingMeta?.createdAt ?: System.currentTimeMillis()
                        ),
                        fullNumber,
                        expiry,
                        cvv
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.pillActiveBg,
                    contentColor = colors.pillActiveText
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_card_button")
            ) {
                Text("Save to Vault")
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

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}
