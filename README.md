<div align="center">
  <img src="docs/assets/kash-logo.png" width="120" height="120" alt="Kash App Icon — Indian Rupee Shield Wallet" />

  <h1>Kash</h1>
  <p><strong>100% Offline Indian Personal Finance Tracker &amp; Hardware-Encrypted Card Vault</strong></p>

  <p>
    <a href="https://github.com/ChaitanyaVenky/Kash/releases/latest">
      <img src="https://img.shields.io/github/v/release/ChaitanyaVenky/Kash?label=Download%20APK&color=0D8A68&style=for-the-badge" alt="Download Latest APK" />
    </a>
    <a href="https://github.com/ChaitanyaVenky/Kash/actions/workflows/release-apk.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/ChaitanyaVenky/Kash/release-apk.yml?label=CI%20Build&color=233876&style=for-the-badge" alt="Build Status" />
    </a>
    <a href="app/src/main/AndroidManifest.xml">
      <img src="https://img.shields.io/badge/INTERNET%20Permission-NONE-141926?style=for-the-badge&logo=android&logoColor=0D8A68" alt="Zero Internet Permission" />
    </a>
    <a href="https://github.com/ChaitanyaVenky/Kash/stargazers">
      <img src="https://img.shields.io/github/stars/ChaitanyaVenky/Kash?style=for-the-badge&color=D9822B" alt="GitHub Stars" />
    </a>
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-MIT-233876?style=for-the-badge" alt="MIT License" />
    </a>
  </p>

  <p>
    <em>Zero cloud servers · Zero ads · Zero loan spam · Zero subscriptions · Built natively with Kotlin, Jetpack Compose &amp; SQLCipher</em>
  </p>

  <p>
    <a href="#download--install">Download</a> ·
    <a href="#screenshots">Screenshots</a> ·
    <a href="#features">Features</a> ·
    <a href="#why-kash-vs-other-trackers">Comparison</a> ·
    <a href="#security--privacy">Security</a> ·
    <a href="#build-from-source">Build</a>
  </p>
</div>

---

## Screenshots

Designed with a **Clean Light Editorial** aesthetic (warm alabaster canvas, crisp white cards, deep indigo & emerald accents, tabular numerals) plus a calm **Midnight Slate** dark mode counterpart.

<p align="center">
  <img src="docs/assets/screen-home.png" width="19%" alt="Kash Home Dashboard" />
  <img src="docs/assets/screen-banks.png" width="19%" alt="Kash Banks & Accounts" />
  <img src="docs/assets/screen-vault.png" width="19%" alt="Kash Encrypted Card Vault" />
  <img src="docs/assets/screen-emis.png" width="19%" alt="Kash EMIs & Recurring Bills" />
  <img src="docs/assets/screen-settings.png" width="19%" alt="Kash Settings & Privacy" />
</p>

<p align="center">
  <sub><b>Home Dashboard</b> &nbsp;·&nbsp; <b>Banks &amp; Accounts</b> &nbsp;·&nbsp; <b>Encrypted Card Vault</b> &nbsp;·&nbsp; <b>EMIs &amp; Bills</b> &nbsp;·&nbsp; <b>Settings &amp; Privacy</b></sub>
</p>

---

## Download & Install

1. Download the latest **`Kash-v*.apk`** from [**GitHub Releases**](https://github.com/ChaitanyaVenky/Kash/releases/latest).
2. Open the APK on your Android phone (Android 7.0+) and tap **Install**.
3. **Auto-updates**: Paste `https://github.com/ChaitanyaVenky/Kash` into [**Obtainium**](https://github.com/ImranR98/Obtainium) to receive new APK releases directly from GitHub with zero app store needed.

> **Verify it yourself**: Kash contains **no `android.permission.INTERNET` permission** anywhere in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml). It is physically impossible for the app to upload your SMS, balances, or card details.

---

## Why Kash vs Other Trackers?

Most Indian expense trackers read your bank SMS and upload them to cloud servers, force phone/email login, or push personal-loan and credit-card ads. Kash keeps your entire financial life strictly on your own device.

| Capability | Kash | Typical Cloud Expense Apps |
| :--- | :---: | :---: |
| **`INTERNET` permission** | **None (0 network access)** | Required |
| **Account / Phone / Email login** | **Never required** | Mandatory |
| **Ads, loan offers & tracking** | **Zero** | Frequent |
| **Sub-₹500 UPI capture (GPay / PhonePe / Paytm)** | **Yes (offline listener)** | Often missed |
| **Card CVV / PAN Vault** | **Hardware Keystore AES-256** | Not included / cloud-stored |
| **Screenshot blocking on Vault** | **Yes (`FLAG_SECURE`)** | Rarely |
| **Open-source & free forever** | **Yes** | Freemium / paid |

---

## Features

### 1. Automatic Offline Bank SMS Sync
- Discovers Indian bank accounts automatically from local SMS (`XX1234`) without sending data anywhere.
- Extracts authoritative `Avl Bal` figures and keeps balances synced whenever new bank alerts arrive.
- Built-in **SMS Parser Preview** lets you test how any bank message gets parsed before saving.

### 2. Sub-₹500 UPI & Email Alert Capture
- Indian banks often skip SMS alerts for UPI transactions under ₹500.
- Kash includes an optional, strictly local **`NotificationListenerService`** that captures alerts from **GPay, PhonePe, Paytm, BHIM, bank apps, and Gmail/Outlook bank notifications** — solving the ≤₹500 gap offline at ₹0 cost.

### 3. Clean Editorial Dashboard & Spend Analytics
- **Hero Balance Card**: Net liquid balance across all accounts with cycle inflow vs spent metrics and savings progress.
- **Auto Salary Cycle**: Detects your salary credit date to calculate custom monthly cycle start/end dates.
- **Interactive Analytics**: Toggle between **Category Breakdown** bars (tap to filter) and **14-Day Spend Trend** chart.
- **Smart Categorization**: Auto-tags **Food, Travel, Entertainment, Subscriptions** (*Netflix, Spotify, Prime, YouTube Premium, JioHotstar*), **EMI, Shopping, Bills, Health, Investments**, and **Salary** — with one-tap quick recategorization.

### 4. Searchable Indian Bank Directory
- Covers **35+ Indian banks** (HDFC, ICICI, SBI, Axis, Kotak, IDFC First, Federal, IndusInd, Yes Bank, PNB, Canara, and more).
- Quick manual balance adjustment whenever needed, plus per-account filtering.

### 5. Hardware-Encrypted Credit Card Vault
- Card PAN, expiry, and CVV live **exclusively in Android Keystore** (`EncryptedSharedPreferences`) — never inside SQLite.
- Protected by **BiometricPrompt** (fingerprint/face unlock), **`FLAG_SECURE`** screenshot/screen-recording blocking, and **automatic clipboard clearing** with a live countdown timer.

### 6. EMIs, Subscriptions & Low-Balance Alerts
- Track recurring EMIs, bills, and subscriptions linked to specific bank accounts or credit cards.
- Daily **WorkManager** checks with customizable reminder timing (`Off`, `Same Day`, `1 Day Before`, `3 Days`, `5 Days`) and low-balance warnings.

### 7. Themes & Accessibility
- **Clean Light Editorial** (default) — warm alabaster `#F6F7F9`, crisp white cards, deep indigo `#233876`, calm emerald `#0D8A68`.
- **Midnight Slate Dark** — calm dark slate `#0F131B` designed for comfortable night use.
- **System Follow** — switches automatically with your device theme.

---

## Security & Privacy Architecture

| Layer | Implementation |
| :--- | :--- |
| **Network Isolation** | Zero `android.permission.INTERNET` in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) |
| **Database Encryption** | Room SQLite encrypted with **SQLCipher (AES-256)**; passphrase wrapped by Android Keystore |
| **Card Vault Storage** | Dedicated hardware-backed `EncryptedSharedPreferences` (`MasterKey`) |
| **Screen Protection** | `WindowManager.LayoutParams.FLAG_SECURE` enforced on the Card Vault screen |
| **Backup Hardening** | `android:allowBackup="false"` prevents plaintext cloud backup extraction |
| **Clipboard Hygiene** | Automatic timed clipboard wipe after copying card number, expiry, or CVV |

---

## Build From Source

```bash
# 1. Clone the repository
git clone https://github.com/ChaitanyaVenky/Kash.git
cd Kash

# 2. Generate a local debug keystore (one-time)
keytool -genkeypair -v -keystore debug.keystore -storepass android \
  -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 \
  -validity 10000 -dname "CN=Android Debug,O=Android,C=US"

# 3. Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# 4. Build debug APK (output: app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug
```

---

## Tech Stack

- **Kotlin** & **Jetpack Compose (Material 3)**
- **Room + SQLCipher (AES-256)**
- **Android Keystore (`EncryptedSharedPreferences`) & BiometricPrompt**
- **WorkManager** for background EMI & low-balance reminders
- **Navigation Compose** with type-safe `kotlinx.serialization` routes
- **GitHub Actions** CI/CD (`release-apk.yml`) for automated testing & APK releases

---

## Contributing & Support

Found a bank SMS format Kash didn't parse cleanly, or want to suggest a feature?
- Open an [**Issue**](https://github.com/ChaitanyaVenky/Kash/issues) with an anonymized sample SMS format (remove account digits & personal info!).
- Pull requests are welcome — especially new Indian bank parser patterns and UI refinements.

<div align="center">
  <br />
  <sub>If Kash helps you track your finances without giving up your privacy, consider giving this repo a ⭐ <b>Star</b>!</sub>
</div>
