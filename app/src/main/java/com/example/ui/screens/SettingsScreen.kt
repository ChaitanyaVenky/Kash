package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.security.AppThemeMode
import com.example.security.BiometricAuthHelper
import com.example.ui.MainUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.VaultCard
import com.example.ui.components.VaultIconBadge
import com.example.ui.components.VaultPrimaryButton
import com.example.ui.theme.MonoMicroLabelStyle
import com.example.ui.theme.VaultTheme

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleLowBalanceAlerts: (Boolean) -> Unit,
    onRunLowBalanceCheckNow: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findSettingsFragmentActivity() }
    val colors = VaultTheme.colors
    var statusFeedback by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleLowBalanceAlerts(true)
            onRunLowBalanceCheckNow()
            statusFeedback = "EMI reminder notifications enabled."
        } else {
            statusFeedback = "Notification permission denied. Alerts remain visible on Home."
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader(
                    title = "Settings",
                    trailing = {
                        StatusBadge(
                            text = "100% OFFLINE",
                            containerColor = colors.brandSoft,
                            contentColor = colors.brand
                        )
                    }
                )
            }

            // Hero Privacy Guarantee Card (Stitch Obsidian Mint)
            item {
                VaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    heroGlow = true,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VaultIconBadge(
                            icon = Icons.Filled.VerifiedUser,
                            contentDescription = "Privacy Guarantee",
                            containerColor = colors.brandSoft,
                            iconTint = colors.brand,
                            size = 50.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% Offline & Private",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Zero Internet Permission · SQLCipher AES-256 + Android Keystore",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkMuted
                            )
                        }
                    }
                }
            }

            // APPEARANCE — Segmented Theme Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "APPEARANCE",
                        style = MonoMicroLabelStyle,
                        color = colors.inkMuted,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    VaultCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                val selected = state.themeMode == mode
                                val icon = when (mode) {
                                    AppThemeMode.CARBON -> Icons.Filled.DarkMode
                                    AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                    AppThemeMode.SYSTEM -> Icons.Filled.SettingsBrightness
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) colors.pillActiveBg else Color.Transparent)
                                        .clickable { onSelectThemeMode(mode) }
                                        .padding(vertical = 12.dp, horizontal = 8.dp)
                                        .testTag("theme_mode_${mode.name.lowercase()}"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = mode.displayName,
                                        tint = if (selected) colors.pillActiveText else colors.inkMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) colors.pillActiveText else colors.inkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECURITY & PRIVACY
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SECURITY & PRIVACY",
                        style = MonoMicroLabelStyle,
                        color = colors.inkMuted,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    VaultCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                VaultIconBadge(
                                    icon = Icons.Filled.Fingerprint,
                                    contentDescription = "Biometric App Lock",
                                    containerColor = colors.brandSoft,
                                    iconTint = colors.brand,
                                    size = 42.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Biometric App Lock",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = "Require Face, Fingerprint, or PIN on launch",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkMuted
                                    )
                                }
                                Switch(
                                    checked = state.appLockEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (activity != null && BiometricAuthHelper.isDeviceAuthAvailable(context)) {
                                            BiometricAuthHelper.authenticate(
                                                activity = activity,
                                                title = if (wantEnable) "Enable App Lock" else "Disable App Lock",
                                                subtitle = "Authenticate to change Kash lock settings.",
                                                onSuccess = {
                                                    onToggleAppLock(wantEnable)
                                                    statusFeedback = if (wantEnable) {
                                                        "App lock enabled at launch."
                                                    } else {
                                                        "App lock disabled."
                                                    }
                                                },
                                                onError = { err -> statusFeedback = err }
                                            )
                                        } else {
                                            onToggleAppLock(wantEnable)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = colors.pillActiveText,
                                        checkedTrackColor = colors.pillActiveBg,
                                        uncheckedThumbColor = colors.inkMuted,
                                        uncheckedTrackColor = colors.well,
                                        uncheckedBorderColor = colors.border
                                    ),
                                    modifier = Modifier.testTag("app_lock_switch")
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = colors.hairline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                VaultIconBadge(
                                    icon = Icons.Filled.Security,
                                    contentDescription = "Hardware Card Vault",
                                    containerColor = colors.skySoft,
                                    iconTint = colors.sky,
                                    size = 42.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hardware Card Vault Protection",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = "Android Keystore + FLAG_SECURE + 45s clipboard clear",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkMuted
                                    )
                                }
                                StatusBadge(
                                    text = "ACTIVE",
                                    containerColor = colors.skySoft,
                                    contentColor = colors.sky
                                )
                            }
                        }
                    }
                }
            }

            // AUTOMATION & ALERTS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "AUTOMATION & ALERTS",
                        style = MonoMicroLabelStyle,
                        color = colors.inkMuted,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    VaultCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenNotificationListenerSettings),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                VaultIconBadge(
                                    icon = Icons.Filled.NotificationsActive,
                                    contentDescription = "UPI Notification Capture",
                                    containerColor = colors.brandSoft,
                                    iconTint = colors.brand,
                                    size = 42.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "UPI ≤ ₹500 Notification Capture",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = "GPay, PhonePe, Paytm, BHIM & Bank Gmail alerts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkMuted
                                    )
                                }
                                StatusBadge(
                                    text = if (state.isNotificationListenerEnabled) "CONNECTED" else "ENABLE",
                                    containerColor = if (state.isNotificationListenerEnabled) colors.positiveSoft else colors.warningSoft,
                                    contentColor = if (state.isNotificationListenerEnabled) colors.positive else colors.warning
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = colors.hairline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                VaultIconBadge(
                                    icon = Icons.Filled.Warning,
                                    contentDescription = "Low Balance EMI Alerts",
                                    containerColor = colors.warningSoft,
                                    iconTint = colors.warning,
                                    size = 42.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Low Balance EMI Alerts",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.ink
                                    )
                                    Text(
                                        text = "Warn before auto-debit when account balance is low",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkMuted
                                    )
                                }
                                Switch(
                                    checked = state.lowBalanceAlertsEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (!granted) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                return@Switch
                                            }
                                        }
                                        onToggleLowBalanceAlerts(wantEnable)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = colors.pillActiveText,
                                        checkedTrackColor = colors.pillActiveBg,
                                        uncheckedThumbColor = colors.inkMuted,
                                        uncheckedTrackColor = colors.well,
                                        uncheckedBorderColor = colors.border
                                    ),
                                    modifier = Modifier.testTag("low_balance_alerts_switch")
                                )
                            }

                            VaultPrimaryButton(
                                text = "Run Balance Check Now",
                                icon = Icons.Filled.Bolt,
                                onClick = {
                                    onRunLowBalanceCheckNow()
                                    statusFeedback = "Low-balance & EMI check triggered."
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (!statusFeedback.isNullOrBlank()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.brandSoft)
                            .border(BorderStroke(1.dp, colors.brand.copy(alpha = 0.35f)), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = statusFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.brand
                        )
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findSettingsFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findSettingsFragmentActivity()
    else -> null
}
