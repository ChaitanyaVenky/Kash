package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.VaultOutlineButton
import com.example.ui.components.VaultPillChip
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "Settings",
                    subtitle = "APPEARANCE · SECURITY · PRIVACY"
                )
            }

            // Appearance Theme Selector
            item {
                VaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 2.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VaultIconBadge(
                                icon = Icons.Filled.Palette,
                                contentDescription = "Appearance",
                                containerColor = colors.brandSoft,
                                iconTint = colors.brand,
                                size = 40.dp
                            )
                            Column {
                                Text(
                                    text = "Appearance",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = "CARBON SLATE OR COOL MIST",
                                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                                    color = colors.inkMuted
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                VaultPillChip(
                                    label = mode.displayName.uppercase(),
                                    selected = state.themeMode == mode,
                                    onClick = { onSelectThemeMode(mode) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_mode_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Security & Alerts Controls
            item {
                VaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 2.dp,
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
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Biometric / PIN Lock",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = "Require device unlock when opening Kash.",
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
                                icon = Icons.Filled.NotificationsActive,
                                contentDescription = "EMI Reminders",
                                containerColor = colors.warningSoft,
                                iconTint = colors.warning,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "EMI & Low-Balance Reminders",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = "Notifies per each EMI's reminder schedule (default: day before).",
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

                        if (!state.isNotificationListenerEnabled) {
                            HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                            VaultOutlineButton(
                                text = "Enable UPI & Email Notification Capture",
                                onClick = onOpenNotificationListenerSettings,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (!statusFeedback.isNullOrBlank()) {
                item {
                    Text(
                        text = statusFeedback!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.brand
                    )
                }
            }

            // Zero-Cloud Security Specification Card
            item {
                VaultCard(
                    modifier = Modifier.fillMaxWidth(),
                    shadowOffset = 2.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VaultIconBadge(
                                icon = Icons.Filled.VerifiedUser,
                                contentDescription = "Privacy Guarantee",
                                containerColor = colors.positiveSoft,
                                iconTint = colors.positive,
                                size = 40.dp
                            )
                            Column {
                                Text(
                                    text = "Zero-Cloud Architecture",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = "100% ON-DEVICE · ZERO INTERNET",
                                    style = MonoMicroLabelStyle.copy(fontSize = 10.sp),
                                    color = colors.positive
                                )
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = colors.hairline)

                        PrivacySpecRow(
                            tag = "LOCAL SMS",
                            detail = "Bank messages are parsed strictly on your phone — nothing ever leaves your device."
                        )
                        PrivacySpecRow(
                            tag = "SQLCIPHER",
                            detail = "AES-256 encrypted Room DB with Keystore-managed passphrase."
                        )
                        PrivacySpecRow(
                            tag = "KEYSTORE",
                            detail = "Card PAN, expiry & CVV isolated in hardware-backed storage."
                        )
                        PrivacySpecRow(
                            tag = "FLAG_SEC",
                            detail = "Screenshots blocked on Card Vault; clipboard clears in 45s."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacySpecRow(tag: String, detail: String) {
    val colors = VaultTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        StatusBadge(
            text = tag,
            containerColor = colors.well,
            contentColor = colors.ink,
            borderColor = colors.border.copy(alpha = 0.6f)
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkMuted,
            modifier = Modifier.weight(1f)
        )
    }
}

private tailrec fun Context.findSettingsFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findSettingsFragmentActivity()
    else -> null
}
