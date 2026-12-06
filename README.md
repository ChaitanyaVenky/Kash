# Kash — Offline Personal Finance & Encrypted Card Vault

**Kash** is a minimalist, 100% on-device Android personal finance tracker and hardware-encrypted credit card vault built with **Jetpack Compose**, **Room + SQLCipher (AES-256)**, and **Android Keystore**. Zero cloud servers, zero telemetry, zero `INTERNET` permission.

## Features
- **Carbon Slate Dark-First UI** (with Cool Mist Light & System modes) and tabular monospace typography.
- **Automatic Local SMS Sync**: Requests local SMS permission on first launch, auto-discovers Indian bank accounts (`XX1234`), extracts authoritative available balances (`Avl Bal`), and keeps your ledger updated offline.
- **Sub-₹500 UPI & Email Capture**: Optional local `NotificationListenerService` captures GPay, PhonePe, Paytm, BHIM, bank apps, and Gmail/Outlook bank alerts offline (handles RBI ≤₹500 no-SMS transactions at ₹0 cost).
- **Smart Auto-Categorization & Clean Subscription Names**: Automatically recognizes subscriptions (`Netflix`, `Spotify`, `Amazon Prime`, `YouTube Premium`, `JioHotstar`, etc.) and categorizes transactions (`Food`, `Travel`, `Subscription`, `EMI`, `Shopping`, `Bills`, `Health`, `Salary`, `Transfer`). Tap any transaction to change its category.
- **Spend Analytics Graphs**: Interactive category breakdown bars and 14-day daily spend curve with average & peak callouts.
- **Automatic Salary Cycle**: Anchors your monthly cashflow window automatically to your salary credited date.
- **PhonePe/CRED-Style Bank Picker**: Searchable directory of 35+ Indian banks with quick balance adjustments.
- **Hardware-Backed Credit Card Vault**: PAN, expiry, and CVV encrypted strictly in Android Keystore (`EncryptedSharedPreferences`), protected with biometric auth, `FLAG_SECURE` screenshot blocking, and 45-second clipboard auto-clear.
- **Customizable Per-EMI Reminders**: Daily WorkManager alerts with per-commitment timing (`Off`, `Same Day`, `1D Before` default, `3D Before`, `5D Before`) and low-balance warnings.

## Build & Run Locally
```bash
# Run unit + Robolectric tests
./gradlew :app:testDebugUnitTest

# Build debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug
```

## Privacy
Kash declares **no `INTERNET` permission** and sets `android:allowBackup="false"`. All SMS parsing, encrypted SQLite storage, and Keystore vault secrets stay strictly on your device.
