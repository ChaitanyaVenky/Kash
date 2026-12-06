<div align="center">
  <img src="docs/assets/kash-logo.png" width="128" height="128" alt="Kash Logo" />

  <h1>Kash</h1>
  <p><strong>100% Offline Indian Personal Finance Tracker &amp; Hardware-Encrypted Card Vault</strong></p>

  <p>
    <a href="https://github.com/ChaitanyaVenky/Kash/releases/latest">
      <img src="https://img.shields.io/github/v/release/ChaitanyaVenky/Kash?label=Download%20APK&color=2EE6A6&style=for-the-badge" alt="Download Latest APK" />
    </a>
    <a href="https://github.com/ChaitanyaVenky/Kash/actions/workflows/release-apk.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/ChaitanyaVenky/Kash/release-apk.yml?label=CI%20Build&color=38BDF8&style=for-the-badge" alt="Build Status" />
    </a>
    <a href="app/src/main/AndroidManifest.xml">
      <img src="https://img.shields.io/badge/INTERNET%20Permission-NONE-0D1117?style=for-the-badge&logo=android&logoColor=2EE6A6" alt="Zero Internet Permission" />
    </a>
  </p>

  <p>
    <em>Zero cloud servers · Zero ads · Zero subscriptions · Built with Jetpack Compose &amp; SQLCipher</em>
  </p>
</div>

---

## Download & Install (Free)

1. Go to [**Latest Release**](https://github.com/ChaitanyaVenky/Kash/releases/latest) and download **`Kash-v*.apk`**.
2. Open the APK on your Android phone (Android 7.0+) and tap **Install**.
3. **Want automatic updates?** Paste `https://github.com/ChaitanyaVenky/Kash` into [**Obtainium**](https://github.com/ImranR98/Obtainium) to receive new releases automatically.

---

## Why Kash?

Most expense trackers upload your bank SMS messages to remote servers, require cloud accounts, or push loan ads. **Kash has literally zero `INTERNET` permission** — you can verify it yourself in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml). Everything stays encrypted on your phone.

### Key Features

| Feature | Details |
| :--- | :--- |
| **Carbon Slate Dark-First UI** | Minimalist outlined-card aesthetic with Electric Sky (`#38BDF8`) & Luminous Mint (`#2EE6A6`) accents, tabular monospace figures, and optional **Cool Mist Light** mode. |
| **Automatic Local SMS Sync** | Requests local SMS access once on launch, auto-discovers Indian bank accounts (`XX1234`), extracts authoritative `Avl Bal` balances, and updates your ledger silently offline. |
| **Sub-₹500 UPI & Email Capture** | Optional offline `NotificationListenerService` captures GPay, PhonePe, Paytm, BHIM, bank apps, and Gmail/Outlook bank alerts — solving the RBI ≤₹500 no-SMS gap at ₹0 cost. |
| **Smart Categorization & Clean Subscriptions** | Auto-tags **Food**, **Travel**, **Subscriptions** (*Netflix, Spotify, Amazon Prime, YouTube Premium, JioHotstar*, etc.), **EMI**, **Shopping**, **Bills**, **Health**, and **Salary**. Tap any transaction to change its category. |
| **Spend Analytics Graphs** | Interactive **Category Breakdown** bars (tap to filter) + **14-Day Daily Spend** curve with daily average & peak markers. |
| **Auto Salary Cycle** | Calculates your monthly cashflow start & end dates automatically from your salary credit date. |
| **Searchable Bank Picker** | PhonePe/CRED-style picker covering 35+ Indian banks with quick manual balance adjustment. |
| **Encrypted Card Vault** | Card PAN, expiry, and CVV stay strictly in hardware-backed **Android Keystore** (`EncryptedSharedPreferences`) — never in SQLite. Protected with biometric unlock, `FLAG_SECURE` screenshot blocking, and 45-second clipboard auto-clear. |
| **Custom Per-EMI Reminders** | Daily WorkManager reminders per EMI/subscription (`Off`, `Same Day`, `1 Day Before` default, `3 Days`, `5 Days`) with linked-account low-balance alerts. |

---

## Security & Privacy Architecture

- **Zero Network Access**: No `android.permission.INTERNET` anywhere in the manifest.
- **Encrypted Database**: Room SQLite database encrypted with **SQLCipher AES-256**, passphrase stored in Android Keystore.
- **No Cloud Backups**: `android:allowBackup="false"` prevents plaintext backup leaks.
- **Screen Capture Protection**: `WindowManager.LayoutParams.FLAG_SECURE` active on the Card Vault tab.

---

## Build From Source

```bash
# 1. Generate a local debug keystore (one-time)
keytool -genkeypair -v -keystore debug.keystore -storepass android \
  -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
  -validity 10000 -dname "CN=Android Debug,O=Android,C=US"

# 2. Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# 3. Build APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug
```

---

## Tech Stack

- **Kotlin** & **Jetpack Compose (Material 3)**
- **Room + SQLCipher (AES-256)**
- **Android Keystore (`EncryptedSharedPreferences`) & BiometricPrompt**
- **WorkManager** for daily EMI & low-balance checks
- **Navigation Compose** (Type-safe routes with `kotlinx.serialization`)
