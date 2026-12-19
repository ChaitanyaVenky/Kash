package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BankAccount
import com.example.data.CreditCardMeta
import com.example.data.LinkedSourceType
import com.example.data.TransactionCategory
import com.example.data.TransactionRecord
import com.example.data.TransactionType
import com.example.ui.TestParserPreview
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.VaultTheme
import com.example.util.Formatters

/**
 * Legacy helper retained for source compatibility; Clean Light Editorial cards
 * use soft diffuse elevation shadows and ultra-subtle hairline borders.
 */
fun Modifier.vaultHardShadow(
    cornerRadius: Dp = 22.dp,
    offset: Dp = 0.dp,
    shadowColor: Color
): Modifier = this

@Composable
fun VaultCard(
    modifier: Modifier = Modifier,
    containerColor: Color = VaultTheme.colors.card,
    borderColor: Color = VaultTheme.colors.border,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 22.dp,
    shadowOffset: Dp = 0.dp,
    heroGlow: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBorder = if (colors.isDark) borderColor.copy(alpha = 0.7f) else borderColor.copy(alpha = 0.85f)

    val baseModifier = modifier
        .then(
            if (!colors.isDark) {
                Modifier.shadow(
                    elevation = if (heroGlow) 10.dp else 4.dp,
                    shape = shape,
                    ambientColor = colors.shadow.copy(alpha = if (heroGlow) 0.08f else 0.05f),
                    spotColor = colors.shadow.copy(alpha = if (heroGlow) 0.08f else 0.05f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(containerColor)
        .then(
            if (heroGlow) {
                Modifier.background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.brand.copy(alpha = if (colors.isDark) 0.14f else 0.06f),
                            colors.sky.copy(alpha = if (colors.isDark) 0.05f else 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(720f, 40f),
                        radius = 780f
                    )
                )
            } else {
                Modifier
            }
        )
        .border(BorderStroke(borderWidth, effectiveBorder), shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun VaultBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.brandSoft)
            .border(BorderStroke(1.dp, colors.brand.copy(alpha = 0.18f)), shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.kash_logo_mark),
            contentDescription = "Kash",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        )
    }
}

@Composable
fun LocalSmsSetupCard(
    onGrantPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors

    VaultCard(
        modifier = modifier.fillMaxWidth(),
        heroGlow = true,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VaultIconBadge(
                icon = Icons.Outlined.Sms,
                contentDescription = "Local SMS Setup",
                containerColor = colors.skySoft,
                iconTint = colors.sky,
                size = 42.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enable Local SMS Sync",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = "100% offline auto-detection",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.sky
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Allow Kash to read bank SMS locally on your phone to auto-detect your accounts, balances, salary cycle date, and keep your ledger updated offline.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkMuted
        )
        Spacer(modifier = Modifier.height(14.dp))
        VaultPrimaryButton(
            text = "Allow Local SMS Access",
            icon = Icons.Outlined.Sms,
            onClick = onGrantPermission,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("grant_sms_permission_button")
        )
    }
}

@Composable
fun VaultIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor)
            .border(BorderStroke(1.dp, iconTint.copy(alpha = 0.22f)), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

@Composable
fun VaultSquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = VaultTheme.colors.well,
    iconTint: Color = VaultTheme.colors.ink
) {
    val colors = VaultTheme.colors
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(BorderStroke(1.dp, colors.border.copy(alpha = 0.8f)), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun VaultPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = VaultTheme.colors.pillActiveBg,
    contentColor: Color = VaultTheme.colors.pillActiveText
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(50)
    val effectiveBg = if (enabled) containerColor else colors.well
    val effectiveFg = if (enabled) contentColor else colors.inkMuted

    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(effectiveBg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = effectiveFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VaultOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = VaultTheme.colors.well,
    contentColor: Color = VaultTheme.colors.ink
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(50)
    val effectiveFg = if (enabled) contentColor else colors.inkMuted

    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (enabled) containerColor else colors.well.copy(alpha = 0.5f))
            .border(BorderStroke(1.dp, if (enabled) colors.border else colors.hairline), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = effectiveFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VaultPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(50)
    val bg = if (selected) colors.pillActiveBg else colors.well
    val fg = if (selected) colors.pillActiveText else colors.inkMuted
    val border = if (selected) colors.pillActiveBg else colors.border.copy(alpha = 0.7f)

    Row(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(bg)
            .border(BorderStroke(1.dp, border), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun VaultProgressBar(
    progress: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp
) {
    val colors = VaultTheme.colors
    val shape = RoundedCornerShape(50)
    val clamped = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(colors.well)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(fillColor, fillColor.copy(alpha = 0.8f))
                        )
                    )
            )
        }
    }
}

@Composable
fun vaultTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VaultTheme.colors.brand,
    unfocusedBorderColor = VaultTheme.colors.border,
    focusedContainerColor = VaultTheme.colors.card,
    unfocusedContainerColor = VaultTheme.colors.card,
    focusedLabelColor = VaultTheme.colors.brand,
    unfocusedLabelColor = VaultTheme.colors.inkMuted,
    focusedTextColor = VaultTheme.colors.ink,
    unfocusedTextColor = VaultTheme.colors.ink,
    cursorColor = VaultTheme.colors.brand
)

@Composable
fun AppLockGateScreen(
    errorMessage: String?,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        VaultCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            shadowOffset = 4.dp,
            contentPadding = PaddingValues(28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VaultBrandMark(size = 64.dp)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "KASH LOCKED",
                    style = MonoMicroLabelStyle,
                    color = colors.brand
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kash",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.ink,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Authenticate with biometrics or device PIN to open your offline ledger and encrypted card vault.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center
                )
                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.negativeSoft)
                            .border(BorderStroke(1.dp, colors.negative), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.negative,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                VaultPrimaryButton(
                    text = "Unlock Kash",
                    icon = Icons.Filled.Shield,
                    onClick = onUnlockClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unlock_app_button")
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun NotificationListenerStatusCard(
    isEnabled: Boolean,
    unprocessedCount: Int,
    onOpenSettings: () -> Unit,
    onOpenTestParser: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaultTheme.colors
    val bannerBg = if (isEnabled) colors.bannerPositive else colors.bannerWarning
    val bannerText = Color(0xFFFFFFFF)

    VaultCard(
        modifier = modifier.fillMaxWidth(),
        shadowOffset = 2.5.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        // Droplert-inspired solid high-contrast top status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                    contentDescription = if (isEnabled) "Notification Listener Active" else "Notification Listener Disabled",
                    tint = bannerText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isEnabled) "AUTO-TRACKING ACTIVE" else "NOTIFICATION TRACKING OFF",
                    style = MonoMicroLabelStyle.copy(fontSize = 11.sp),
                    color = bannerText
                )
            }
            if (isEnabled) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Active",
                    tint = bannerText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        HorizontalDivider(thickness = 1.5.dp, color = colors.border)

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEnabled) {
                    "Listening locally to UPI & bank status-bar alerts as backup. Queued: $unprocessedCount"
                } else {
                    "Optional backup: allow Kash to read UPI app notifications (GPay, PhonePe) offline."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isEnabled) {
                    VaultOutlineButton(
                        text = "Listener Settings",
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_notification_listener_settings_button")
                    )
                } else {
                    VaultPrimaryButton(
                        text = "Grant Access",
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_notification_listener_settings_button")
                    )
                }
                VaultOutlineButton(
                    text = "Test Parser",
                    icon = Icons.Outlined.Sms,
                    onClick = onOpenTestParser,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_test_sms_parser_button")
                )
            }
        }
    }
}

@Composable
fun TestSmsParserDialog(
    preview: TestParserPreview,
    onDismiss: () -> Unit,
    onPreviewParse: (String) -> Unit,
    onCommitToLedger: (String) -> Unit
) {
    val colors = VaultTheme.colors
    var inputText by remember(preview.rawText) {
        mutableStateOf(
            preview.rawText.ifBlank {
                "INR 85,000.00 credited to HDFC Bank A/c XX4821 on 26-11-26. Info: ACME TECH SALARY"
            }
        )
    }

    val samples = remember {
        listOf(
            "Salary" to "INR 85,000.00 credited to HDFC Bank A/c XX4821 on 26-11-26. Info: ACME TECH SALARY",
            "Card Spend" to "Rs.1,849.00 spent on ICICI Credit Card XX9012 at SWIGGY INSTAMART on 26-Nov-26.",
            "Netflix" to "Dear SBI User, your A/c XX3345 debited by Rs 649.00 on 26Nov26 towards NETFLIX.COM AUTOPAY.",
            "Loan EMI" to "INR 14,250.00 debited from A/c XX4821 on 26-11-2026. Info: ACH/EMI/HDFC HOME LOAN"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VaultIconBadge(
                    icon = Icons.Outlined.AutoAwesome,
                    contentDescription = "Offline Regex Parser",
                    containerColor = colors.brandSoft,
                    iconTint = colors.brand,
                    size = 34.dp
                )
                Column {
                    Text("Offline SMS Parser", style = MaterialTheme.typography.titleLarge, color = colors.ink)
                    Text("ZERO-CLOUD REGEX ENGINE", style = MonoMicroLabelStyle, color = colors.inkMuted)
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
                Text(
                    text = "Paste a bank SMS or UPI notification, or tap a preset below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    samples.forEach { (label, sampleText) ->
                        VaultPillChip(
                            label = label.uppercase(),
                            selected = inputText == sampleText,
                            onClick = {
                                inputText = sampleText
                                onPreviewParse(sampleText)
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Sample Bank SMS / Alert") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_sms_input")
                )

                AnimatedVisibility(visible = preview.hasAttempted) {
                    val parsed = preview.parsed
                    val boxBg = if (parsed != null) colors.positiveSoft else colors.negativeSoft
                    val boxBorder = if (parsed != null) colors.positive else colors.negative

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(boxBg)
                            .border(BorderStroke(1.25.dp, boxBorder), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        if (parsed == null) {
                            Text(
                                text = "Ignored — OTPs, failed alerts, due reminders, and pure promos are filtered out automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.negative
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = "EXTRACTED FIELDS",
                                    style = MonoMicroLabelStyle,
                                    color = colors.positive
                                )
                                HorizontalDivider(color = boxBorder.copy(alpha = 0.35f))
                                ParserResultRow("Type", parsed.type.displayName)
                                ParserResultRow("Amount", Formatters.formatInr(parsed.amount))
                                ParserResultRow("Last 4", parsed.last4Digits?.let { "XX$it" } ?: "Not found")
                                ParserResultRow("Merchant", parsed.merchantOrPayee)
                                ParserResultRow("Target", preview.matchedAccountLabel)
                                if (parsed.hasRecurringKeyword) {
                                    ParserResultRow("Pattern", "Recurring ${parsed.suggestedCommitmentKind.displayName}")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onPreviewParse(inputText) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, colors.border),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("parse_test_sms_button")
                ) {
                    Text("Parse", color = colors.ink)
                }
                if (preview.parsed != null) {
                    Button(
                        onClick = { onCommitToLedger(inputText) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.pillActiveBg,
                            contentColor = colors.pillActiveText
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("commit_test_sms_button")
                    ) {
                        Text("Add to Ledger")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Close", color = colors.inkMuted)
            }
        }
    )
}

@Composable
private fun ParserResultRow(label: String, value: String) {
    val colors = VaultTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label.uppercase(),
            style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
            color = colors.inkMuted
        )
        Text(
            text = value,
            style = MonoTabularStyle.copy(fontSize = 12.sp),
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun categoryAccentColor(category: TransactionCategory): Color {
    val colors = VaultTheme.colors
    return when (category) {
        TransactionCategory.FOOD -> colors.warning
        TransactionCategory.ENTERTAINMENT -> Color(0xFFC084FC)
        TransactionCategory.SUBSCRIPTION -> Color(0xFFA78BFA)
        TransactionCategory.EMI -> colors.negative
        TransactionCategory.TRAVEL -> colors.sky
        TransactionCategory.SHOPPING -> Color(0xFFF472B6)
        TransactionCategory.BILLS -> Color(0xFF2DD4BF)
        TransactionCategory.HEALTH -> colors.positive
        TransactionCategory.INVESTMENT -> Color(0xFF34D399)
        TransactionCategory.SALARY -> colors.positive
        TransactionCategory.TRANSFER -> colors.brandInk
        TransactionCategory.OTHER -> colors.inkMuted
    }
}

@Composable
fun categoryContainerColor(category: TransactionCategory): Color {
    val colors = VaultTheme.colors
    val accent = categoryAccentColor(category)
    return accent.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
}

@Composable
fun TransactionEditorDialog(
    existing: TransactionRecord?,
    bankAccounts: List<BankAccount>,
    creditCards: List<CreditCardMeta>,
    onDismiss: () -> Unit,
    onSave: (
        existing: TransactionRecord?,
        type: TransactionType,
        amount: Double,
        sourceType: LinkedSourceType,
        sourceId: Long?,
        merchant: String,
        timestamp: Long,
        category: TransactionCategory
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onSetAsSalaryCycleDate: ((Long) -> Unit)? = null
) {
    val colors = VaultTheme.colors
    var selectedType by remember(existing) {
        mutableStateOf(existing?.type ?: TransactionType.DEBIT)
    }
    var amountText by remember(existing) {
        mutableStateOf(existing?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    var merchantText by remember(existing) {
        mutableStateOf(existing?.merchantOrPayee ?: "")
    }
    var selectedCategory by remember(existing) {
        mutableStateOf(existing?.category ?: TransactionCategory.OTHER)
    }
    var selectedSourceType by remember(existing) {
        mutableStateOf(existing?.linkedSourceType ?: LinkedSourceType.UNLINKED)
    }
    var selectedSourceId by remember(existing) {
        mutableStateOf(existing?.linkedSourceId)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                    text = if (existing == null) "New Entry" else "Edit Entry",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                if (existing != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(existing.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.negative)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete Transaction",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransactionType.entries.forEach { type ->
                        VaultPillChip(
                            label = type.displayName.uppercase(),
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_amount_input")
                )

                OutlinedTextField(
                    value = merchantText,
                    onValueChange = { merchantText = it },
                    label = { Text("Merchant / Subscription / Payee") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = vaultTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_merchant_input")
                )

                Text(
                    text = "CATEGORY",
                    style = MonoMicroLabelStyle,
                    color = colors.inkMuted
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val categoryRows = remember { TransactionCategory.entries.chunked(3) }
                    categoryRows.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowCats.forEach { cat ->
                                VaultPillChip(
                                    label = cat.shortLabel,
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowCats.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Text(
                    text = "PAYMENT SOURCE",
                    style = MonoMicroLabelStyle,
                    color = colors.inkMuted
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VaultPillChip(
                        label = "UNLINKED / CASH",
                        selected = selectedSourceType == LinkedSourceType.UNLINKED,
                        onClick = {
                            selectedSourceType = LinkedSourceType.UNLINKED
                            selectedSourceId = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    bankAccounts.forEach { bank ->
                        VaultPillChip(
                            label = "${bank.bankName.uppercase()} · XX${bank.last4Digits}",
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

                if (existing != null && selectedType == TransactionType.CREDIT && onSetAsSalaryCycleDate != null) {
                    VaultOutlineButton(
                        text = "Use Date as Salary Cycle (Day ${Formatters.dayOfMonth(existing.timestamp)})",
                        onClick = { onSetAsSalaryCycleDate(existing.timestamp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.negative
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (amount == null || amount <= 0.0) {
                        validationError = "Enter a valid positive amount."
                        return@Button
                    }
                    onSave(
                        existing,
                        selectedType,
                        amount,
                        selectedSourceType,
                        selectedSourceId,
                        merchantText,
                        existing?.timestamp ?: System.currentTimeMillis(),
                        selectedCategory
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.pillActiveBg,
                    contentColor = colors.pillActiveText
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_tx_button")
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

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = contentColor.copy(alpha = 0.2f)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MonoMetricText(
    text: String,
    color: Color = VaultTheme.colors.ink,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MonoTabularStyle.merge(MaterialTheme.typography.titleMedium),
        color = color,
        modifier = modifier
    )
}
